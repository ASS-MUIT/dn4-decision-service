package us.dit.muit.hsa.neurologicalassessment.services;

import org.hl7.fhir.r5.model.*;
import us.dit.muit.hsa.neurologicalassessment.entities.DN4;

import java.util.Date;

public class Dn42QuestionnnaireResponse {

    public static final String CANONICAL_URL = "http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4";

    public static QuestionnaireResponse toHapi(String patientId, DN4 dn4) {
        QuestionnaireResponse qr = new QuestionnaireResponse();

        // 1. Cabeceras
        // En R5 el enum es igual
        qr.setStatus(QuestionnaireResponse.QuestionnaireResponseStatus.COMPLETED);

        // En R5 'questionnaire' es de tipo CanonicalType, pero HAPI suele aceptar
        // String
        qr.setQuestionnaire(CANONICAL_URL);

        qr.setAuthored(new Date());

        // Subject sigue siendo una Reference
        qr.setSubject(new Reference("Patient/" + patientId));

        // 2. Construcción de Items (Idéntico a R4)
        // La estructura interna de item/answer no cambió drásticamente en R5 para este
        // uso

        // --- SECCIÓN 1 ---
        QuestionnaireResponse.QuestionnaireResponseItemComponent group1 = addItem(qr, "1", "Section 1: Pain Symptoms");

        // 1.1 Características
        var group1_1 = addSubItem(group1, "1.1", "Characteristics");
        addAnswer(group1_1, "1.1.1", "Burning pain?", dn4.isBurningPain());
        addAnswer(group1_1, "1.1.2", "Painful cold?", dn4.isPainfulCold());
        addAnswer(group1_1, "1.1.3", "Electric shocks?", dn4.isElectricShock());

        // 1.2 Sensaciones
        var group1_2 = addSubItem(group1, "1.2", "Sensations");
        addAnswer(group1_2, "1.2.1", "Tingling?", dn4.isTingling());
        addAnswer(group1_2, "1.2.2", "Pins and needles?", dn4.isPinsAndNeedles());
        addAnswer(group1_2, "1.2.3", "Numbness?", dn4.isNumbness());
        addAnswer(group1_2, "1.2.4", "Itching?", dn4.isItching());

        // --- SECCIÓN 2 ---
        var group2 = addItem(qr, "2", "Section 2: Physical Examination");

        // 2.1 Examen
        var group2_1 = addSubItem(group2, "2.1", "Examination");
        addAnswer(group2_1, "2.1.1", "Touch hypoesthesia?", dn4.isTouchHypoesthesia());
        addAnswer(group2_1, "2.1.2", "Prick hypoesthesia?", dn4.isPrickHypoesthesia());

        // 2.2 Alodinia
        addAnswer(group2, "2.2", "Allodynia?", dn4.isBrushingPain());

        return qr;
    }

    // --- Helpers (Sin cambios respecto a R4, HAPI abstrae la complejidad) ---

    private static QuestionnaireResponse.QuestionnaireResponseItemComponent addItem(QuestionnaireResponse qr,
            String linkId, String text) {
        var item = qr.addItem(); // En R5 la lista sigue siendo item
        item.setLinkId(linkId);
        item.setText(text);
        return item;
    }

    private static QuestionnaireResponse.QuestionnaireResponseItemComponent addSubItem(
            QuestionnaireResponse.QuestionnaireResponseItemComponent parent, String linkId, String text) {
        var item = parent.addItem();
        item.setLinkId(linkId);
        item.setText(text);
        return item;
    }

    private static void addAnswer(QuestionnaireResponse.QuestionnaireResponseItemComponent parent, String linkId,
            String text, Boolean value) {
        var item = parent.addItem();
        item.setLinkId(linkId);
        item.setText(text);

        boolean safeValue = (value != null) ? value : false;

        // En R5, 'answer' sigue teniendo 'value[x]'
        var answer = item.addAnswer();
        answer.setValue(new BooleanType(safeValue));
    }
}