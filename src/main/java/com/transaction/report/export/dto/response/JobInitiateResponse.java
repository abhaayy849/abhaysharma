package com.transaction.report.export.dto.response;

public record JobInitiateResponse(
        String jobId,
        String reportType,
        String status
) {}
