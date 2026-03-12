package com.transaction.report.export.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.transaction.report.export.dto.request.MerchantReportArchive;


public class AppUtility {

	private static final Logger LOGGER = LoggerFactory.getLogger(AppUtility.class);

	public static String getDecimalValue(String input) {
		BigDecimal bd = new BigDecimal(input).setScale(2, RoundingMode.HALF_UP);
		return bd.toString();
	}

	public static long getChecksumCRC32(String checksumData, int bufferSize) throws IOException {
		InputStream targetStream = new ByteArrayInputStream(checksumData.getBytes());
		CheckedInputStream checkedInputStream = new CheckedInputStream(targetStream, new CRC32());
		byte[] buffer = new byte[bufferSize];
		while (checkedInputStream.read(buffer, 0, buffer.length) >= 0) {
		}
		LOGGER.info("getChecksumCRC32() Generated Check sum  :" + checkedInputStream.getChecksum().getValue());
		return checkedInputStream.getChecksum().getValue();
	}

	public static Date parseStringToDate(String strDate) {
		Date date = new Date();
		LocalDate parsedDate = LocalDate.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy");
		try {
			parsedDate = LocalDate.parse(strDate, formatter);
		} catch (Exception e) {
			try {
				OffsetDateTime offsetDateTime = OffsetDateTime.parse(strDate);
				parsedDate = offsetDateTime.toLocalDate();
			} catch (Exception e2) {
				try {
					parsedDate = LocalDate.parse(strDate, formatter1);
				} catch (Exception ex) {
					System.out.println("Exception: Date not get parse : " + ex.getMessage());
				}
			}
		}
		try {
			date = Date.from(parsedDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		} catch (Exception e) {
			LOGGER.info("Exception: Date not get parse Outer:" + e.getMessage());
		}
		return date;
	}
	
	public static String getTableName(String reportType) {

		return switch (reportType.toLowerCase()) {

		case "payin" -> "payment_master_table";
		case "settlement" -> "settlement_repot";

		default -> throw new IllegalArgumentException("Invalid Report Type");
		};
	}

	public static String getColumnName(String reportType) {

		return switch (reportType.toLowerCase()) {

		case "payin" -> ApplicationConstant.PAYIN_ARCHIVE_COLUMNS;
		case "settlement" -> ApplicationConstant.SETTLEMENT_ARCHIVE_COLUMNS;

		default -> throw new IllegalArgumentException("Invalid Report");
		};
	}
	public static String buildMerchantConditionWithDate(MerchantReportArchive job) {

		String startDate = job.getStartDate();
		String endDate = job.getEndDate();
		String date = job.getDate();

		boolean isPayin = "payin".equalsIgnoreCase(job.getReportType());
		String column = isPayin ? "txn_date" : "create_date_time";

		
		if (date != null && !date.isBlank()) {
	        return String.format(
	            " AND %s >= '%s 00:00:00' AND %s < ('%s'::date + INTERVAL '1 day') ",
	            column, date, column, date
	        );
	    }

	    if (startDate != null && !startDate.isBlank()
	            && endDate != null && !endDate.isBlank()) {

	        return String.format(
	            " AND %s >= '%s 00:00:00' AND %s < ('%s'::date + INTERVAL '1 day') ",
	            column, startDate, column, endDate
	        );
	    }
		throw new IllegalArgumentException("Either date OR startDate+endDate required");
	}

}
