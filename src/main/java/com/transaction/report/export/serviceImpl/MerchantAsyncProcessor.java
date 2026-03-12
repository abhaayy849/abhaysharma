package com.transaction.report.export.serviceImpl;
import java.nio.file.Files;
	import java.nio.file.Path;
	import java.nio.file.Paths;
import java.sql.Connection;
import java.time.LocalDateTime;
	import java.time.format.DateTimeFormatter;
	import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
	import org.springframework.scheduling.annotation.Async;
	import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.entity.MerchantReportTable;
import com.transaction.report.export.enumClasses.ReportStatus;
import com.transaction.report.export.repo.read.MerchantReportRepo;
import com.transaction.report.export.repository.CopyRepository2;
import com.transaction.report.export.util.AppUtility;

import lombok.extern.slf4j.Slf4j;


	@Slf4j
	@Service
	public class MerchantAsyncProcessor {
		
				private static final int BATCH_SIZE = 100000;

				private final MerchantReportRepo repository;
				private final CopyRepository2 copyRepository;
				private final DataSource readDataSource;
				@Value("${Merchant.report.export.path}")
				private String exportPath;

				public MerchantAsyncProcessor(MerchantReportRepo repository, CopyRepository2 copyRepository, DataSource readDataSource) {
					this.repository = repository;
					this.copyRepository = copyRepository;
					this.readDataSource = readDataSource;
				}
				@Async("reportExecutor")
				public void process(MerchantReportArchive job, String jobId,String loginMid) {
					 log.info("Export path = {}", exportPath);
					ObjectMapper objectMapper = new ObjectMapper();
					String json;
					try {
					    json = objectMapper.writeValueAsString(job);
					} catch (Exception e) {
					    log.error("Error converting job to JSON", e);
					    json = "{}";
					}

					log.info("Started report processing | jobId={} | reportType={}", jobId, job.getReportType());

					try {
						long totalRecords = copyRepository.countRecords(job,loginMid);
						log.info("Record count fetched | totalRecords={} | jobId={} | reportType={} ", totalRecords, jobId,
								job.getReportType());

						if (totalRecords == 0) {
							log.warn("No records found | jobId={} | reportType={}", jobId, job.getReportType());
							saveErrorReport(jobId, job.getReportType(), "No records found for this report.", json,loginMid);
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

							MerchantReportTable report = new MerchantReportTable();
							report.setRequestId(jobId);
							report.setMerchantId(loginMid);
							report.setRequestJson(json);
							report.setReportType(job.getReportType().toUpperCase());
							report.setStatus(ReportStatus.INITIATED);
							repository.save(report);

							try  (Connection conn = readDataSource.getConnection()) {
								String copySql = buildCopySql(job, fileName, csvPath, offset,loginMid);
								copyRepository.executeCopy(copySql);
								log.info("Batch completed | jobId={} | batch={} | file={}", jobId, batch + 1, csvPath);

								report.setStatus(ReportStatus.SUCCESS);
								report.setMerchantId(loginMid);
								report.setFilePath(csvPath.toString());
								report.setCompletedAt(LocalDateTime.now());
								repository.save(report);

							} catch (Exception ex) {

								report.setStatus(ReportStatus.FAILED);
								report.setMerchantId(loginMid);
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

						saveErrorReport(jobId, job.getReportType(), ex.getMessage(), json,loginMid);
					}
				}

				private void saveErrorReport(String jobId, String reportType, String errorMessage, String json,String loginMid) {
					MerchantReportTable report = new MerchantReportTable();
					report.setRequestId(jobId);
					report.setMerchantId(loginMid);
					report.setReportType(reportType.toUpperCase());
					report.setStatus(ReportStatus.FAILED);
					report.setErrorMessage(errorMessage);
					report.setCompletedAt(LocalDateTime.now());
					report.setRequestJson(json);
					repository.save(report);
				}
				
				public String buildCopySql(MerchantReportArchive job, String fileName, Path csvPath, int offset,String loginMid) {
					String tableName = AppUtility.getTableName(job.getReportType());
					String dateCondition = AppUtility.buildMerchantConditionWithDate(job);
					String merchantCondition = " AND mid = '" + loginMid + "'";

					String columns = AppUtility.getColumnName(job.getReportType());
					String column = "payin".equalsIgnoreCase(job.getReportType())
					        ? "txn_date"
					        : "create_date_time";
					/*
					 * String sidCondition = AppUtility.buildMerchantConditionWithSid(job); String
					 * virtualAccountCondition =
					 * AppUtility.buildMerchantConditionWithVirtualAccount(job);
					 */
					
					return """
							        COPY (
							         SELECT %s
							        FROM %s
							        where 1=1
							        %s
							        %s
							        ORDER BY %s
							        LIMIT %d OFFSET %d
							    )
							    TO '%s'
							    WITH CSV HEADER
							""".formatted(columns, tableName, dateCondition, merchantCondition,   // ✅ add merchant filter
		            column, BATCH_SIZE, offset, csvPath.toString());
				}

			}

