package com.transaction.report.export.dto.response;

import com.transaction.report.export.enumClasses.ReportStatus;

public record ReportStatusResponse(String jobId, String reportType, ReportStatus status) {

}
