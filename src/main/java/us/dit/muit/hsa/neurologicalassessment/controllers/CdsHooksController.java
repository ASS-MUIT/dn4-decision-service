package us.dit.muit.hsa.neurologicalassessment.controllers;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.Resource;
import org.kie.dmn.api.core.DMNResult;
import org.kie.kogito.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import us.dit.muit.hsa.neurologicalassessment.entities.Card;
import us.dit.muit.hsa.neurologicalassessment.entities.CdsRequest;
import us.dit.muit.hsa.neurologicalassessment.entities.CdsResponse;
import us.dit.muit.hsa.neurologicalassessment.entities.DN4;
import us.dit.muit.hsa.neurologicalassessment.entities.Link;
import us.dit.muit.hsa.neurologicalassessment.entities.NeuropathicAdvice;
import us.dit.muit.hsa.neurologicalassessment.entities.Source;
import us.dit.muit.hsa.neurologicalassessment.services.QuestionnaireResponse2Dn4;

@RestController
@CrossOrigin // Importante para que funcione desde navegadores externos
public class CdsHooksController {

    private static final Logger log = LoggerFactory.getLogger(CdsHooksController.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @org.springframework.beans.factory.annotation.Autowired
    Application application; // Inyectamos la aplicación Kogito

    // Endpoint de "Descubrimiento" (Obligatorio)
    @GetMapping("/cds-services")
    public Map<String, Object> discovery() {
        return Map.of(
                "services", List.of(
                        Map.of(
                                "hook", "patient-view",
                                //https://cds-hooks.hl7.org/hooks/patient-view.html
                                //patientId and userId are requiered in context
                                //with the format Patient/xxx and Practitioner/yyy
                                "id", "dn4-advice",
                                "title", "Neuropathic pain assessment using (DN4)",
                                "description", "Assess pain and analyze the risk of neuropathic pain based on symptoms.",
                                "prefetch", Map.of(
                                        // 1. Datos del Paciente (Para la edad)                    
                                        "patientData", "Patient/{{context.patientId}}",
                                        // 2. El Cuestionario Respondido (DN4)
                                        // Buscamos: Del paciente actual + Que sea el cuestionario DN4 específico (hay que cambiar por la url del questionnaire exacta) + El más reciente
                                        // "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://example.org/Questionnaire/neuropathic-pain-dn4&status=completed&_sort=-authored&_count=1"
                                        "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://hapi.fhir.org/baseR5/Questionnaire/814324&status=completed&_sort=-authored&_count=1"
                                )
                        )
                )
        );
    }

    @PostMapping("/cds-services/dn4-advice")
    public CdsResponse executeHook(@RequestBody CdsRequest request) {

        // 1. Extraer datos del CDS Hook (Simplificado)
        // En un caso real, leerías esto del objeto 'context' o 'prefetch' (FHIR)
        // Aquí simulamos que el EHR nos envía los datos en el contexto para probar
        Map<String, Object> contextData = request.context();
        Map< String, Object> prefetchData = request.prefetch();
        String fhirServerUrl = request.fhirServer();
        String patientId = (String) contextData.get("patientId");
        FhirContext ctx = FhirContext.forR5();
        IParser parser = ctx.newJsonParser();
        ObjectMapper jacksonMapper = new ObjectMapper();

        Date birthDate = null;
        try {
            String patientJson = null;

            // 1. Obtener el objeto crudo (que es un LinkedHashMap)
            Object rawPatient = prefetchData.get("patientData");
            // 2. Convertir el Mapa a String JSON (Serialización intermedia)
            patientJson = jacksonMapper.writeValueAsString(rawPatient);
            // 3. Usar el Parser de HAPI para crear el Objeto Real (Deserialización FHIR)

            Patient patient = parser.parseResource(Patient.class, patientJson);
            birthDate = patient.getBirthDate();
            if (birthDate == null) {
                log.warn("Patient birthDate is not present in the prefetch data: patientId=" + patientId);

                IGenericClient client = ctx.newRestfulGenericClient(fhirServerUrl);

                // Obtener el QuestionnaireResponse del servidor público de HAPI
                patient = client
                        .read()
                        .resource(Patient.class)
                        .withId(patientId.replace("Patient/", ""))
                        .execute();
                birthDate = patient.getBirthDate();
            }
        } catch (JsonProcessingException ex) {
            System.getLogger(CdsHooksController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        if (birthDate == null) {
            // En caso de no venir en prefetch la fecha de nacimiento, podrías leerlo del servidor FHIR usando fhirServerUrl
            // (No implementado aquí por simplicidad)
            //Aquí tengo que usar fhirServerUrl para leer datos FHIR del servidor si no vienen en prefetch
        }
        Integer age = getAge(birthDate);
        DN4 dn4Data = null;
        try {
            Object rawDn4Response = prefetchData.get("responseDN4");
            String dn4Json = jacksonMapper.writeValueAsString(rawDn4Response);
            Bundle bundle = parser.parseResource(Bundle.class, dn4Json);
            QuestionnaireResponse dn4Response = null;
            if (bundle.hasEntry()) {
                Resource resource = bundle.getEntryFirstRep().getResource();

                // Verificar que lo que viene dentro es lo que esperamos
                if (resource instanceof QuestionnaireResponse) {
                    dn4Response = (QuestionnaireResponse) resource;
                }// Similarmente, leer del servidor FHIR si no viene en prefetch
            }
            dn4Data = QuestionnaireResponse2Dn4.fromHapi(dn4Response);

        } catch (Exception e) {
            System.getLogger(CdsHooksController.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        }

        // 2. Preparar el Input para tu DMN
        Map<String, Object> dmnInput = new HashMap<>();

        // Construimos los objetos que tu DMN espera (DN4 y PatientContext)
        // OJO: Aquí deberías crear instancias de tus clases Java o Maps anidados
        //Map<String, Object> dn4Data = new HashMap<>();
        //int score = 5; // TODO: calcular score real desde dn4Response
        //dn4Data.put("score", score);
        //dn4Data.put("burningPain", true); // Simulación
        // ... rellenar resto ...
        dmnInput.put("DN4", dn4Data);
        dmnInput.put("PatientContext", Map.of("age", age));

        // 3. Invocar al Motor de Reglas (Programáticamente)
        org.kie.kogito.decision.DecisionModel decision = application.get(org.kie.kogito.decision.DecisionModels.class)
                .getDecisionModel("https://kie.org/dmn/_D612241F-D37E-4464-B919-27AA81388EF8", "Dn4Decision");

        DMNResult dmnResult = decision.evaluateAll(decision.newContext(dmnInput));

        // 4. Leer el resultado
        Object adviceResult = dmnResult.getDecisionResultByName("NeuropathicAdvice").getResult();
        // CONVERSIÓN SEGURA: De "Cosa Genérica" a "NeuropathicAdvice"
        NeuropathicAdvice advice = objectMapper.convertValue(adviceResult, NeuropathicAdvice.class);

        // Como adviceResult es un objeto complejo (Java), lo leemos
        log.info("DMN Advice Result: " + advice.toString());

        // 5. Construir la Card de respuesta
        Card card = new Card(
                "Neuropathic Pain Detected: " + advice.getIsNeuropathic() + " Severity: " + advice.getSeverity(),
                "DN4 score for the patient is " + dn4Data.getScore() + ". Recommendation about follow-up: " + advice.getFollowUp(),
                "info",
                new Source("Kogito DMN Engine", "http://localhost:8080"),
                List.of(new Link(
                        "More information about the dn4 questionnaire", // Label
                        "https://www.physiotutors.com/es/questionnaires/dn4-questionnaire-neuropathic-pain/", // Destination URL
                        "absolute" // Type (always absolute for web links)
                ))
        );

        return new CdsResponse(List.of(card));
    }

    private int getAge(Date birthDate) {
        // Convertir Date a LocalDate
        java.time.LocalDate fechaNacimiento = new java.sql.Date(birthDate.getTime()).toLocalDate();
        java.time.LocalDate hoy = java.time.LocalDate.now();
        return java.time.Period.between(fechaNacimiento, hoy).getYears();
    }

}
