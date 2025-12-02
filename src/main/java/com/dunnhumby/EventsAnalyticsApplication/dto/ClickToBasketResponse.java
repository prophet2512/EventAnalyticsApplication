package com.dunnhumby.EventsAnalyticsApplication.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing click to basket conversion count for a campaign")
public record ClickToBasketResponse(
        @Schema(description = "Unique identifier of the campaign", example = "CAMP001")
        String campaignId,

        @Schema(description = "Number of customers who added to cart after clicking the ad", example = "75")
        Long clickToBasketCount
) {
    public static ClickToBasketResponse of(String campaignId, Long clickToBasketCount) {
        return new ClickToBasketResponse(campaignId, clickToBasketCount);
    }
}
