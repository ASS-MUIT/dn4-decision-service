package us.dit.muit.hsa.neurologicalassessment.entities;

/**
 * Request para el endpoint /Dn4Decision. Contiene los datos de entrada
 * necesarios para la decisión DMN.
 */
public class Dn4DecisionRequest {

    private DN4 DN4;
    private PatientContext PatientContext;

    public Dn4DecisionRequest() {
    }

    public Dn4DecisionRequest(DN4 DN4, PatientContext patientContext) {
        this.DN4 = DN4;
        this.PatientContext = patientContext;
    }

    public DN4 getDN4() {
        return DN4;
    }

    public void setDN4(DN4 DN4) {
        this.DN4 = DN4;
    }

    public PatientContext getPatientContext() {
        return PatientContext;
    }

    public void setPatientContext(PatientContext patientContext) {
        this.PatientContext = patientContext;
    }
}
