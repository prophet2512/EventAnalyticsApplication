package com.dunnhumby.EventsAnalyticsApplication.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignInsightsRepositoryTest {

    @Mock
    private DynamoDbClient dynamoDbClient;

    @Captor
    private ArgumentCaptor<QueryRequest> queryRequestCaptor;

    private CampaignInsightsRepository repository;

    private static final String TABLE_NAME = "AdEvents";
    private static final String CAMPAIGN_ID = "CAMP001";

    @BeforeEach
    void setUp() throws Exception {
        repository = new CampaignInsightsRepository(dynamoDbClient);

        // Set tableName via reflection since @Value won't work in unit test
        Field tableNameField = CampaignInsightsRepository.class.getDeclaredField("tableName");
        tableNameField.setAccessible(true);
        tableNameField.set(repository, TABLE_NAME);
    }

    @Nested
    @DisplayName("getClickCount")
    class GetClickCountTests {

        @Test
        @DisplayName("should query DynamoDB with correct parameters for clicks")
        void shouldQueryWithCorrectParameters() {
            var response = QueryResponse.builder()
                    .count(25)
                    .lastEvaluatedKey(Collections.emptyMap())
                    .build();
            when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(response);

            var result = repository.getClickCount(CAMPAIGN_ID);

            verify(dynamoDbClient).query(queryRequestCaptor.capture());
            var capturedRequest = queryRequestCaptor.getValue();

            assertThat(capturedRequest.tableName()).isEqualTo(TABLE_NAME);
            assertThat(capturedRequest.keyConditionExpression()).isEqualTo("PK = :pk");
            assertThat(capturedRequest.filterExpression()).isEqualTo("eventType = :eventType");
            assertThat(capturedRequest.expressionAttributeValues().get(":pk").s())
                    .isEqualTo("CAMPAIGN#" + CAMPAIGN_ID);
            assertThat(capturedRequest.expressionAttributeValues().get(":eventType").s())
                    .isEqualTo("AD_CLICK");
            assertThat(result).isEqualTo(25L);
        }

        @Test
        @DisplayName("should return zero when no clicks found")
        void shouldReturnZeroWhenNoClicks() {
            var response = QueryResponse.builder()
                    .count(0)
                    .lastEvaluatedKey(Collections.emptyMap())
                    .build();
            when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(response);

            var result = repository.getClickCount(CAMPAIGN_ID);

            assertThat(result).isZero();
        }
    }

    @Nested
    @DisplayName("getImpressionCount")
    class GetImpressionCountTests {

        @Test
        @DisplayName("should query DynamoDB with correct parameters for impressions")
        void shouldQueryWithCorrectParameters() {
            var response = QueryResponse.builder()
                    .count(100)
                    .lastEvaluatedKey(Collections.emptyMap())
                    .build();
            when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(response);

            var result = repository.getImpressionCount(CAMPAIGN_ID);

            verify(dynamoDbClient).query(queryRequestCaptor.capture());
            var capturedRequest = queryRequestCaptor.getValue();

            assertThat(capturedRequest.expressionAttributeValues().get(":eventType").s())
                    .isEqualTo("AD_IMPRESSION");
            assertThat(result).isEqualTo(100L);
        }
    }

    @Nested
    @DisplayName("getClickToBasketCount")
    class GetClickToBasketCountTests {

        @Test
        @DisplayName("should query DynamoDB with correct parameters for click to basket")
        void shouldQueryWithCorrectParameters() {
            var response = QueryResponse.builder()
                    .count(15)
                    .lastEvaluatedKey(Collections.emptyMap())
                    .build();
            when(dynamoDbClient.query(any(QueryRequest.class))).thenReturn(response);

            var result = repository.getClickToBasketCount(CAMPAIGN_ID);

            verify(dynamoDbClient).query(queryRequestCaptor.capture());
            var capturedRequest = queryRequestCaptor.getValue();

            assertThat(capturedRequest.filterExpression())
                    .isEqualTo("eventType = :eventType AND clickedAd = :clicked");
            assertThat(capturedRequest.expressionAttributeValues().get(":eventType").s())
                    .isEqualTo("ADD_TO_CART");
            assertThat(capturedRequest.expressionAttributeValues().get(":clicked").bool())
                    .isTrue();
            assertThat(result).isEqualTo(15L);
        }
    }

    @Nested
    @DisplayName("Pagination")
    class PaginationTests {

        @Test
        @DisplayName("should handle paginated results correctly")
        void shouldHandlePagination() {
            var firstResponse = QueryResponse.builder()
                    .count(100)
                    .lastEvaluatedKey(Collections.singletonMap("PK",
                            software.amazon.awssdk.services.dynamodb.model.AttributeValue.builder()
                                    .s("CAMPAIGN#CAMP001").build()))
                    .build();
            var secondResponse = QueryResponse.builder()
                    .count(50)
                    .lastEvaluatedKey(Collections.emptyMap())
                    .build();

            when(dynamoDbClient.query(any(QueryRequest.class)))
                    .thenReturn(firstResponse)
                    .thenReturn(secondResponse);

            var result = repository.getClickCount(CAMPAIGN_ID);

            assertThat(result).isEqualTo(150L);
        }
    }
}
