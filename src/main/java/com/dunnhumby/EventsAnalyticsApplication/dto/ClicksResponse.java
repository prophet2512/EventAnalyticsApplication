package com.dunnhumby.EventsAnalyticsApplication.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing click count for a campaign")
public record ClicksResponse(
        @Schema(description = "Unique identifier of the campaign", example = "CAMP001")
        String campaignId,

        @Schema(description = "Number of customers who clicked on the ad", example = "150")
        Long clicks
) {
    public static ClicksResponse of(String campaignId, Long clicks) {
        return new ClicksResponse(campaignId, clicks);
    }
}
