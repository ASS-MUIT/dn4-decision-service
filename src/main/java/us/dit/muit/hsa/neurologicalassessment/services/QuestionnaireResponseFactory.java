package us.dit.muit.hsa.neurologicalassessment.services;

import us.dit.muit.hsa.neurologicalassessment.entities.DN4;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class QuestionnaireResponseFactory {

    public static final String CANONICAL_URL = "http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4";

    /**
     * Convierte tu POJO DN4 en un Mapa que simula un QuestionnaireResponse FHIR
     */
    public static Map<String, Object> fromPojo(String patientId, DN4 dn4) {
        return Map.of(
            "resourceType", "QuestionnaireResponse",
            "status", "completed",
            "questionnaire", CANONICAL_URL,
            "authored", Instant.now().toString(),
            "subject", Map.of(
                "reference", "Patient/" + patientId
            ),
            "item", List.of(
                // --- SECCIÓN 1: Síntomas ---
                createGroup("1", List.of(
                    // 1.1 Características
                    createGroup("1.1", List.of(
                        createAnswer("1.1.1", dn4.isBurningPain()),
                        createAnswer("1.1.2", dn4.isPainfulCold()),
                        createAnswer("1.1.3", dn4.isElectricShock())
                    )),
                    // 1.2 Sensaciones
                    createGroup("1.2", List.of(
                        createAnswer("1.2.1", dn4.isTingling()),
                        createAnswer("1.2.2", dn4.isPinsAndNeedles()),
                        createAnswer("1.2.3", dn4.isNumbness()),
                        createAnswer("1.2.4", dn4.isItching())
                    ))
                )),
                
                // --- SECCIÓN 2: Examen Físico ---
                createGroup("2", List.of(
                    // 2.1 Examen
                    createGroup("2.1", List.of(
                        createAnswer("2.1.1", dn4.isTouchHypoesthesia()),
                        createAnswer("2.1.2", dn4.isPrickHypoesthesia())
                    )),
                    // 2.2 Alodinia (Brushing Pain)
                    createAnswer("2.2", dn4.isBrushingPain())
                ))
            )
        );
    }

    /**
     * Envuelve el recurso en un Bundle (SearchSet), que es lo que devuelve el Prefetch
     */
    public static Map<String, Object> asBundle(Map<String, Object> resource) {
        return Map.of(
            "resourceType", "Bundle",
            "type", "searchset",
            "total", 1,
            "entry", List.of(
                Map.of("resource", resource)
            )
        );
    }

    // --- Métodos Auxiliares Privados ---

    // Crea un "Grupo" (un item que contiene otros items)
    private static Map<String, Object> createGroup(String linkId, List<Map<String, Object>> subItems) {
        return Map.of(
            "linkId", linkId,
            "item", subItems
        );
    }

    // Crea una "Respuesta" (un item que tiene un valor booleano)
    private static Map<String, Object> createAnswer(String linkId, Boolean value) {
        // Protección contra nulos: si el POJO viene null, ponemos false
        boolean safeValue = (value != null) ? value : false;
        
        return Map.of(
            "linkId", linkId,
            "answer", List.of(
                Map.of("valueBoolean", safeValue)
            )
        );
    }
}