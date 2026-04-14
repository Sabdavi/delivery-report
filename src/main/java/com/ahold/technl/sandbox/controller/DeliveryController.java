package com.ahold.technl.sandbox.controller;

import com.ahold.technl.sandbox.model.BusinessSummaryResponse;
import com.ahold.technl.sandbox.model.DeliveryRequest;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import com.ahold.technl.sandbox.model.IssueInvoiceRequest;
import com.ahold.technl.sandbox.model.IssueInvoiceResponse;
import com.ahold.technl.sandbox.service.BusinessSummaryService;
import com.ahold.technl.sandbox.service.DeliveryService;
import com.ahold.technl.sandbox.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Deliveries", description = "Delivery operations")
@AllArgsConstructor
@RestController
@RequestMapping("/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final InvoiceService invoiceService;
    private final BusinessSummaryService businessSummaryService;

    @Operation(summary = "Create a delivery")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Delivery created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation or parsing error"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal error"
                   )
    })
    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(@Valid @RequestBody DeliveryRequest request) {
        DeliveryResponse delivery = deliveryService.createDelivery(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(delivery);
    }

    @PostMapping("/invoice")
    @Operation(
            summary = "Issue invoices for deliveries",
            description = "Issues invoice IDs for the given list of delivery IDs."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Invoices issued"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid delivery IDs or malformed request"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal error"
            )
    })
    public ResponseEntity<IssueInvoiceResponse> issueInvoice(@Valid @RequestBody IssueInvoiceRequest request) {
        IssueInvoiceResponse issueInvoiceResponse = invoiceService.issueInvoice(request);
        return ResponseEntity.ok(issueInvoiceResponse);
    }

    @Operation(
            summary = "Generate business summary",
            description = "Returns delivery count and average minutes between delivery start times."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Summary generated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No business summary available"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal error"
            )
    })
    @GetMapping("/business-summary")
    public ResponseEntity<BusinessSummaryResponse> generateBusinessSummary() {
        BusinessSummaryResponse businessSummaryResponse = businessSummaryService.generateBusinessSummary();
        return ResponseEntity.ok(businessSummaryResponse);
    }
}
