package com.transaction.report.export.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MerchantReportJobResponseDto(
		  String startDate,              
	        String endDate,               
	        String reportType             
	      
		        
		) {

}
