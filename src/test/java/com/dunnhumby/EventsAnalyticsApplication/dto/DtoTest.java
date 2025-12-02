package com.dunnhumby.EventsAnalyticsApplication.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DtoTest {

    @Test
    @DisplayName("ClicksResponse should create correctly with factory method")
    void clicksResponseShouldCreateCorrectly() {
        var response = ClicksResponse.of("CAMP001", 100L);

        assertThat(response.campaignId()).isEqualTo("CAMP001");
        assertThat(response.clicks()).isEqualTo(100L);
    }

    @Test
    @DisplayName("ImpressionsResponse should create correctly with factory method")
    void impressionsResponseShouldCreateCorrectly() {
        var response = ImpressionsResponse.of("CAMP001", 5000L);

        assertThat(response.campaignId()).isEqualTo("CAMP001");
        assertThat(response.impressions()).isEqualTo(5000L);
    }

    @Test
    @DisplayName("ClickToBasketResponse should create correctly with factory method")
    void clickToBasketResponseShouldCreateCorrectly() {
        var response = ClickToBasketResponse.of("CAMP001", 75L);

        assertThat(response.campaignId()).isEqualTo("CAMP001");
        assertThat(response.clickToBasketCount()).isEqualTo(75L);
    }

    @Test
    @DisplayName("Records should implement equals and hashCode correctly")
    void recordsShouldImplementEqualsCorrectly() {
        var response1 = ClicksResponse.of("CAMP001", 100L);
        var response2 = ClicksResponse.of("CAMP001", 100L);
        var response3 = ClicksResponse.of("CAMP002", 100L);

        assertThat(response1).isEqualTo(response2);
        assertThat(response1).isNotEqualTo(response3);
        assertThat(response1.hashCode()).isEqualTo(response2.hashCode());
    }
}
