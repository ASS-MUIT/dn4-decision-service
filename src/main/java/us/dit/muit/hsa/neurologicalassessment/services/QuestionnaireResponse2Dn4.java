package us.dit.muit.hsa.neurologicalassessment.services;

import java.util.List;

import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemComponent;

import us.dit.muit.hsa.neurologicalassessment.entities.DN4;

public class QuestionnaireResponse2Dn4 {

    /**
     * Convierte un recurso HAPI FHIR R5 QuestionnaireResponse en tu POJO DN4
     */
    public static DN4 fromHapi(QuestionnaireResponse qr) {
        // 1. Inicializamos el POJO con valores por defecto (todo false)
        // Usamos el constructor vacío y luego setters, o un constructor con falses.
        DN4 dn4 = new DN4();

        // Inicialización defensiva a false para evitar nulls en el cálculo del score
        dn4.setBurningPain(false);
        dn4.setPainfulCold(false);
        dn4.setElectricShock(false);
        dn4.setTingling(false);
        dn4.setPinsAndNeedles(false);
        dn4.setNumbness(false);
        dn4.setItching(false);
        dn4.setTouchHypoesthesia(false);
        dn4.setPrickHypoesthesia(false);
        dn4.setBrushingPain(false);
        dn4.setScore(0);

        // 2. Procesamos recursivamente los items del cuestionario
        if (qr.hasItem()) {
            processItems(qr.getItem(), dn4);
        }

        // 3. Calculamos el score final basado en los datos extraídos
        // (Tu clase DN4 tiene un método calculateScore() interno)
        dn4.calculateScore();

        return dn4;
    }

    /**
     * Método recursivo para navegar por la jerarquía de grupos e items
     */
    private static void processItems(List<QuestionnaireResponseItemComponent> items, DN4 dn4) {
        for (QuestionnaireResponseItemComponent item : items) {
            String linkId = item.getLinkId();

            // CASO A: El item es un GRUPO (tiene hijos) -> Recursión
            if (item.hasItem()) {
                processItems(item.getItem(), dn4);
            }

            // CASO B: El item tiene RESPUESTA -> Extraer valor
            if (item.hasAnswer()) {
                // Asumimos respuesta única (single choice) para estos campos
                QuestionnaireResponseItemAnswerComponent answer = item.getAnswerFirstRep();

                // Verificamos que la respuesta sea de tipo BooleanType
                if (answer.getValue() instanceof BooleanType) {
                    boolean valor = ((BooleanType) answer.getValue()).booleanValue();

                    // Mapeamos según el LinkId oficial
                    mapValueToPojo(linkId, valor, dn4);
                }
            }
        }
    }

    /**
     * Asigna el valor al campo correcto del POJO según el ID de la pregunta
     */
    private static void mapValueToPojo(String linkId, boolean valor, DN4 dn4) {
        switch (linkId) {
            // --- Sección 1.1 Características ---
            case "1.1.1":
                dn4.setBurningPain(valor);
                break;
            case "1.1.2":
                dn4.setPainfulCold(valor);
                break;
            case "1.1.3":
                dn4.setElectricShock(valor);
                break;

            // --- Sección 1.2 Sensaciones ---
            case "1.2.1":
                dn4.setTingling(valor);
                break;
            case "1.2.2":
                dn4.setPinsAndNeedles(valor);
                break;
            case "1.2.3":
                dn4.setNumbness(valor);
                break;
            case "1.2.4":
                dn4.setItching(valor);
                break;

            // --- Sección 2.1 Examen ---
            case "2.1.1":
                dn4.setTouchHypoesthesia(valor);
                break;
            case "2.1.2":
                dn4.setPrickHypoesthesia(valor);
                break;

            // --- Sección 2.2 Alodinia ---
            case "2.2":
                dn4.setBrushingPain(valor);
                break;

            default:
                // Loguear si llega un linkId desconocido, pero no romper la ejecución
                // System.out.println("Warning: LinkId desconocido: " + linkId);
                break;
        }
    }
}
