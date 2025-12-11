package us.dit.muit.hsa.neurologicalassessment.entities;
import java.util.List;
//
public record Card(
    
    // Card fields
    // See: https://cds-hooks.org/specification/current/#cards
    String summary,
    String detail,
    String indicator,
    Source source,
    List<Link> links
) {}
