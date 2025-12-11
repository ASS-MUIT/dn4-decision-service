package us.dit.muit.hsa.neurologicalassessment.entities;

import java.util.List;

public record CdsResponse(
    List<Card> cards
) {}
