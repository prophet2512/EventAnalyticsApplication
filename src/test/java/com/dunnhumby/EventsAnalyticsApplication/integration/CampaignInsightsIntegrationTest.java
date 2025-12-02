package com.dunnhumby.EventsAnalyticsApplication.integration;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampaignInsightsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DynamoDbClient dynamoDbClient;

    @Value("${dynamodb.tables.ad-events}")
    private String tableName;

    private static final String TEST_CAMPAIGN = "TEST_CAMP001";

    @BeforeEach
    void setUp() {
        // Clean up test data
        deleteTestData();
        // Insert test data
        insertTestData();
    }

    @Test
    @DisplayName("should return correct clicks count from DynamoDB")
    void shouldReturnCorrectClicksCount() throws Exception {
        mockMvc.perform(get("/api/v1/ad/{campaignId}/clicks", TEST_CAMPAIGN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.campaignId").value(TEST_CAMPAIGN))
                .andExpect(jsonPath("$.clicks").value(3));
    }

    @Test
    @DisplayName("should return correct impressions count from DynamoDB")
    void shouldReturnCorrectImpressionsCount() throws Exception {
        mockMvc.perform(get("/api/v1/ad/{campaignId}/impressions", TEST_CAMPAIGN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.campaignId").value(TEST_CAMPAIGN))
                .andExpect(jsonPath("$.impressions").value(5));
    }

    @Test
    @DisplayName("should return correct click to basket count from DynamoDB")
    void shouldReturnCorrectClickToBasketCount() throws Exception {
        mockMvc.perform(get("/api/v1/ad/{campaignId}/clickToBasket", TEST_CAMPAIGN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.campaignId").value(TEST_CAMPAIGN))
                .andExpect(jsonPath("$.clickToBasketCount").value(2));
    }

    @Test
    @DisplayName("should return zero for non-existent campaign")
    void shouldReturnZeroForNonExistentCampaign() throws Exception {
        mockMvc.perform(get("/api/v1/ad/{campaignId}/clicks", "NON_EXISTENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clicks").value(0));
    }

    private void insertTestData() {
        var baseTime = Instant.now().toEpochMilli();

        // 5 impressions
        for (int i = 0; i < 5; i++) {
            saveEvent(TEST_CAMPAIGN, "USER00" + i, baseTime + i, "AD_IMPRESSION", false, null);
        }

        // 3 clicks
        for (int i = 0; i < 3; i++) {
            saveEvent(TEST_CAMPAIGN, "USER00" + i, baseTime + 100 + i, "AD_CLICK", false, null);
        }

        // 2 add to cart with clickedAd=true
        for (int i = 0; i < 2; i++) {
            saveEvent(TEST_CAMPAIGN, "USER00" + i, baseTime + 200 + i, "ADD_TO_CART", true, "PROD00" + i);
        }

        // 1 add to cart with clickedAd=false (should not count)
        saveEvent(TEST_CAMPAIGN, "USER005", baseTime + 300, "ADD_TO_CART", false, "PROD005");
    }

    private void saveEvent(String campaignId, String userId, long timestamp,
                           String eventType, boolean clickedAd, String productId) {
        var item = new HashMap<String, AttributeValue>();
        item.put("PK", AttributeValue.builder().s("CAMPAIGN#" + campaignId).build());
        item.put("SK", AttributeValue.builder().s(timestamp + "#" + userId).build());
        item.put("campaignId", AttributeValue.builder().s(campaignId).build());
        item.put("userId", AttributeValue.builder().s(userId).build());
        item.put("eventType", AttributeValue.builder().s(eventType).build());
        item.put("timestamp", AttributeValue.builder().n(String.valueOf(timestamp)).build());
        item.put("clickedAd", AttributeValue.builder().bool(clickedAd).build());

        if (productId != null) {
            item.put("productId", AttributeValue.builder().s(productId).build());
        }

        var request = PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build();

        dynamoDbClient.putItem(request);
    }

    private void deleteTestData() {
        try {
            var scanRequest = ScanRequest.builder()
                    .tableName(tableName)
                    .filterExpression("begins_with(PK, :pk)")
                    .expressionAttributeValues(Map.of(
                            ":pk", AttributeValue.builder().s("CAMPAIGN#" + TEST_CAMPAIGN).build()))
                    .build();

            var response = dynamoDbClient.scan(scanRequest);

            for (var item : response.items()) {
                var deleteRequest = DeleteItemRequest.builder()
                        .tableName(tableName)
                        .key(Map.of(
                                "PK", item.get("PK"),
                                "SK", item.get("SK")))
                        .build();
                dynamoDbClient.deleteItem(deleteRequest);
            }
        } catch (Exception e) {
            // Table might not exist yet
        }
    }
}