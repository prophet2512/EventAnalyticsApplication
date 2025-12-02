package com.dunnhumby.EventsAnalyticsApplication.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

@Log4j2
@Component
@Profile("dev")
@RequiredArgsConstructor
public class SampleDataLoader {

    private final DynamoDbClient dynamoDbClient;

    @Value("${dynamodb.tables.ad-events}")
    private String tableName;

    @PostConstruct
    public void loadSampleData() throws InterruptedException {
        Thread.sleep(2000);
        log.info("Loading sample data...");

        var campaigns = new String[]{"CAMP001", "CAMP002"};
        var users = new String[]{"USER001", "USER002", "USER003", "USER004", "USER005"};
        var random = ThreadLocalRandom.current();

        for (var campaignId : campaigns) {
            for (int i = 0; i < 100; i++) {
                var userId = users[random.nextInt(users.length)];
                var timestamp = Instant.now().minusSeconds(random.nextInt(86400)).toEpochMilli();
                saveEvent(campaignId, userId, timestamp, "AD_IMPRESSION", false, null);
            }

            for (int i = 0; i < 25; i++) {
                var userId = users[random.nextInt(users.length)];
                var timestamp = Instant.now().minusSeconds(random.nextInt(86400)).toEpochMilli();
                saveEvent(campaignId, userId, timestamp, "AD_CLICK", false, null);
            }

            for (int i = 0; i < 15; i++) {
                var userId = users[random.nextInt(users.length)];
                var timestamp = Instant.now().minusSeconds(random.nextInt(86400)).toEpochMilli();
                var clickedAd = random.nextBoolean();
                var productId = "PROD00" + (random.nextInt(5) + 1);
                saveEvent(campaignId, userId, timestamp, "ADD_TO_CART", clickedAd, productId);
            }
        }

        log.info("Sample data loaded successfully");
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
}
