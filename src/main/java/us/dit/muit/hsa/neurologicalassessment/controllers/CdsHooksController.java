package us.dit.muit.hsa.neurologicalassessment.controllers;
import org.kie.kogito.Application;
import org.kie.kogito.decision.DecisionModel;
import org.kie.dmn.api.core.DMNResult;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.*;
import us.dit.muit.hsa.neurologicalassessment.entities.*;
import us.dit.muit.hsa.neurologicalassessment.services.QuestionnaireResponse2Dn4;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
                        "patientAge", "age?subject={{context.patientId}}",
                       // 2. El Cuestionario Respondido (DN4)
                       // Buscamos: Del paciente actual + Que sea el cuestionario DN4 específico (hay que cambiar por la url del questionnaire exacta) + El más reciente
                       // "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://example.org/Questionnaire/neuropathic-pain-dn4&status=completed&_sort=-authored&_count=1"
                        "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=http://example.org/Questionnaire/neuropathic-pain-dn4&status=completed&_sort=-authored&_count=1"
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
        Integer age = (Integer) prefetchData.get("age");
        
        if (age == null) {
            // En caso de no venir en prefetch, podrías leerlo del servidor FHIR usando fhirServerUrl
            // (No implementado aquí por simplicidad)
            //Aquí tengo que usar fhirServerUrl para leer datos FHIR del servidor si no vienen en prefetch
        }
        QuestionnaireResponse dn4Response = (QuestionnaireResponse) prefetchData.get("responseDN4");
        if(dn4Response == null) {
            // Similarmente, leer del servidor FHIR si no viene en prefetch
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
        DN4 dn4Data= QuestionnaireResponse2Dn4.fromHapi(dn4Response);
                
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
            "Riesgo DN4: " + advice.getSeverity(),
            "El paciente presenta un score de " + dn4Data.getScore() + ". Se recomienda acción.",
            advice.getFollowUp(),
            new Source("Kogito DMN Engine", "http://localhost:8080"),
            List.of()
        );

        return new CdsResponse(List.of(card));
    }
}
