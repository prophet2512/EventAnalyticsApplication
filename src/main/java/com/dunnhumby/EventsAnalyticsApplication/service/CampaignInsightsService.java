package com.dunnhumby.EventsAnalyticsApplication.service;

import com.dunnhumby.EventsAnalyticsApplication.dto.ClickToBasketResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ClicksResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ImpressionsResponse;
import com.dunnhumby.EventsAnalyticsApplication.repository.CampaignInsightsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CampaignInsightsService {

    private final CampaignInsightsRepository repository;

    public ClicksResponse getClicks(String campaignId) {
        var clicks = repository.getClickCount(campaignId);
        return ClicksResponse.of(campaignId, clicks);
    }

    public ImpressionsResponse getImpressions(String campaignId) {
        var impressions = repository.getImpressionCount(campaignId);
        return ImpressionsResponse.of(campaignId, impressions);
    }

    public ClickToBasketResponse getClickToBasket(String campaignId) {
        var clickToBasket = repository.getClickToBasketCount(campaignId);
        return ClickToBasketResponse.of(campaignId, clickToBasket);
    }
}
