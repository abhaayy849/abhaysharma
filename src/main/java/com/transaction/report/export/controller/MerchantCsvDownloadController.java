package com.transaction.report.export.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.dto.response.MerchantReportResponse;
import com.transaction.report.export.dto.response.ReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;
import com.transaction.report.export.service.MerchantCsvDownloadservice;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;



@RestController
@RequestMapping("/merchant/CSV/")
@CrossOrigin("*")
@Slf4j
public class MerchantCsvDownloadController {

	@Autowired
	private MerchantCsvDownloadservice service;


	@PostMapping("/reports/initiate-download")
	public ResponseEntity<ResponseModel<?>> initiate(
	        @Valid @RequestBody MerchantReportArchive request,
	        @RequestHeader("Authentication") String jwtToken){

	    log.info("Token received: {}", jwtToken);
	    log.info("processing for report download {}", request.getReportType());

	    return service.initiateDownload(request, jwtToken);
	}
	@GetMapping("/reports/status/{jobId}")
	public ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(@PathVariable String jobId,@RequestHeader("Authentication") String jwtToken) {
		log.info("Request received: getReportStatus | jobId={} | jwtToken={}", jobId, jwtToken);
		return service.getReportStatus(jobId,jwtToken);
	}
	
	@GetMapping("/reports/download/{jobId}")
	public ResponseEntity<Resource> downloadReport(@PathVariable String jobId, @RequestHeader("Authentication") String jwtToken) {
		log.info("Download report requested | jobId={}", jobId);
		return service.downloadReport(jobId,jwtToken);
		
	}
	
	@GetMapping("/get-all")
	public ResponseEntity<ResponseModel<List<MerchantReportResponse>>> getAllReports(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestHeader("Authentication") String jwtToken) {

		return service.getAll(page, size, jwtToken);
		
	}
	@GetMapping("/getBy{jobId}")
	public ResponseEntity<ResponseModel<MerchantReportResponse>> getByJobId(
	        @PathVariable String jobId,
	        @RequestHeader("Authentication") String jwtToken) {

	    return service.getByJobId(jobId, jwtToken);
	}
	
	

	
	
	
	
	
	
	
	
	
	
	
	
}
