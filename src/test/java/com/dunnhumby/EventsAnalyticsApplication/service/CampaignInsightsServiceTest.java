package com.dunnhumby.EventsAnalyticsApplication.service;

import com.dunnhumby.EventsAnalyticsApplication.repository.CampaignInsightsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignInsightsServiceTest {

    @Mock
    private CampaignInsightsRepository repository;

    private CampaignInsightsService service;

    private static final String CAMPAIGN_ID = "CAMP001";

    @BeforeEach
    void setUp() {
        service = new CampaignInsightsService(repository);
    }

    @Nested
    @DisplayName("getClicks")
    class GetClicksTests {

        @Test
        @DisplayName("should return clicks response with correct count")
        void shouldReturnClicksResponse() {
            when(repository.getClickCount(CAMPAIGN_ID)).thenReturn(150L);

            var response = service.getClicks(CAMPAIGN_ID);

            assertThat(response.campaignId()).isEqualTo(CAMPAIGN_ID);
            assertThat(response.clicks()).isEqualTo(150L);
            verify(repository).getClickCount(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero clicks when no data exists")
        void shouldReturnZeroClicks() {
            when(repository.getClickCount(CAMPAIGN_ID)).thenReturn(0L);

            var response = service.getClicks(CAMPAIGN_ID);

            assertThat(response.clicks()).isZero();
        }
    }

    @Nested
    @DisplayName("getImpressions")
    class GetImpressionsTests {

        @Test
        @DisplayName("should return impressions response with correct count")
        void shouldReturnImpressionsResponse() {
            when(repository.getImpressionCount(CAMPAIGN_ID)).thenReturn(5000L);

            var response = service.getImpressions(CAMPAIGN_ID);

            assertThat(response.campaignId()).isEqualTo(CAMPAIGN_ID);
            assertThat(response.impressions()).isEqualTo(5000L);
            verify(repository).getImpressionCount(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero impressions when no data exists")
        void shouldReturnZeroImpressions() {
            when(repository.getImpressionCount(CAMPAIGN_ID)).thenReturn(0L);

            var response = service.getImpressions(CAMPAIGN_ID);

            assertThat(response.impressions()).isZero();
        }
    }

    @Nested
    @DisplayName("getClickToBasket")
    class GetClickToBasketTests {

        @Test
        @DisplayName("should return click to basket response with correct count")
        void shouldReturnClickToBasketResponse() {
            when(repository.getClickToBasketCount(CAMPAIGN_ID)).thenReturn(75L);

            var response = service.getClickToBasket(CAMPAIGN_ID);

            assertThat(response.campaignId()).isEqualTo(CAMPAIGN_ID);
            assertThat(response.clickToBasketCount()).isEqualTo(75L);
            verify(repository).getClickToBasketCount(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero click to basket when no conversions")
        void shouldReturnZeroClickToBasket() {
            when(repository.getClickToBasketCount(CAMPAIGN_ID)).thenReturn(0L);

            var response = service.getClickToBasket(CAMPAIGN_ID);

            assertThat(response.clickToBasketCount()).isZero();
        }
    }
}