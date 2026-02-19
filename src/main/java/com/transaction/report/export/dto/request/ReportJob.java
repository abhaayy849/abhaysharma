package com.transaction.report.export.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class ReportJob {
	@Pattern(regexp = "^$|\\d{4}-\\d{2}-\\d{2}$", message = "Invalid startDate format. Allowed format: yyyy-MM-dd")
	private String startDate;

	@Pattern(regexp = "^$|\\d{4}-\\d{2}-\\d{2}$", message = "Invalid endDate format. Allowed format: yyyy-MM-dd")
	private String endDate;

	@Pattern(regexp = "^$|\\d{4}-\\d{2}-\\d{2}$", message = "Invalid date format. Allowed format: yyyy-MM-dd")
	private String date;

	@NotBlank(message = "Report type is required")
	@Pattern(regexp = "(?i)payin|payout|settlement|withdrawal", message = "Invalid report type. Allowed values: payin, payout, settlement, withdrawal")
	private String reportType;

	private List<String> merchantIds;
	private List<String> sids; // Required only for payin
    private String virtualAccountNumber; // Required only for payout
}
