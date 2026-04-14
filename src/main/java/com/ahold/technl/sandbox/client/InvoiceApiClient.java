package com.ahold.technl.sandbox.client;

import com.ahold.technl.sandbox.model.InvoiceRequest;
import com.ahold.technl.sandbox.model.InvoiceResponse;

public interface InvoiceApiClient {
    InvoiceResponse issueInvoice(InvoiceRequest invoiceRequest);
}
