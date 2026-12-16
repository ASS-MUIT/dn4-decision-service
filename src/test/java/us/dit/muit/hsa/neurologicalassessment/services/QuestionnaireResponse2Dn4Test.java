package us.dit.muit.hsa.neurologicalassessment.services;

import org.hl7.fhir.r5.model.BooleanType;
import org.hl7.fhir.r5.model.QuestionnaireResponse;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemAnswerComponent;
import org.hl7.fhir.r5.model.QuestionnaireResponse.QuestionnaireResponseItemComponent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import us.dit.muit.hsa.neurologicalassessment.entities.DN4;
//mvn test -Dtest=QuestionnaireResponse2Dn4Test para ejecutar el test

class QuestionnaireResponse2Dn4Test {

    private QuestionnaireResponse questionnaireResponse;

    @BeforeEach
    void setUp() {
        //Questionnaire/neuropathic-pain-dn4 is available in hapi fhir public test server
        // http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4
        //y la correspondiente QuestionnaireResponse
        // http://hapi.fhir.org/baseR5/QuestionnaireResponse/response-example-score-7
        //Si el servidor ha sido purgado, se pueden volver a crear enviando el bundle de transacción
        // resources/DN4TransactionBundle.json (ver README)

        // Crear el contexto FHIR R5 y el cliente
        FhirContext ctx = FhirContext.forR5();
        IGenericClient client = ctx.newRestfulGenericClient("http://hapi.fhir.org/baseR5");

        // Obtener el QuestionnaireResponse del servidor público de HAPI
        questionnaireResponse = client
                .read()
                .resource(QuestionnaireResponse.class)
                .withId("response-example-score-7")
                .execute();
    }

    @Test
    void testFromHapiPreloadedResponse() {
        //Expected values based on the preloaded QuestionnaireResponse response-example-score-7 in the HAPI FHIR server (Version R5  )
        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertNotNull(dn4);
        assertTrue(dn4.isBurningPain());
        assertFalse(dn4.isPainfulCold());
        assertTrue(dn4.isElectricShock());
        assertEquals(7, dn4.getScore());
    }

    @Test
    void testFromHapiWithSingleBooleanItem() {
        QuestionnaireResponseItemComponent item = new QuestionnaireResponseItemComponent();
        item.setLinkId("1.1.1");

        QuestionnaireResponseItemAnswerComponent answer = new QuestionnaireResponseItemAnswerComponent();
        answer.setValue(new BooleanType(true));
        item.addAnswer(answer);

        questionnaireResponse.addItem(item);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertTrue(dn4.isBurningPain());
    }

    @Test
    void testFromHapiWithMultipleItems() {
        addBooleanItem("1.1.1", true);
        addBooleanItem("1.1.2", true);
        addBooleanItem("1.1.3", false);
        addBooleanItem("1.2.1", true);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertTrue(dn4.isBurningPain());
        assertTrue(dn4.isPainfulCold());
        assertFalse(dn4.isElectricShock());
        assertTrue(dn4.isTingling());
    }

    @Test
    void testFromHapiWithNestedItems() {
        QuestionnaireResponseItemComponent group = new QuestionnaireResponseItemComponent();
        group.setLinkId("section1");

        QuestionnaireResponseItemComponent nestedItem = new QuestionnaireResponseItemComponent();
        nestedItem.setLinkId("2.1.1");

        QuestionnaireResponseItemAnswerComponent answer = new QuestionnaireResponseItemAnswerComponent();
        answer.setValue(new BooleanType(true));
        nestedItem.addAnswer(answer);

        group.addItem(nestedItem);
        questionnaireResponse.addItem(group);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertTrue(dn4.isTouchHypoesthesia());
    }

    @Test
    void testFromHapiAllFieldsMapped() {
        addBooleanItem("1.1.1", true);
        addBooleanItem("1.1.2", true);
        addBooleanItem("1.1.3", true);
        addBooleanItem("1.2.1", true);
        addBooleanItem("1.2.2", true);
        addBooleanItem("1.2.3", true);
        addBooleanItem("1.2.4", true);
        addBooleanItem("2.1.1", true);
        addBooleanItem("2.1.2", true);
        addBooleanItem("2.2", true);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertTrue(dn4.isBurningPain());
        assertTrue(dn4.isPainfulCold());
        assertTrue(dn4.isElectricShock());
        assertTrue(dn4.isTingling());
        assertTrue(dn4.isPinsAndNeedles());
        assertTrue(dn4.isNumbness());
        assertTrue(dn4.isItching());
        assertTrue(dn4.isTouchHypoesthesia());
        assertTrue(dn4.isPrickHypoesthesia());
        assertTrue(dn4.isBrushingPain());
    }

    @Test
    void testFromHapiWithUnknownLinkId() {
        addBooleanItem("unknown.id", true);
        addBooleanItem("1.1.1", true);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertTrue(dn4.isBurningPain());
    }

    @Test
    void testFromHapiCalculatesScore() {
        addBooleanItem("1.1.1", true);
        addBooleanItem("1.1.2", true);
        addBooleanItem("1.2.1", true);

        DN4 dn4 = QuestionnaireResponse2Dn4.fromHapi(questionnaireResponse);

        assertNotEquals(0, dn4.getScore());
    }

    private void addBooleanItem(String linkId, boolean value) {
        QuestionnaireResponseItemComponent item = new QuestionnaireResponseItemComponent();
        item.setLinkId(linkId);

        QuestionnaireResponseItemAnswerComponent answer = new QuestionnaireResponseItemAnswerComponent();
        answer.setValue(new BooleanType(value));
        item.addAnswer(answer);

        questionnaireResponse.addItem(item);
    }
}
