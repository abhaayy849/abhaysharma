package com.transaction.report.export.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.dto.response.ReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;
import com.transaction.report.export.service.TransactionReportExportService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/reports")
@Slf4j
public class TransactionReportExportController {
	private final TransactionReportExportService reportExportService;

	public TransactionReportExportController(TransactionReportExportService reportExportService) {
		this.reportExportService = reportExportService;
	}

	@PostMapping("/initiate-download")
	public ResponseEntity<ResponseModel<?>> initiate(@RequestBody @Valid ReportJob request,
			@RequestHeader("Authentication") String jwtToken) {
		log.info("Report download request received | type={}", request.getReportType());
		return reportExportService.initiateDownload(request, jwtToken);
	}

	@GetMapping("/status/{jobId}")
	public ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(@PathVariable String jobId,
			@RequestHeader("Authentication") String jwtToken) {

		return reportExportService.getReportStatus(jobId, jwtToken);
	}

	@GetMapping("/download/{jobId}")
	public ResponseEntity<Resource> downloadReport(@PathVariable String jobId,
			@RequestHeader("Authentication") String jwtToken) {
		return reportExportService.downloadReport(jobId, jwtToken);
	}

	@GetMapping("/get-all-reports")
	public ResponseEntity<ResponseModel<List<ReportResponse>>> getAllReports(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestHeader("Authentication") String jwtToken) {

		return reportExportService.getAllReports(page, size, jwtToken);
	}

	@GetMapping("/get-all-virtual-accounts")
	public ResponseEntity<ResponseModel<List<String>>> getAllVirtualAccounts(
			@RequestHeader("Authentication") String jwtToken) {
		return reportExportService.getAllVirtualAccounts(jwtToken);
	}

}
