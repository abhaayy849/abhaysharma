package com.transaction.report.export.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.dto.response.MerchantReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;

public interface MerchantCsvDownloadservice {



	ResponseEntity<ResponseModel<?>> initiateDownload(MerchantReportArchive request, String jwtToken );
	
	 ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(String jobId,String jwtToken);
	 
	  ResponseEntity<Resource> downloadReport(String jobId,String jwtToken);
	  
	  ResponseEntity<ResponseModel<List<MerchantReportResponse>>> getAll(int page, int size, String jwtToken);

	  ResponseEntity<ResponseModel<MerchantReportResponse>> getByJobId(String jobId, String jwtToken);
}
