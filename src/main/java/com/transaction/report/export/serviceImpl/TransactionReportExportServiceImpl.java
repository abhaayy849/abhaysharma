package com.transaction.report.export.serviceImpl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.dto.response.JobInitiateResponse;
import com.transaction.report.export.dto.response.ReportJobResponseDTO;
import com.transaction.report.export.dto.response.ReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;
import com.transaction.report.export.entity.Report;
import com.transaction.report.export.enumClasses.ReportStatus;
import com.transaction.report.export.exception.BadRequestException;
import com.transaction.report.export.exception.ProcessingException;
import com.transaction.report.export.exception.ResourceNotFoundException;
import com.transaction.report.export.repo.read.MerchantPayoutRegisterRepository;
import com.transaction.report.export.repo.read.ReportRepository;
import com.transaction.report.export.repo.write.ReportRepositoryWrite;
import com.transaction.report.export.service.AuthService;
import com.transaction.report.export.service.TransactionReportExportService;

import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength;
import net.lingala.zip4j.model.enums.EncryptionMethod;


@Service
@Slf4j
public class TransactionReportExportServiceImpl implements TransactionReportExportService {
	private final ReportRepository readReportRepository;
	private final MerchantPayoutRegisterRepository payoutRepository;
	private final ReportAsyncProcessor asyncProcessor;
	private final AuthService authService;

	public TransactionReportExportServiceImpl(ReportRepository readReportRepository,
			ReportAsyncProcessor asyncProcessor, MerchantPayoutRegisterRepository payoutRepository,
			AuthService authService) {
		this.readReportRepository = readReportRepository;
		this.asyncProcessor = asyncProcessor;
		this.payoutRepository = payoutRepository;
		this.authService = authService;
	}

	@Value("${report.export.path}")
	private String exportPath;
	@Value("${report.zip-password}")
	private String zipPassword;

	@Override
	public ResponseEntity<ResponseModel<?>> initiateDownload(ReportJob request, String jwtToken) {
		log.info("Processing report download | type={}", request.getReportType());

		authService.authorize(jwtToken);
		log.info("Authentication successful.... ");
		String jobId = UUID.randomUUID().toString();
		log.info("Generated Job ID: {}", jobId);
		boolean isDateProvided = request.getDate() != null && !request.getDate().isEmpty();
		boolean isStartEndProvided = request.getStartDate() != null && request.getEndDate() != null
				&& !request.getStartDate().isEmpty() && !request.getEndDate().isEmpty();

		if (isStartEndProvided && request.getStartDate().compareTo(request.getEndDate()) > 0) {
			throw new BadRequestException("Invalid request: startDate cannot be after endDate");
		}

		if (!isDateProvided && !isStartEndProvided) {
			throw new BadRequestException(
					"Invalid request: Either date or both startDate and endDate must be provided");
		}

		asyncProcessor.process(request, jobId);

		JobInitiateResponse responseDto = new JobInitiateResponse(jobId, request.getReportType().toUpperCase(),
				ReportStatus.INITIATED.toString());

		return ResponseEntity.status(HttpStatus.OK).body(new ResponseModel<>(responseDto,
				"Report generation started successfully", "SUCCESS", HttpStatus.OK.value()));
	}

	@Override
	public ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(String jobId, String jwtToken) {
		authService.authorize(jwtToken);
		log.info("Fetching report status | jobId={}", jobId);

		List<Report> reports = readReportRepository.findByRequestId(jobId);

		if (reports == null || reports.isEmpty()) {
			log.warn("Report not found | jobId={}", jobId);
			throw new ResourceNotFoundException("Report not found for jobId: " + jobId);
		}

		log.info("Report records found | jobId={} | totalParts={}", jobId, reports.size());

		ReportStatus finalStatus;

		if (reports.stream().anyMatch(r -> r.getStatus() == ReportStatus.FAILED)) {
			finalStatus = ReportStatus.FAILED;
		} else if (reports.stream().anyMatch(r -> r.getStatus() == ReportStatus.INITIATED)) {
			finalStatus = ReportStatus.INITIATED;
		} else {
			finalStatus = ReportStatus.SUCCESS;
		}

		log.info("Aggregated report status | jobId={} | status={}", jobId, finalStatus);

		ReportStatusResponse statusResponse = new ReportStatusResponse(jobId, reports.get(0).getReportType(),
				finalStatus);

		ResponseModel<ReportStatusResponse> response = new ResponseModel<>(statusResponse,
				"Report status fetched successfully", "SUCCESS", HttpStatus.OK.value());

		log.info("Report status response prepared | jobId={} | reportType={}", jobId, reports.get(0).getReportType());

		return ResponseEntity.ok(response);
	}

	public ResponseEntity<Resource> downloadReport(String jobId, String jwtToken) {
		authService.authorize(jwtToken);
		log.info("Download request received | jobId={}", jobId);

		List<Report> reports = readReportRepository.findByRequestIdAndStatus(jobId, ReportStatus.SUCCESS);

		if (reports.isEmpty()) {
			log.warn("No successful reports found | jobId={}", jobId);
			throw new ResourceNotFoundException("No successful report files found for jobId: " + jobId);
		}
		log.info("Total {} csv files fetched for zip creation.", reports.size());
		String reportType = reports.get(0).getReportType().toLowerCase();

		try {
			Path zipPath = createZipWithPassword(jobId, reports, reportType);

			File file = zipPath.toFile();

			Resource resource = new FileSystemResource(file);

			log.info("ZIP ready for download | jobId={} | file={}", jobId, zipPath);

			return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
					.contentLength(file.length()).body(resource);

		} catch (IOException ex) {
			log.error("Error while creating ZIP | jobId={}", jobId, ex);
			throw new ProcessingException("Error generating ZIP file");
		}
	}

	@Override
	public ResponseEntity<ResponseModel<List<ReportResponse>>> getAllReports(int page, int size, String jwtToken) {
		authService.authorize(jwtToken);
		Pageable pageable = PageRequest.of(page, size, Sort.by("requestedAt").descending());
		Page<Report> reportPage = readReportRepository.findAll(pageable);

		List<ReportResponse> responseList = reportPage.stream().map(report -> {
			ReportJobResponseDTO dto = convertJsonToDto(report.getRequestJson());
			return new ReportResponse(report.getRequestId(), report.getReportType(), report.getStatus(), dto);
		}).toList();

		ResponseModel<List<ReportResponse>> response = new ResponseModel<>();
		response.setData(responseList);
		response.setMessage(responseList.isEmpty() ? "No reports found" : "Reports fetched successfully");
		response.setStatus("SUCCESS");
		response.setSize(reportPage.getTotalElements());
		response.setStatusCode(HttpStatus.OK.value());

		return ResponseEntity.ok(response);
	}

	private ReportJobResponseDTO convertJsonToDto(String json) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(json, ReportJobResponseDTO.class);
		} catch (Exception e) {
			throw new RuntimeException("JSON parse failed", e);
		}
	}

	@Override
	public ResponseEntity<ResponseModel<List<String>>> getAllVirtualAccounts(String jwtToken) {
		authService.authorize(jwtToken);
		log.info("Fetching all distinct virtual account numbers");

		List<String> virtualAccounts = payoutRepository.findAllVirtualAccounts();
		log.info("Fetched {} virtual account numbers", virtualAccounts.size());
		ResponseModel<List<String>> response = new ResponseModel<>();

		response.setData(virtualAccounts);
		response.setMessage(
				virtualAccounts.isEmpty() ? "No virtual accounts found" : "Virtual accounts fetched successfully");
		response.setStatus("SUCCESS");
		response.setStatusCode(HttpStatus.OK.value());
		response.setSize(virtualAccounts.isEmpty() ? 0L : virtualAccounts.size());

		return ResponseEntity.ok(response);
	}

	private Path createZipWithPassword(String jobId, List<Report> reports, String reportType) throws IOException {

		log.info("Starting PASSWORD ZIP creation | jobId={}", jobId);

		Path baseDir = Paths.get(exportPath);
		Files.createDirectories(baseDir);

		String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		String zipName = reportType + "-report_" + jobId + "_" + dateTime + ".zip";
		Path zipPath = baseDir.resolve(zipName);

		ZipFile zipFile = new ZipFile(zipPath.toFile(), zipPassword.toCharArray());

		int fileCount = 0;

		for (Report report : reports) {
			Path filePath = Paths.get(report.getFilePath());

			if (!Files.exists(filePath)) {
				log.warn("Missing CSV file: {}", filePath);
				continue;
			}

			fileCount++;

			ZipParameters params = new ZipParameters();
			params.setEncryptFiles(true);
			params.setEncryptionMethod(EncryptionMethod.ZIP_STANDARD);
			params.setAesKeyStrength(AesKeyStrength.KEY_STRENGTH_256);

			zipFile.addFile(filePath.toFile(), params);
		}
		log.info("Is zip file password protected:{}", zipFile.isEncrypted());

		if (fileCount == 0) {
			Files.deleteIfExists(zipPath);
			throw new ResourceNotFoundException("No csv files found for jobId=" + jobId);
		}

		log.info("ZIP created successfully with {} files", fileCount);
		return zipPath;
	}
}
