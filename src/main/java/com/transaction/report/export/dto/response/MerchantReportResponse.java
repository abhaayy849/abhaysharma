package com.transaction.report.export.dto.response;

import com.transaction.report.export.enumClasses.ReportStatus;

public record MerchantReportResponse(
		String jobId, String reportType, ReportStatus status,MerchantReportJobResponseDto requestFilter) {

}
