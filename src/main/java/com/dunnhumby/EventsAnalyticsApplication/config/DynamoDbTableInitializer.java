package com.dunnhumby.EventsAnalyticsApplication.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;


@Log4j2
@Component
@RequiredArgsConstructor
public class DynamoDbTableInitializer {
    private final DynamoDbClient dynamoDbClient;

    @Value("${dynamodb.tables.ad-events}")
    private String adEventsTable;

    @PostConstruct
    public void initializeTables() {
        createAdEventsTable();
    }

    private void createAdEventsTable() {
        if (tableExists(adEventsTable)) {
            log.info("Table {} already exists", adEventsTable);
            return;
        }

        try {
            var request = CreateTableRequest.builder()
                    .tableName(adEventsTable)
                    .keySchema(
                            KeySchemaElement.builder().attributeName("PK").keyType(KeyType.HASH).build(),
                            KeySchemaElement.builder().attributeName("SK").keyType(KeyType.RANGE).build()
                    )
                    .attributeDefinitions(
                            AttributeDefinition.builder().attributeName("PK").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("SK").attributeType(ScalarAttributeType.S).build()
                    )
                    .provisionedThroughput(ProvisionedThroughput.builder()
                            .readCapacityUnits(5L)
                            .writeCapacityUnits(5L)
                            .build())
                    .build();

            dynamoDbClient.createTable(request);
            log.info("Created table: {}", adEventsTable);
        } catch (Exception e) {
            log.error("Failed to create table {}: {}", adEventsTable, e.getMessage());
        }
    }

    private boolean tableExists(String tableName) {
        try {
            var response = dynamoDbClient.listTables();
            return response.tableNames().contains(tableName);
        } catch (Exception e) {
            return false;
        }
    }

}
