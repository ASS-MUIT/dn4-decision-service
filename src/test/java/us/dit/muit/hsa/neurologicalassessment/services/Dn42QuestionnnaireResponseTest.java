package us.dit.muit.hsa.neurologicalassessment.services;

import org.hl7.fhir.r5.model.QuestionnaireResponse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

import us.dit.muit.hsa.neurologicalassessment.entities.DN4;

public class Dn42QuestionnnaireResponseTest {

    private DN4 dn4;
    private String patientId;

    @Before
    public void setUp() {
        dn4 = new DN4();
        patientId = "patient-123";
    }

    @Test
    public void testToHapiCreatesValidQuestionnaireResponse() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("QuestionnaireResponse should not be null", qr);
        assertEquals("Status should be COMPLETED",
                QuestionnaireResponse.QuestionnaireResponseStatus.COMPLETED, qr.getStatus());
    }

    @Test
    public void testToHapiSetsQuestionnaire() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertEquals("Questionnaire URL should match canonical URL",
                "http://hapi.fhir.org/baseR5/Questionnaire/neuropathic-pain-dn4", qr.getQuestionnaire());
    }

    @Test
    public void testToHapiSetsSubject() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("Subject should not be null", qr.getSubject());
        assertEquals("Subject reference should contain patient ID",
                "Patient/patient-123", qr.getSubject().getReference());
    }

    @Test
    public void testToHapiSetsAuthoredDate() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("Authored date should not be null", qr.getAuthored());
    }

    @Test
    public void testToHapiCreatesMainItems() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertTrue("Should have at least 2 main items (sections)", qr.getItem().size() >= 2);
        assertEquals("First item link ID should be '1'", "1", qr.getItem().get(0).getLinkId());
        assertEquals("Second item link ID should be '2'", "2", qr.getItem().get(1).getLinkId());
    }

    @Test
    public void testToHapiWithAllTrueAnswers() {
        dn4.setBurningPain(true);
        dn4.setPainfulCold(true);
        dn4.setElectricShock(true);
        dn4.setTingling(true);
        dn4.setPinsAndNeedles(true);
        dn4.setNumbness(true);
        dn4.setItching(true);
        dn4.setTouchHypoesthesia(true);
        dn4.setPrickHypoesthesia(true);
        dn4.setBrushingPain(true);

        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("QuestionnaireResponse should be created with all true values", qr);
        assertTrue("Should have multiple items", qr.getItem().size() > 0);
    }

    @Test
    public void testToHapiWithAllFalseAnswers() {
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

        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("QuestionnaireResponse should be created with all false values", qr);
        assertTrue("Should have multiple items", qr.getItem().size() > 0);
    }

    @Test
    public void testToHapiWithNullBooleanValues() {
        QuestionnaireResponse qr = Dn42QuestionnnaireResponse.toHapi(patientId, dn4);

        assertNotNull("QuestionnaireResponse should handle null boolean values", qr);
        assertEquals("Status should be COMPLETED",
                QuestionnaireResponse.QuestionnaireResponseStatus.COMPLETED, qr.getStatus());
    }
}
