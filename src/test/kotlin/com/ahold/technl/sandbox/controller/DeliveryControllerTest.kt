package com.ahold.technl.sandbox.controller

import com.ahold.technl.sandbox.exception.ApiExceptionHandler
import com.ahold.technl.sandbox.exception.NoBusinessSummaryExistException
import com.ahold.technl.sandbox.model.BusinessSummaryResponse
import com.ahold.technl.sandbox.model.DeliveryResponse
import com.ahold.technl.sandbox.model.DeliveryStatus
import com.ahold.technl.sandbox.model.InvoiceElement
import com.ahold.technl.sandbox.model.IssueInvoiceResponse
import com.ahold.technl.sandbox.service.BusinessSummaryService
import com.ahold.technl.sandbox.service.DeliveryService
import com.ahold.technl.sandbox.service.InvoiceService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Instant

@WebMvcTest(DeliveryController::class)
@Import(ApiExceptionHandler::class)
class DeliveryControllerTest {

    @Autowired
    lateinit var mvc: MockMvc

    @MockBean
    lateinit var deliveryService: DeliveryService

    @MockBean
    lateinit var invoiceService: InvoiceService

    @MockBean
    lateinit var businessSummaryService: BusinessSummaryService

    @Test
    fun `createDelivery with correct input should return 201 with response`() {
        whenever(deliveryService.createDelivery(any())).thenReturn(
            DeliveryResponse(
                id = "123",
                vehicleId = "vehicle-123",
                address = "123 Main St",
                startedAt = Instant.parse("2024-06-01T10:00:00Z"),
                finishedAt = null,
                status = DeliveryStatus.IN_PROGRESS
            )
        )

        mvc.post("/deliveries") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z",
                    "status": "IN_PROGRESS"
                }
            """.trimIndent()
        }.andExpect {
            status { isCreated() }
            content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { exists() }
            jsonPath("$.vehicleId") { value("vehicle-123") }
            jsonPath("$.address") { value("123 Main St") }
            jsonPath("$.startedAt") { value("2024-06-01T10:00:00Z") }
            jsonPath("$.finishedAt") { doesNotExist() }
            jsonPath("$.status") { value("IN_PROGRESS") }
        }
    }

    @Test
    fun `createDelivery with missing required field should return 400`() {
        mvc.post("/deliveries") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z"
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.timestamp") { exists() }
            jsonPath("$.message") { value("Request validation failed with status: status is required") }
        }

        verifyNoInteractions(deliveryService)
    }

    @Test
    fun `createDelivery with invalid startedAt format should return 400`() {
        mvc.post("/deliveries") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "09-10-2023 12:45:34",
                    "status": "IN_PROGRESS"
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.timestamp") { exists() }
            jsonPath("$.message") { value("startedAt must be a valid timestamp, e.g. 2023-10-09T12:45:34.678Z") }
        }

        verifyNoInteractions(deliveryService)
    }

    @Test
    fun `createDelivery with invalid status should return 400`() {
        mvc.post("/deliveries") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                    "vehicleId": "vehicle-123",
                    "address": "123 Main St",
                    "startedAt": "2024-06-01T10:00:00Z",
                    "status": "COMPLETE"
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.timestamp") { exists() }
            jsonPath("$.message") { value("status must be one of IN_PROGRESS or DELIVERED") }
        }

        verifyNoInteractions(deliveryService)
    }

    @Test
    fun `issueInvoice with correct request should return response`() {
        whenever(invoiceService.issueInvoice(any())).thenReturn(
            IssueInvoiceResponse(
                listOf(
                    InvoiceElement(
                        "7167fc04-0625-49fc-98a9-8785a4a32b60",
                        "e891827f-487f-4884-a8c3-77316212b81b"
                    )
                )
            )
        )

        mvc.post("/deliveries/invoice") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "deliveryIds": [
                    "7167fc04-0625-49fc-98a9-8785a4a32b60"
                  ]
                }
            """.trimIndent()
        }.andExpect {
            status { isOk() }
            content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
            jsonPath("$") { isArray() }
            jsonPath("$[0]") { exists() }
            jsonPath("$[0].deliveryId") { value("7167fc04-0625-49fc-98a9-8785a4a32b60") }
            jsonPath("$[0].invoiceId") { exists() }
        }
    }

    @Test
    fun `issueInvoice with blank deliveryId should return 400`() {
        whenever(invoiceService.issueInvoice(any())).thenThrow(
            IllegalArgumentException("Invalid UUID string: ")
        )

        mvc.post("/deliveries/invoice") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "deliveryIds": [""]
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.message") { exists() }
        }
    }

    @Test
    fun `issueInvoice with empty deliveryIds should return 400`() {
        mvc.post("/deliveries/invoice") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "deliveryIds": []
                }
            """.trimIndent()
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.message") { value("Request validation failed with deliveryIds: deliveryIds must not be empty") }
        }

        verifyNoInteractions(deliveryService)
    }

    @Test
    fun `getBusinessSummary with data should return summary`() {
        whenever(businessSummaryService.generateBusinessSummary()).thenReturn(
            BusinessSummaryResponse(3, 240)
        )

        mvc.get("/deliveries/business-summary").andExpect {
            status { isOk() }
            content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
            jsonPath("$.deliveries") { value(3) }
            jsonPath("$.averageMinutesBetweenDeliveryStart") { value(240) }
        }
    }

    @Test
    fun `getBusinessSummary with no data should return 404`() {
        whenever(businessSummaryService.generateBusinessSummary())
            .thenThrow(NoBusinessSummaryExistException("No deliveries exist in yesterday time window"))

        mvc.get("/deliveries/business-summary").andExpect {
            status { isNotFound() }
            jsonPath("$.timestamp") { exists() }
            jsonPath("$.message") { value("No deliveries exist in yesterday time window") }
        }
    }
}
