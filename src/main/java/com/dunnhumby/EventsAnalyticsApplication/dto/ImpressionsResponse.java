package com.dunnhumby.EventsAnalyticsApplication.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing impression count for a campaign")
public record ImpressionsResponse(
        @Schema(description = "Unique identifier of the campaign", example = "CAMP001")
        String campaignId,

        @Schema(description = "Number of customers who viewed the ad", example = "5000")
        Long impressions
) {
    public static ImpressionsResponse of(String campaignId, Long impressions) {
        return new ImpressionsResponse(campaignId, impressions);
    }
}