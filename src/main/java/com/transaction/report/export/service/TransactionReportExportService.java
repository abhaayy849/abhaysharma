package com.transaction.report.export.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.dto.response.ReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;

public interface TransactionReportExportService {
	ResponseEntity<ResponseModel<?>> initiateDownload(ReportJob request, String jwtToken);

	ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(String jobId, String jwtToken);

	ResponseEntity<Resource> downloadReport(String jobId, String jwtToken);

	ResponseEntity<ResponseModel<List<ReportResponse>>> getAllReports(int page, int size, String jwtToken);

	ResponseEntity<ResponseModel<List<String>>> getAllVirtualAccounts(String jwtToken);
}
