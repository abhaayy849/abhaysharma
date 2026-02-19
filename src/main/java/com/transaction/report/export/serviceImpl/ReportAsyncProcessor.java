package com.transaction.report.export.serviceImpl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.entity.Report;
import com.transaction.report.export.enumClasses.ReportStatus;
import com.transaction.report.export.repository.CopyRepository;
import com.transaction.report.export.repository.ReportRepository;
import com.transaction.report.export.util.AppUtil;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class ReportAsyncProcessor {
	private static final int BATCH_SIZE = 500000;

	private final ReportRepository repository;
	private final CopyRepository copyRepository;
	@Value("${report.export.path}")
	private String exportPath;

	public ReportAsyncProcessor(ReportRepository repository, CopyRepository copyRepository) {
		this.repository = repository;
		this.copyRepository = copyRepository;
	}

//	@Async("reportExecutor")
//	public void process(ReportJob job, Report report) {
//		log.info("Started report processing | jobId={} | reportType={}", report.getRequestId(), job.getReportType());
//
//		try {
//			long totalRecords = copyRepository.countRecords(job);
//			if(totalRecords==0) {
//				log.warn(
//				        "Report processing stopped | jobId={} | reportType={} | reason=No records found for given filters",
//				        report.getRequestId(),
//				        job.getReportType()
//				    );
//				report.setStatus(ReportStatus.FAILED);
//				report.setErrorMessage("No records found for this filter"
//						);
//				report.setCompletedAt(LocalDateTime.now());
//				repository.save(report);
//				return;
//			}
//			int totalBatches = (int) Math.ceil((double) totalRecords / BATCH_SIZE);
//
//			log.info("Total records found= {} | jobId={}  | batches={}",  totalRecords,report.getRequestId(),
//					totalBatches);
//			String reportTypeFolder = job.getReportType().toLowerCase() + "-report";
//
//			for (int batch = 0; batch < totalBatches; batch++) {
//				int offset = batch * BATCH_SIZE;
//
//				String fileName = "%s_report_%s_part_%d_%s.csv".formatted(job.getReportType().toLowerCase(),
//						LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")), batch + 1,
//						UUID.randomUUID().toString().substring(0, 8));
//				
//				Path baseCsvDir = Paths.get(exportPath);
//				Path reportCsvDir = baseCsvDir.resolve(reportTypeFolder);
//
//				if (Files.notExists(reportCsvDir)) {
//					Files.createDirectories(reportCsvDir);
//					log.info("CSV directory created | jobId={} | path={}", report.getRequestId(), reportCsvDir);
//				}
//
//				Path csvPath = reportCsvDir.resolve(fileName);
//				log.info("Generating CSV | jobId={} | batch={} | offset={} | file={}", report.getRequestId(),
//						batch + 1, offset, csvPath);
//				Report csvReport = new Report();
//				try {
//					String copySql = buildCopySql(job, fileName, csvPath, offset);
//					copyRepository.executeCopy(copySql);
//					
//					csvReport.setRequestId(report.getRequestId());
//					csvReport.setReportType(report.getReportType());
//					csvReport.setStatus(ReportStatus.SUCCESS);
//					csvReport.setFilePath(csvPath.toString());
//					
//				} catch (Exception batchEx) {
//					csvReport.setRequestId(report.getRequestId());
//					csvReport.setReportType(report.getReportType());
//					csvReport.setStatus(ReportStatus.FAILED);
//					log.info("Failed to generate CSV for batch {} | jobId={}", batch + 1, report.getRequestId(),
//							batchEx);
//					throw batchEx;
//				}
//				finally {
//					csvReport.setCompletedAt(LocalDateTime.now());
//					repository.save(csvReport);
//				}
//			}
//			log.info("Report completed successfully | jobId={}", report.getRequestId());
//
//		} catch (Exception ex) {
//			log.error("Report generation failed | jobId={} | error={}", report.getRequestId(), ex.getMessage(), ex);
//			report.setStatus(ReportStatus.FAILED);
//			report.setErrorMessage(ex.getMessage() != null ? ex.getMessage() : "Report generation failed");
//		} finally {
//			report.setCompletedAt(LocalDateTime.now());
//			repository.save(report);
//		}
//	}
	@Async("reportExecutor")
	public void process(ReportJob job, String jobId) {
		ObjectMapper objectMapper = new ObjectMapper();
		String json = objectMapper.writeValueAsString(job);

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

				try {
					String copySql = buildCopySql(job, fileName, csvPath, offset);
					copyRepository.executeCopy(copySql);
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

	public String buildCopySql(ReportJob job, String fileName, Path csvPath, int offset) {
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
				    TO '%s'
				    WITH CSV HEADER
				""".formatted(columns, tableName, dateCondition, merchantCondition, sidCondition,
				virtualAccountCondition, column, BATCH_SIZE, offset, csvPath.toString());
	}

}
