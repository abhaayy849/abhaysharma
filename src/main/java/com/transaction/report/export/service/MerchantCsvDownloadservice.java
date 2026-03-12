package com.transaction.report.export.service;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;

public interface MerchantCsvDownloadservice {



	ResponseEntity<ResponseModel<?>> initiateDownload(MerchantReportArchive request, String jwtToken );
	
	 ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(String jobId,String jwtToken);
	 
	  ResponseEntity<Resource> downloadReport(String jobId,String jwtToken);
	
}
