package com.ahold.technl.sandbox.service;


import com.ahold.technl.sandbox.model.IssueInvoiceRequest;
import com.ahold.technl.sandbox.model.IssueInvoiceResponse;



public interface InvoiceService {
    IssueInvoiceResponse issueInvoice(IssueInvoiceRequest issueInvoiceRequest);
}
