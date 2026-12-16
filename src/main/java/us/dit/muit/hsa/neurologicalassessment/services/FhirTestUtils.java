package us.dit.muit.hsa.neurologicalassessment.services;
import java.util.List;
import java.util.Map;

import us.dit.muit.hsa.neurologicalassessment.entities.DN4;

public class FhirTestUtils {
    public static final String DN4_CANONICAL_URL = "http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4";

    public static Map<String, Object> createQuestionnaireResponse(DN4 dn4) {
        return Map.of(
            "resourceType", "QuestionnaireResponse",
            "status", "completed",
            // --- AQUÍ ESTÁN LOS CAMPOS QUE FALTABAN ---
            "questionnaire", DN4_CANONICAL_URL, 
            "subject", Map.of(
                "reference", "Patient/123"
            ),
            // ------------------------------------------
            
            "authored", "2024-01-01T10:00:00Z",
            "item", List.of(
                // SECCIÓN 1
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
                // SECCIÓN 2
                createGroup("2", List.of(
                    // 2.1 Examen
                    createGroup("2.1", List.of(
                        createAnswer("2.1.1", dn4.isTouchHypoesthesia()),
                        createAnswer("2.1.2", dn4.isPrickHypoesthesia())
                    )),
                    // 2.2 Alodinia
                    createAnswer("2.2", dn4.isBrushingPain())
                ))
            )
        );
    }

    // Método para envolver el Resource en un Bundle (Lo que devuelve una búsqueda FHIR)
    public static Map<String, Object> wrapInBundle(Map<String, Object> resource) {
        return Map.of(
            "resourceType", "Bundle",
            "type", "searchset",
            "entry", List.of(
                Map.of("resource", resource)
            )
        );
    }

    // --- Helpers Privados ---

    private static Map<String, Object> createGroup(String linkId, List<Map<String, Object>> items) {
        return Map.of(
            "linkId", linkId,
            "item", items
        );
    }

    private static Map<String, Object> createAnswer(String linkId, boolean value) {
        return Map.of(
            "linkId", linkId,
            "answer", List.of(
                Map.of("valueBoolean", value)
            )
        );
    }
}
