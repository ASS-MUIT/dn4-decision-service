package us.dit.muit.hsa.neurologicalassessment.entities;

/**
 * Response del endpoint /Dn4Decision.
 * Contiene los resultados de las decisiones DMN.
 */
public class Dn4DecisionResponse {

    private Boolean IsNeuropathic;
    private NeuropathicAdvice NeuropathicAdvice;

    public Dn4DecisionResponse() {
    }

    public Dn4DecisionResponse(Boolean isNeuropathic, NeuropathicAdvice neuropathicAdvice) {
        this.IsNeuropathic = isNeuropathic;
        this.NeuropathicAdvice = neuropathicAdvice;
    }

    public Boolean getIsNeuropathic() {
        return IsNeuropathic;
    }

    public void setIsNeuropathic(Boolean isNeuropathic) {
        this.IsNeuropathic = isNeuropathic;
    }

    public NeuropathicAdvice getNeuropathicAdvice() {
        return NeuropathicAdvice;
    }

    public void setNeuropathicAdvice(NeuropathicAdvice neuropathicAdvice) {
        this.NeuropathicAdvice = neuropathicAdvice;
    }
}
