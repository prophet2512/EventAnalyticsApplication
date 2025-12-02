package com.dunnhumby.EventsAnalyticsApplication.controller;

import com.dunnhumby.EventsAnalyticsApplication.dto.ClickToBasketResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ClicksResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ImpressionsResponse;
import com.dunnhumby.EventsAnalyticsApplication.service.CampaignInsightsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CampaignInsightsController.class)
public class CampaignInsightsControllerTest {

    private static final String BASE_URL = "/api/v1/ad";
    private static final String CAMPAIGN_ID = "CAMP001";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CampaignInsightsService service;

    @Nested
    @DisplayName("GET /ad/{campaignId}/clicks")
    class GetClicksTests {

        @Test
        @DisplayName("should return clicks count for valid campaign")
        void shouldReturnClicksForValidCampaign() throws Exception {
            var response = ClicksResponse.of(CAMPAIGN_ID, 150L);
            when(service.getClicks(CAMPAIGN_ID)).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/clicks", CAMPAIGN_ID)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$.campaignId").value(CAMPAIGN_ID)).andExpect(jsonPath("$.clicks").value(150));

            verify(service).getClicks(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero clicks for campaign with no data")
        void shouldReturnZeroClicksForEmptyCampaign() throws Exception {
            var response = ClicksResponse.of("CAMP999", 0L);
            when(service.getClicks("CAMP999")).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/clicks", "CAMP999")).andExpect(status().isOk()).andExpect(jsonPath("$.campaignId").value("CAMP999")).andExpect(jsonPath("$.clicks").value(0));
        }
    }

    @Nested
    @DisplayName("GET /ad/{campaignId}/impressions")
    class GetImpressionsTests {

        @Test
        @DisplayName("should return impressions count for valid campaign")
        void shouldReturnImpressionsForValidCampaign() throws Exception {
            var response = ImpressionsResponse.of(CAMPAIGN_ID, 5000L);
            when(service.getImpressions(CAMPAIGN_ID)).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/impressions", CAMPAIGN_ID)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$.campaignId").value(CAMPAIGN_ID)).andExpect(jsonPath("$.impressions").value(5000));

            verify(service).getImpressions(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero impressions for campaign with no data")
        void shouldReturnZeroImpressionsForEmptyCampaign() throws Exception {
            var response = ImpressionsResponse.of("CAMP999", 0L);
            when(service.getImpressions("CAMP999")).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/impressions", "CAMP999")).andExpect(status().isOk()).andExpect(jsonPath("$.impressions").value(0));
        }
    }

    @Nested
    @DisplayName("GET /ad/{campaignId}/clickToBasket")
    class GetClickToBasketTests {

        @Test
        @DisplayName("should return click to basket count for valid campaign")
        void shouldReturnClickToBasketForValidCampaign() throws Exception {
            var response = ClickToBasketResponse.of(CAMPAIGN_ID, 75L);
            when(service.getClickToBasket(CAMPAIGN_ID)).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/clickToBasket", CAMPAIGN_ID)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$.campaignId").value(CAMPAIGN_ID)).andExpect(jsonPath("$.clickToBasketCount").value(75));

            verify(service).getClickToBasket(CAMPAIGN_ID);
        }

        @Test
        @DisplayName("should return zero click to basket for campaign with no conversions")
        void shouldReturnZeroClickToBasketForEmptyCampaign() throws Exception {
            var response = ClickToBasketResponse.of("CAMP999", 0L);
            when(service.getClickToBasket("CAMP999")).thenReturn(response);

            mockMvc.perform(get(BASE_URL + "/{campaignId}/clickToBasket", "CAMP999")).andExpect(status().isOk()).andExpect(jsonPath("$.clickToBasketCount").value(0));
        }
    }
}
