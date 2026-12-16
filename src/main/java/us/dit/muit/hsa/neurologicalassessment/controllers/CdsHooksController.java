package us.dit.muit.hsa.neurologicalassessment.controllers;

import java.util.ArrayList;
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
import us.dit.muit.hsa.neurologicalassessment.services.Dn42QuestionnnaireResponse;
import us.dit.muit.hsa.neurologicalassessment.services.QuestionnaireResponse2Dn4;

@RestController
@CrossOrigin // Importante para que funcione desde navegadores externos
public class CdsHooksController {

    private static final Logger log = LoggerFactory.getLogger(CdsHooksController.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    // Canonical URL of the DN4 Questionnaire (resources/DN4TransactionBundle.json creates it on the HAPI FHIR test server)
    private static final String DN4_QUESTIONNAIRE_URL = Dn42QuestionnnaireResponse.CANONICAL_URL;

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
                                //patientId and userId are requiered in context within a patient-view hook
                                //with the format Patient/xxx and Practitioner/yyy
                                "id", "dn4-advice",
                                "title", "Neuropathic pain assessment using (DN4)",
                                "description", "Assess pain and analyze the risk of neuropathic pain based on symptoms.",
                                "prefetch", Map.of(
                                        // 1. Patient Data (In this simple sample only age is used)                    
                                        "patientData", "Patient/{{context.patientId}}",
                                        // 2. The QuestionnaireResponse with the DN4 answers
                                        // Search for a QuestionnaireResponse where: Patient is the context patient + Contains answers to the Questionnaire of interest (URL of the DN4 Questionnaire) + is the latest one                                        
                                        "responseDN4", "QuestionnaireResponse?subject={{context.patientId}}&questionnaire=" + DN4_QUESTIONNAIRE_URL + "&status=completed&_sort=-authored&_count=1"
                                )
                        )
                )
        );
    }

    @PostMapping("/cds-services/dn4-advice")
    public CdsResponse executeHook(@RequestBody CdsRequest request) {
        log.debug("Processing CDS Request " + request);
        //List of Cards to be returned
        List<Card> cardsList = new ArrayList<>();

        //Extracting data from the CDS Hooks request
        Map<String, Object> contextData = request.context();
        Map< String, Object> prefetchData = request.prefetch();
        String fhirServerUrl = request.fhirServer();
        log.debug("Received FHIR Server URL: " + fhirServerUrl);
        String patientId = (String) contextData.get("patientId");
        log.debug("Received Processing CDS Hook for patientId: " + patientId);
        FhirContext ctx = FhirContext.forR5();
        IParser parser = ctx.newJsonParser();
        ObjectMapper jacksonMapper = new ObjectMapper();

        Date birthDate = getBirthDate(prefetchData, fhirServerUrl, patientId, ctx, parser, jacksonMapper);
        if (birthDate == null) {
            log.error("No birthDate available for patient: " + patientId);
            //Building the Card to be returned when no birthDate is available
            Card card = new Card(
                    "No Patient Birth Date Available",
                    "Could not find birth date for this patient, age is required for the decision",
                    "info",
                    new Source("Kogito DMN Engine", "http://localhost:8080"),
                    List.of()
            );
            cardsList.add(card);
        } else {

            Integer age = getAge(birthDate);
            log.debug("Calculated patient age: " + age);

            // Getting questionnaire response from prefetch or FHIR server
            QuestionnaireResponse dn4Response = getQuestionnaireResponse(prefetchData, fhirServerUrl, patientId, ctx, parser, jacksonMapper);

            // If no QuestionnaireResponse is available, return a card indicating that, the decission cannot be made    
            if (dn4Response == null) {
                log.error("No QuestionnaireResponse available for patient: " + patientId);
                //Building the Card to be returned when no QuestionnaireResponse is available
                Card card = new Card(
                        "No DN4 Data Available",
                        "Could not find a completed DN4 questionnaire for this patient",
                        "info",
                        new Source("Kogito DMN Engine", "http://localhost:8080"),
                        List.of()
                );
                cardsList.add(card);
            } else {
                //A valid QuestionnaireResponse is available, we can make the decision
                // convert QuestionnaireResponse to DN4 POJO
                DN4 dn4Data = QuestionnaireResponse2Dn4.fromHapi(dn4Response);

                // Creating the input map for the DMN model
                Map<String, Object> dmnInput = new HashMap<>();

                //Building the input data structure for the DMN model
                dmnInput.put("DN4", dn4Data);
                dmnInput.put("PatientContext", Map.of("age", age));

                // Calling the Kogito DMN engine
                log.debug("Invoking Kogito DMN Engine with input: " + dmnInput.toString());
                org.kie.kogito.decision.DecisionModel decision = application.get(org.kie.kogito.decision.DecisionModels.class)
                        .getDecisionModel("https://kie.org/dmn/_D612241F-D37E-4464-B919-27AA81388EF8", "Dn4Decision");

                DMNResult dmnResult = decision.evaluateAll(decision.newContext(dmnInput));

                //Reading the results from the DMN model
                Object adviceResult = dmnResult.getDecisionResultByName("NeuropathicAdvice").getResult();
                //Downcasting the result to our NeuropathicAdvice class in a typesafe way
                NeuropathicAdvice advice = objectMapper.convertValue(adviceResult, NeuropathicAdvice.class);

                log.info("DMN Advice Result: " + advice.toString());

                // Building the Card to be returned when everything is OK and an advice is available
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
                cardsList.add(card);
            }
        }

        return new CdsResponse(cardsList);
    }

    private int getAge(Date birthDate) {
        // Convertir Date a LocalDate
        java.time.LocalDate fechaNacimiento = new java.sql.Date(birthDate.getTime()).toLocalDate();
        java.time.LocalDate hoy = java.time.LocalDate.now();
        return java.time.Period.between(fechaNacimiento, hoy).getYears();
    }
//Trying to get Patient birthDate from prefetch or FHIR server

    private Date getBirthDate(Map< String, Object> prefetchData, String fhirServerUrl, String patientId, FhirContext ctx, IParser parser, ObjectMapper jacksonMapper) {
        Date birthDate = null;

        try {
            String patientJson = null;

            // 1. Getting LinkedHashMap Object, from prefetch
            // Object rawPatient = prefetchData.get("patientData");
            Patient patient = null;
            boolean isPatient = false;
            boolean hasBirthDate = false;
            Map<String, Object> rawPatient = null;
            if (prefetchData.size() > 0 && prefetchData.containsKey("patientData")) {
                rawPatient = (Map<String, Object>) prefetchData.get("patientData");

                // Validating if the resourceType is Patient
                isPatient = "Patient".equals(rawPatient.get("resourceType"));

                // Validating the presence of birthDate
                hasBirthDate = rawPatient.containsKey("birthDate") && rawPatient.get("birthDate") != null;
            }
            if (isPatient && hasBirthDate) {
                log.debug("Raw Patient Data from prefetch: " + rawPatient.toString());
                // 2. Convertir el Mapa a String JSON (Serialización intermedia)
                patientJson = jacksonMapper.writeValueAsString(rawPatient);
                // 3. Usar el Parser de HAPI para crear el Objeto Real (Deserialización FHIR)

                patient = parser.parseResource(Patient.class, patientJson);
                birthDate = patient.getBirthDate();
            }

            if (birthDate == null) {
                log.warn("Patient birthDate is not present in the prefetch data: patientId=" + patientId);
                log.debug("Attempting to fetch Patient Data from FHIR Server : " + fhirServerUrl);

                IGenericClient client = ctx.newRestfulGenericClient(fhirServerUrl);
                String patientIdOnly = null;
                if (patientId.startsWith("Patient/")) {
                    patientIdOnly = patientId.substring("Patient/".length());
                } else {
                    patientIdOnly = patientId;
                }
                log.debug("Fetching Patient Data from FHIR Server for patientId: " + patientIdOnly);

                // Obtener el QuestionnaireResponse del servidor público de HAPI
                patient = client
                        .read()
                        .resource(Patient.class)
                        .withId(patientIdOnly)
                        .execute();

                birthDate = patient.getBirthDate();
                log.debug("Fetched Patient birthDate from FHIR Server: " + birthDate);
            }
        } catch (JsonProcessingException ex) {
            System.getLogger(CdsHooksController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return birthDate;

    }

    // Trying to get QuestionnaireResponse from prefetch or FHIR server
    private QuestionnaireResponse getQuestionnaireResponse(Map< String, Object> prefetchData, String fhirServerUrl, String patientId, FhirContext ctx, IParser parser, ObjectMapper jacksonMapper) {
        QuestionnaireResponse dn4Response = null;

        Object rawDn4Response = null;
        if (prefetchData.size() > 0 && prefetchData.containsKey("responseDN4")) {
            rawDn4Response = prefetchData.get("responseDN4");
        }

        if (rawDn4Response != null) {
            try {
                String dn4Json = jacksonMapper.writeValueAsString(rawDn4Response);
                Bundle bundle = parser.parseResource(Bundle.class, dn4Json);

                if (bundle.hasEntry() && bundle.getEntryFirstRep().hasResource()) {
                    Resource resource = bundle.getEntryFirstRep().getResource();
                    if (resource instanceof QuestionnaireResponse) {
                        dn4Response = (QuestionnaireResponse) resource;
                        log.debug("QuestionnaireResponse obtained from prefetch");
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to parse QuestionnaireResponse from prefetch: " + e.getMessage());
            }
        }

        // Si no vino en prefetch o falló el parsing, obtener del servidor FHIR
        if (dn4Response == null) {
            log.warn("QuestionnaireResponse is not present in prefetch for patientId=" + patientId);
            log.debug("Attempting to fetch QuestionnaireResponse from FHIR Server: " + fhirServerUrl);

            try {
                IGenericClient client = ctx.newRestfulGenericClient(fhirServerUrl);
                String patientIdOnly = patientId.startsWith("Patient/")
                        ? patientId.substring("Patient/".length())
                        : patientId;

                // Buscar todos los QuestionnaireResponse completados para este paciente
                Bundle searchResult = client
                        .search()
                        .forResource(QuestionnaireResponse.class)
                        .where(QuestionnaireResponse.SUBJECT.hasId(patientId))
                        .where(QuestionnaireResponse.STATUS.exactly().code("completed"))
                        .sort().descending(QuestionnaireResponse.AUTHORED)
                        .returnBundle(Bundle.class)
                        .execute();

                log.debug("Fetched QuestionnaireResponse Bundle from FHIR Server with " + searchResult.getEntry().size() + " entries");

                // Recorrer el bundle y buscar el primero que tenga el questionnaire correcto
                for (Bundle.BundleEntryComponent entry : searchResult.getEntry()) {
                    Resource resource = entry.getResource();
                    if (resource instanceof QuestionnaireResponse qr) {
                        String questionnaireRef = qr.getQuestionnaire();
                        log.debug("Found QuestionnaireResponse with questionnaire: " + questionnaireRef);

                        // Verificar si responde al questionnaire DN4 (el canónico puede llevar versión: url|version)
                        if (questionnaireRef != null && questionnaireRef.split("\\|")[0].equals(DN4_QUESTIONNAIRE_URL)) {
                            dn4Response = qr;
                            log.debug("Found matching DN4 QuestionnaireResponse from FHIR Server");
                            break;
                        }
                    }
                }

                if (dn4Response == null) {
                    log.warn("No QuestionnaireResponse found for questionnaire " + DN4_QUESTIONNAIRE_URL + " for patient: " + patientId);
                }
            } catch (Exception e) {
                log.error("Failed to fetch QuestionnaireResponse from FHIR Server: " + e.getMessage());
            }
        }

        return dn4Response;
    }

}
