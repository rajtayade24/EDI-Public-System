package com.projects.complaintManagementSystem.service;

import java.io.ByteArrayOutputStream;

public interface PdfReportService {
    ByteArrayOutputStream generateComplaintReport(String complaintId);
    ByteArrayOutputStream generateAuditSummaryReport();
}