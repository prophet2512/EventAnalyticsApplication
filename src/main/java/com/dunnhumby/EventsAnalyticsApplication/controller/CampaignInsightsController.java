package com.dunnhumby.EventsAnalyticsApplication.controller;

import com.dunnhumby.EventsAnalyticsApplication.dto.ClickToBasketResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ClicksResponse;
import com.dunnhumby.EventsAnalyticsApplication.dto.ImpressionsResponse;
import com.dunnhumby.EventsAnalyticsApplication.service.CampaignInsightsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Log4j2
@RestController
@RequestMapping("/api/v1/ad")
@RequiredArgsConstructor
@Tag(name = "Campaign Insights", description = "APIs for accessing campaign performance metrics")
public class CampaignInsightsController {

    private final CampaignInsightsService service;

    @Operation(
            summary = "Get ad clicks",
            description = "Returns the number of customers who clicked on the ad for a specific campaign"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved click count",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClicksResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    @GetMapping("/{campaignId}/clicks")
    public ResponseEntity<ClicksResponse> getClicks(
            @Parameter(description = "Unique identifier of the campaign", example = "CAMP001")
            @PathVariable String campaignId) {
        log.info("Received request for clicks - campaignId: {}", campaignId);
        var response = service.getClicks(campaignId);
        log.info("Returning clicks response: {}", response);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get ad impressions",
            description = "Returns the number of customers who viewed the ad for a specific campaign"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved impression count",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ImpressionsResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    @GetMapping("/{campaignId}/impressions")
    public ResponseEntity<ImpressionsResponse> getImpressions(
            @Parameter(description = "Unique identifier of the campaign", example = "CAMP001")
            @PathVariable String campaignId) {
        log.info("Received request for impressions - campaignId: {}", campaignId);
        var response = service.getImpressions(campaignId);
        log.info("Returning impressions response: {}", response);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get click to basket conversions",
            description = "Returns the number of customers who added a product to their cart after clicking on the ad"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved click to basket count",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClickToBasketResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content
            )
    })
    @GetMapping("/{campaignId}/clickToBasket")
    public ResponseEntity<ClickToBasketResponse> getClickToBasket(
            @Parameter(description = "Unique identifier of the campaign", example = "CAMP001")
            @PathVariable String campaignId) {
        log.info("Received request for clickToBasket - campaignId: {}", campaignId);
        var response = service.getClickToBasket(campaignId);
        log.info("Returning clickToBasket response: {}", response);
        return ResponseEntity.ok(response);
    }
}
