package com.transaction.report.export.serviceImpl;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import javax.sql.DataSource;

import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.entity.Report;
import com.transaction.report.export.enumClasses.ReportStatus;
import com.transaction.report.export.repo.write.ReportRepositoryWrite;
import com.transaction.report.export.repository.CopyRepository;
import com.transaction.report.export.util.AppUtil;


import lombok.extern.slf4j.Slf4j;


@Service
@Slf4j
public class ReportAsyncProcessor {
	private static final int BATCH_SIZE = 500000;
	private final DataSource readDataSource;

	private final ReportRepositoryWrite repository;
	private final CopyRepository copyRepository;
	@Value("${report.export.path}")
	private String exportPath;

	public ReportAsyncProcessor(@Qualifier("readDataSource") DataSource readDataSource,
			ReportRepositoryWrite repository, CopyRepository copyRepository) {
		this.repository = repository;
		this.copyRepository = copyRepository;
		this.readDataSource = readDataSource;
	}
	
	@Async("reportExecutor")
	public void process(ReportJob job, String jobId) {
		String json;
		try {
		    ObjectMapper objectMapper = new ObjectMapper();
		    json = objectMapper.writeValueAsString(job);
		} catch (JsonProcessingException e) {
		    log.error("Failed to serialize job to JSON | jobId={}", jobId, e);
		    json = "{}"; // fallback
		}

		log.info("Started report processing | jobId={} | reportType={}", jobId, job.getReportType());

		try {
			long totalRecords = copyRepository.countRecords(job);
			log.info("Record count fetched | totalRecords={} | jobId={} | reportType={} ", totalRecords, jobId,
					job.getReportType());

			if (totalRecords == 0) {
				log.warn("No records found | jobId={} | reportType={}", jobId, job.getReportType());
				saveErrorReport(jobId, job.getReportType(), "No records found for this report.", json);
				return;
			}

			int totalBatches = (int) Math.ceil((double) totalRecords / BATCH_SIZE);
			log.info("Total batches calculated | jobId={} | reportType={} | totalBatches={}", jobId,
					job.getReportType(), totalBatches);

			Path reportCsvDir = Paths.get(exportPath);

			if (Files.notExists(reportCsvDir)) {
				Files.createDirectories(reportCsvDir);
				log.info("Created report directory | jobId={} | path={}", jobId, reportCsvDir);

			}

			for (int batch = 0; batch < totalBatches; batch++) {

				int offset = batch * BATCH_SIZE;

				String fileName = "%s_report_%s_part_%d_%s.csv".formatted(job.getReportType().toLowerCase(),
						LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")), batch + 1,
						UUID.randomUUID().toString().substring(0, 8));

				Path csvPath = reportCsvDir.resolve(fileName);
				log.info("Starting batch | jobId={} | batch={} | offset={} | file={}", jobId, batch + 1, offset,
						csvPath);

				Report report = new Report();
				report.setRequestId(jobId);
				report.setRequestJson(json);
				report.setReportType(job.getReportType().toUpperCase());
				report.setStatus(ReportStatus.INITIATED);
				repository.save(report);

				try (Connection conn = readDataSource.getConnection()) {
					String sql = buildCopySql(job, offset);
					exportCsvWithCopyManager(conn, sql, csvPath);
					log.info("Batch completed | jobId={} | batch={} | file={}", jobId, batch + 1, csvPath);

					report.setStatus(ReportStatus.SUCCESS);
					report.setFilePath(csvPath.toString());
					report.setCompletedAt(LocalDateTime.now());
					repository.save(report);

				} catch (Exception ex) {

					report.setStatus(ReportStatus.FAILED);
					report.setErrorMessage(ex.getMessage());
					report.setCompletedAt(LocalDateTime.now());
					repository.save(report);

					log.error("CSV generation failed | jobId={} | batch={} | file={} | error={}", jobId, batch + 1,
							csvPath, ex.getMessage(), ex);

					return;
				}
			}

			log.info("Report processing completed | jobId={} | reportType={}", jobId, job.getReportType());

		} catch (Exception ex) {

			log.error("Unexpected error during report processing | jobId={} | reportType={} | error={}", jobId,
					job.getReportType(), ex.getMessage(), ex);

			saveErrorReport(jobId, job.getReportType(), ex.getMessage(), json);
		}
	}

	private void saveErrorReport(String jobId, String reportType, String errorMessage, String json) {
		Report report = new Report();
		report.setRequestId(jobId);
		report.setReportType(reportType.toUpperCase());
		report.setStatus(ReportStatus.FAILED);
		report.setErrorMessage(errorMessage);
		report.setCompletedAt(LocalDateTime.now());
		report.setRequestJson(json);
		repository.save(report);
	}

	public String buildCopySql(ReportJob job, int offset) {
		String tableName = AppUtil.getTableName(job.getReportType());

		String merchantCondition = AppUtil.buildMerchantConditionWithId(job.getMerchantIds());
		String dateCondition = AppUtil.buildMerchantConditionWithDate(job);
		String columns = AppUtil.getColumnName(job.getReportType());

		String column = "payin".equalsIgnoreCase(job.getReportType()) ? "txn_date" : "create_date_time";

		String sidCondition = AppUtil.buildMerchantConditionWithSid(job);
		String virtualAccountCondition = AppUtil.buildMerchantConditionWithVirtualAccount(job);

		return """
				COPY (
				    SELECT %s
				    FROM %s
				    %s
				    %s
				    %s
				    %s
				    ORDER BY %s
				    LIMIT %d OFFSET %d
				)
				TO STDOUT WITH CSV HEADER
				""".formatted(columns, tableName, dateCondition, merchantCondition, sidCondition,
				virtualAccountCondition, column, BATCH_SIZE, offset);
	}

	public void exportCsvWithCopyManager(Connection connection, String sql, Path csvPath) throws Exception {

		PGConnection pgConnection = connection.unwrap(PGConnection.class);
		CopyManager copyManager = pgConnection.getCopyAPI();

		try (OutputStream out = Files.newOutputStream(csvPath)) {
			long rows = copyManager.copyOut(sql, out);
			log.info("Exported {} rows to {}", rows, csvPath);
		}
	}
}
