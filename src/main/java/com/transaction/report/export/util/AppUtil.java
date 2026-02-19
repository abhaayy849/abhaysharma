package com.transaction.report.export.util;

import java.util.List;
import java.util.stream.Collectors;

import com.transaction.report.export.dto.request.ReportJob;

public class AppUtil {
	public static String getTableName(String reportType) {

		return switch (reportType.toLowerCase()) {

		case "payin" -> "payment_master_table";
		case "payout" -> "merchant_payout_register";
		case "settlement" -> "settlement_repot";
		case "withdrawal" -> "merchant_withdrawal_report";

		default -> throw new IllegalArgumentException("Invalid Report Type");
		};
	}

	public static String buildMerchantConditionWithId(List<String> merchantIds) {

		if (merchantIds == null || merchantIds.isEmpty()) {
			return ""; // No filter for ALL merchants
		}

		String mids = merchantIds.stream().map(mid -> "'" + mid + "'").collect(Collectors.joining(","));

		return " AND mid IN (" + mids + ")";
	}

	public static String buildMerchantConditionWithDate(ReportJob job) {
	    String startDate = job.getStartDate();
	    String endDate = job.getEndDate();
	    String date = job.getDate();
	    boolean isPayin = "payin".equalsIgnoreCase(job.getReportType());

	    String column = isPayin ? "txn_date" : "create_date_time";

	    if (date != null && !date.isBlank()) {
	        return String.format("WHERE %s::date = '%s'", column, date);
	    } else if (startDate != null && !startDate.isBlank() && endDate != null && !endDate.isBlank()) {
	        return String.format("WHERE %s::date BETWEEN '%s' AND '%s'", column, startDate, endDate);
	    } else {
	        throw new IllegalArgumentException(
	            "Invalid request: Either 'date' or both 'startDate' and 'endDate' must be provided"
	        );
	    }
	}
	public static String getColumnName(String reportType) {

		return switch (reportType.toLowerCase()) {

		case "payin" ->  AppConstant.PAYIN_COLUMNS;
		case "payout" ->  AppConstant.PAYOUT_COLUMNS;
		case "settlement" ->  AppConstant.SETTLEMENT_COLUMNS;
		case "withdrawal" -> AppConstant.WITHDRAWAL_COLUMNS;

		default -> throw new IllegalArgumentException("Invalid Report Type");
		};
	}

	public static String buildMerchantConditionWithSid(ReportJob job) {
		List<String> merchantSids = job.getSids();
		if(job.getReportType().equalsIgnoreCase("payin")&& merchantSids!=null&& !merchantSids.isEmpty() ) {
			String sids = merchantSids.stream().map(sid -> "'" + sid + "'").collect(Collectors.joining(","));

			return " AND sid IN (" + sids + ")";
		}
		return "";
	}

	public static String buildMerchantConditionWithVirtualAccount(ReportJob job) {
	    String virtualAccountNumber = job.getVirtualAccountNumber();
	    if ("payout".equalsIgnoreCase(job.getReportType())
	            && virtualAccountNumber != null
	            && !virtualAccountNumber.isBlank()) {

	        return " AND virtual_account_number = '" + virtualAccountNumber + "'";
	    }
	    return "";
	}

}
