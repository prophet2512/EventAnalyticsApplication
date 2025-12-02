package com.dunnhumby.EventsAnalyticsApplication.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.Select;

import java.util.Map;

@Repository
@RequiredArgsConstructor
public class CampaignInsightsRepository {

    private final DynamoDbClient dynamoDbClient;

    @Value("${dynamodb.tables.ad-events}")
    private String tableName;

    private Long executeCountQuery(QueryRequest request) {
        long totalCount = 0;
        Map<String, AttributeValue> lastEvaluatedKey = null;

        do {
            var requestBuilder = request.toBuilder();
            if (lastEvaluatedKey != null) {
                requestBuilder.exclusiveStartKey(lastEvaluatedKey);
            }

            var response = dynamoDbClient.query(requestBuilder.build());
            totalCount += response.count();
            lastEvaluatedKey = response.lastEvaluatedKey();
        } while (lastEvaluatedKey != null && !lastEvaluatedKey.isEmpty());

        return totalCount;
    }

    public Long getClickCount(String campaignId) {
        var expressionValues = Map.of(":pk", AttributeValue.builder().s("CAMPAIGN#" + campaignId).build(), ":eventType", AttributeValue.builder().s("AD_CLICK").build());

        var request = QueryRequest.builder().tableName(tableName).keyConditionExpression("PK = :pk").filterExpression("eventType = :eventType").expressionAttributeValues(expressionValues).select(Select.COUNT).build();

        return executeCountQuery(request);
    }

    public Long getClickToBasketCount(String campaignId) {
        var expressionValues = Map.of(":pk", AttributeValue.builder().s("CAMPAIGN#" + campaignId).build(), ":eventType", AttributeValue.builder().s("ADD_TO_CART").build(), ":clicked", AttributeValue.builder().bool(true).build());

        var request = QueryRequest.builder().tableName(tableName).keyConditionExpression("PK = :pk").filterExpression("eventType = :eventType AND clickedAd = :clicked").expressionAttributeValues(expressionValues).select(Select.COUNT).build();

        return executeCountQuery(request);
    }

    public Long getImpressionCount(String campaignId) {
        var expressionValues = Map.of(":pk", AttributeValue.builder().s("CAMPAIGN#" + campaignId).build(), ":eventType", AttributeValue.builder().s("AD_IMPRESSION").build());

        var request = QueryRequest.builder().tableName(tableName).keyConditionExpression("PK = :pk").filterExpression("eventType = :eventType").expressionAttributeValues(expressionValues).select(Select.COUNT).build();

        return executeCountQuery(request);
    }

}
