package com.ahold.technl.sandbox.service

import com.ahold.technl.sandbox.model.BusinessSummaryResponse

interface BusinessSummaryService {
    fun generateBusinessSummary(): BusinessSummaryResponse
}
