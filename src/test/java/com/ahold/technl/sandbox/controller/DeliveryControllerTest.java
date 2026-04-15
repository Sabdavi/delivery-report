package com.ahold.technl.sandbox.controller;


import com.ahold.technl.sandbox.exception.ApiExceptionHandler;
import com.ahold.technl.sandbox.exception.NoBusinessSummaryExistException;
import com.ahold.technl.sandbox.model.BusinessSummaryResponse;
import com.ahold.technl.sandbox.model.DeliveryStatus;
import com.ahold.technl.sandbox.model.DeliveryResponse;
import com.ahold.technl.sandbox.model.InvoiceElement;
import com.ahold.technl.sandbox.model.IssueInvoiceResponse;
import com.ahold.technl.sandbox.service.BusinessSummaryService;
import com.ahold.technl.sandbox.service.DeliveryService;
import com.ahold.technl.sandbox.service.InvoiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(DeliveryController.class)
@Import(ApiExceptionHandler.class)
public class DeliveryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private DeliveryService deliveryService;

    @MockBean
    private InvoiceService invoiceService;

    @MockBean
    private BusinessSummaryService businessSummaryService;

    @Test
    void creteDeliveryStatus_withCorrectInput_shouldReturnCorrectResponse() throws Exception {
        when(deliveryService.createDelivery(any())).thenReturn(
                new DeliveryResponse(
                        "123",
                        "vehicle-123",
                        "123 Main St",
                        Instant.parse("2024-06-01T10:00:00Z"),
                        null,
                        DeliveryStatus.IN_PROGRESS
                )
        );

        String requestBody = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z",
                    "status": "IN_PROGRESS"
                }
                """;

        mvc.perform(post("/deliveries")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.vehicleId").value("vehicle-123"))
                .andExpect(jsonPath("$.address").value("123 Main St"))
                .andExpect(jsonPath("$.startedAt").value("2024-06-01T10:00:00Z"))
                .andExpect(jsonPath("$.finishedAt").doesNotExist())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void createDelivery_withMissingRequiredField_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z"
                }
                """;

        mvc.perform(post("/deliveries")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("Request validation failed with status: status is required"));

        verifyNoInteractions(deliveryService);
    }

    @Test
    void createDelivery_withInvalidStartedAtFormat_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "09-10-2023 12:45:34",
                    "status": "IN_PROGRESS"
                }
                """;

        mvc.perform(post("/deliveries")
                .contentType("application/json")
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("startedAt must be a valid timestamp, e.g. 2023-10-09T12:45:34.678Z"));

        verifyNoInteractions(deliveryService);
    }

    @Test
    void createDeliveryStatus_withInvalidStatus_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z",
                    "status": "COMPLETE"
                }
                """;

        mvc.perform(post("/deliveries")
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("status must be one of IN_PROGRESS or DELIVERED"));

        verifyNoInteractions(deliveryService);
    }

    @Test
    void issueInvoice_withCorrectRequest_shouldReturnResponse() throws Exception {
        when(invoiceService.issueInvoice(any())).thenReturn(
                new IssueInvoiceResponse(
                        List.of(new InvoiceElement(
                                "7167fc04-0625-49fc-98a9-8785a4a32b60",
                                "e891827f-487f-4884-a8c3-77316212b81b"
                        ))
                )
        );

        String requestBody = """
            {
              "deliveryIds": [
                "7167fc04-0625-49fc-98a9-8785a4a32b60"
              ]
            }
            """;
        mvc.perform(post("/deliveries/invoice")
                        .content(requestBody)
                        .contentType("application/json"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").exists())
                .andExpect(jsonPath("$.[0].deliveryId").value("7167fc04-0625-49fc-98a9-8785a4a32b60"))
                .andExpect(jsonPath("$.[0].invoiceId").exists());

    }

    @Test
    void issueInvoice_withBlankDeliveryId_shouldReturnBadRequest() throws Exception {
        String requestBody = """
            {
              "deliveryIds": [
                ""
              ]
            }
            """;
        mvc.perform(post("/deliveries/invoice")
                        .content(requestBody)
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed with deliveryIds[0]: must not be blank"));

        verifyNoInteractions(deliveryService);
    }

    @Test
    void issueInvoice_withEmptyDeliveryId_shouldReturnBadRequest() throws Exception {
        String requestBody = """
            {
              "deliveryIds": []
            }
            """;
        mvc.perform(post("/deliveries/invoice")
                        .content(requestBody)
                        .contentType("application/json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed with deliveryIds: deliveryIds must not be empty"));

        verifyNoInteractions(deliveryService);
    }

    @Test
    void getBusinessSummary_withData_shouldReturnSummary() throws Exception {
        when(businessSummaryService.generateBusinessSummary()).thenReturn(
                new BusinessSummaryResponse(3, 240)
        );

        mvc.perform(get("/deliveries/business-summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.deliveries").value(3))
                .andExpect(jsonPath("$.averageMinutesBetweenDeliveryStart").value(240));
    }

    @Test
    void getBusinessSummary_withNoData_shouldReturn404() throws Exception {
        when(businessSummaryService.generateBusinessSummary())
                .thenThrow(new NoBusinessSummaryExistException("No deliveries exist in yesterday time window"));

        mvc.perform(get("/deliveries/business-summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("No deliveries exist in yesterday time window"));
    }
}
