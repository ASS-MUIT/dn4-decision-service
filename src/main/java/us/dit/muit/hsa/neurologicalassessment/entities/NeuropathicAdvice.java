package us.dit.muit.hsa.neurologicalassessment.entities;

import java.util.List;

/**
 * Consejo neuropático generado por el DMN.
 * Contiene la salida final de la decisión "Overall Neuropathic Advice".
 */
public class NeuropathicAdvice {

    private Boolean isNeuropathic; // ¿Tiene dolor neuropático?
    private String severity; // Nivel de severidad: LOW, MODERATE, HIGH
    private List<String> drugRecommendations; // Recomendaciones de medicamentos
    private List<String> warnings; // Advertencias clínicas
    private Boolean consultFunctionalAssessment; // ¿Debe consultar evaluación funcional?
    private String followUp; // Plan de seguimiento

    // Constructores
    public NeuropathicAdvice() {
    }

    public NeuropathicAdvice(Boolean isNeuropathic, String severity,
            List<String> drugRecommendations, List<String> warnings,
            Boolean consultFunctionalAssessment, String followUp) {
        this.isNeuropathic = isNeuropathic;
        this.severity = severity;
        this.drugRecommendations = drugRecommendations;
        this.warnings = warnings;
        this.consultFunctionalAssessment = consultFunctionalAssessment;
        this.followUp = followUp;
    }

    // Getters y Setters
    public Boolean getIsNeuropathic() {
        return isNeuropathic;
    }

    public void setIsNeuropathic(Boolean isNeuropathic) {
        this.isNeuropathic = isNeuropathic;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public List<String> getDrugRecommendations() {
        return drugRecommendations;
    }

    public void setDrugRecommendations(List<String> drugRecommendations) {
        this.drugRecommendations = drugRecommendations;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public Boolean getConsultFunctionalAssessment() {
        return consultFunctionalAssessment;
    }

    public void setConsultFunctionalAssessment(Boolean consultFunctionalAssessment) {
        this.consultFunctionalAssessment = consultFunctionalAssessment;
    }

    public String getFollowUp() {
        return followUp;
    }

    public void setFollowUp(String followUp) {
        this.followUp = followUp;
    }

    @Override
    public String toString() {
        return "NeuropathicAdvice{" +
                "isNeuropathic=" + isNeuropathic +
                ", severity='" + severity + '\'' +
                ", drugRecommendations=" + drugRecommendations +
                ", warnings=" + warnings +
                ", consultFunctionalAssessment=" + consultFunctionalAssessment +
                ", followUp='" + followUp + '\'' +
                '}';
    }
}