package us.dit.muit.hsa.neurologicalassessment.entities;

import java.util.Map;

public record CdsRequest(
    // CDS Hooks fields (see: https://cds-hooks.org/specification/current/#request)
    //this will be"patient_view" in our sample case
    String hook,
    //unique identifier for this particular invocation of the hook
    String hookInstance,
    // FHIR Server base URL
    String fhirServer,
    // Context map with relevant data (e.g., patientId, userId), for the sample case (patient-view hook)
    //the fields are defined by the hook type
    Map<String, Object> context,
    // Prefetch data as a map of FHIR resources, this is optional and defined by implementation
    Map<String, Object> prefetch
) {}
