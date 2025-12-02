package com.dunnhumby.EventsAnalyticsApplication.model;

public record AdEvent(
        String pk,
        String sk,
        String campaignId,
        String userId,
        String eventType,
        Long timestamp,
        Boolean clickedAd,
        String productId
) {
    public static AdEvent of(String campaignId, String userId, String eventType, Long timestamp, Boolean clickedAd, String productId){
        return new AdEvent(
                "CAMPAIGN#" + campaignId,
                timestamp + "#" + userId,
                campaignId,
                userId,
                eventType,
                timestamp,
                clickedAd,
                productId
        );
    }
}
