package com.transaction.report.export.serviceImpl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.dto.response.JobInitiateResponse;
import com.transaction.report.export.dto.response.MerchantReportJobResponseDto;
import com.transaction.report.export.dto.response.MerchantReportResponse;
import com.transaction.report.export.dto.response.ReportJobResponseDTO;
import com.transaction.report.export.dto.response.ReportResponse;
import com.transaction.report.export.dto.response.ReportStatusResponse;
import com.transaction.report.export.dto.response.ResponseModel;
import com.transaction.report.export.entity.MerchantReportTable;
import com.transaction.report.export.enumClasses.ReportStatus;
import com.transaction.report.export.exception.BadRequestException;
import com.transaction.report.export.exception.ProcessingException;
import com.transaction.report.export.exception.ResourceNotFoundException;
import com.transaction.report.export.repo.read.MerchantReportRepo;
import com.transaction.report.export.service.MerchantCsvDownloadservice;
import com.transaction.report.export.util.TokenGetAndDecrept;
//import com.graphbuilder.math.Expression;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MerchantCsvDownloadserviceImpl implements MerchantCsvDownloadservice {

	@Autowired
	private TokenGetAndDecrept tokenGetAndDecrept;

	@Autowired
	private MerchantReportRepo reportRepo;

	@Autowired
	private MerchantAsyncProcessor asyncProcessor;

	@Value("${Merchant.jwt.secret}")
	private String secret;

	@Value("${report.export.path}")
	private String exportPath;

	// for archive reports
	public ResponseEntity<ResponseModel<?>> initiateDownload(@Valid MerchantReportArchive request,
			String jwtToken) {
		log.info("generate jobId");
		String jobId = UUID.randomUUID().toString();

		String loginMid = tokenGetAndDecrept.extractMidfromToken(jwtToken, secret);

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
		log.info("Async processor start here");
		asyncProcessor.process(request, jobId, loginMid);

		JobInitiateResponse responseDto = new JobInitiateResponse(jobId, request.getReportType().toUpperCase(),
				"PROCESSING");

		return ResponseEntity.status(HttpStatus.OK).body(new ResponseModel<>(responseDto,
				"Report generation started successfully", "SUCCESS", HttpStatus.OK.value()));
	}

	@Override
	public ResponseEntity<ResponseModel<ReportStatusResponse>> getReportStatus(String jobId,
	        String jwtToken) {

	    log.info("Fetching report status jobId is {}", jobId);

	    String loginMid = tokenGetAndDecrept.extractMidfromToken(jwtToken, secret);

	    MerchantReportTable report = reportRepo.findByRequestIdAndMerchantId(jobId, loginMid);

	    if (report == null) {
	        log.warn("Report not found | jobId={}", jobId);
	        throw new ResourceNotFoundException("Report not found for jobId: " + jobId);
	    }

	    log.info("Report record found | jobId={} | status={}", jobId, report.getStatus());

	    ReportStatus finalStatus = report.getStatus();

	    ReportStatusResponse statusResponse =
	            new ReportStatusResponse(jobId, report.getReportType(), finalStatus);

	    ResponseModel<ReportStatusResponse> response =
	            new ResponseModel<>(statusResponse,
	                    "Report status fetched successfully",
	                    "OK",
	                    HttpStatus.OK.value());

	    log.info("Report status response prepared | jobId={} | reportType={}", jobId, report.getReportType());

	    return ResponseEntity.ok(response);
	}
	public ResponseEntity<Resource> downloadReport(String jobId, String jwtToken) {

	    log.info("Download request received | jobId={}", jobId);

	    // Merchant validation from token
	    String loginMid = tokenGetAndDecrept.extractMidfromToken(jwtToken, secret);

	    // Only fetch merchant's SUCCESS report
	    MerchantReportTable report =
	            reportRepo.findByRequestIdAndMerchantIdAndStatus(jobId, loginMid, ReportStatus.SUCCESS);

	    if (report == null) {
	        log.warn("No successful reports found | jobId={} | merchantId={}", jobId, loginMid);
	        throw new ResourceNotFoundException("No successful report files found for jobId: " + jobId);
	    }

	    String reportType = report.getReportType().toLowerCase();

	    try {

	        // create list because createZip expects list
	        List<MerchantReportTable> reports = Collections.singletonList(report);

	        Path zipPath = createZip(jobId, reports, reportType);

	        File file = zipPath.toFile();

	        Resource resource = new FileSystemResource(file);

	        log.info("ZIP ready for download | jobId={} | merchantId={} | file={}", jobId, loginMid, zipPath);

	        return ResponseEntity.ok()
	                .contentType(MediaType.APPLICATION_OCTET_STREAM)
	                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
	                .contentLength(file.length())
	                .body(resource);

	    } catch (IOException ex) {

	        log.error("Error while creating ZIP | jobId={} | merchantId={}", jobId, loginMid, ex);
	        throw new ProcessingException("Error generating ZIP file");
	    }
	}
	@Override
	public ResponseEntity<ResponseModel<List<MerchantReportResponse>>> getAll(int page, int size, String jwtToken) {

	    log.info("Fetching all reports for merchant");

	    String loginMid = tokenGetAndDecrept.extractMidfromToken(jwtToken, secret);

	    Pageable pageable = PageRequest.of(page, size, Sort.by("requestedAt").descending());

	    Page<MerchantReportTable> reportPage = reportRepo.findByMerchantId(loginMid, pageable);

	    List<MerchantReportResponse> responseList = reportPage.stream().map(report -> {

	        MerchantReportJobResponseDto dto = convertJsonToDto(report.getRequestJson());

	        return new MerchantReportResponse(
	                report.getRequestId(),
	                report.getReportType(),
	                report.getStatus(),
	                dto
	        );
     
	    }).toList();

	    ResponseModel<List<MerchantReportResponse>> response = new ResponseModel<>();
	    response.setData(responseList);
	    response.setMessage(responseList.isEmpty() ? "No reports found" : "Reports fetched successfully");
	    response.setStatus("SUCCESS");
	    response.setSize(reportPage.getTotalElements());
	    response.setStatusCode(HttpStatus.OK.value());

	    log.info("Reports fetched successfully | merchantId={} | totalReports={}", loginMid, reportPage.getTotalElements());
	    return ResponseEntity.ok(response);

	}
	
	private MerchantReportJobResponseDto convertJsonToDto(String json) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			return mapper.readValue(json, MerchantReportJobResponseDto.class);
		} catch (Exception e) {
			throw new RuntimeException("JSON parse failed", e);
		}
	}
	
	@Override
	public ResponseEntity<ResponseModel<MerchantReportResponse>> getByJobId(String jobId, String jwtToken) {

	    String loginMid = tokenGetAndDecrept.extractMidfromToken(jwtToken, secret);

	    MerchantReportTable report =
	            reportRepo.findByRequestIdAndMerchantId(jobId, loginMid);

	    if (report == null) {
	        throw new RuntimeException("Report not found for jobId: " + jobId);
	    }

	    MerchantReportJobResponseDto dto = convertJsonToDto(report.getRequestJson());

	    MerchantReportResponse responseDto = new MerchantReportResponse(
	            report.getRequestId(),
	            report.getReportType(),
	            report.getStatus(),
	            dto
	    );

	    ResponseModel<MerchantReportResponse> response = new ResponseModel<>();
	    response.setData(responseDto);
	    response.setMessage("Report fetched successfully");
	    response.setStatus("SUCCESS");
	    response.setStatusCode(HttpStatus.OK.value());

	    return ResponseEntity.ok(response);
	}
	
	private Path createZip(String jobId, List<MerchantReportTable> reports, String reportType) throws IOException {

		log.info("Starting ZIP creation | jobId={}", jobId);

		Path baseDir = Paths.get(exportPath);

		if (Files.notExists(baseDir)) {
			Files.createDirectories(baseDir);
			log.info("Created directory | path={}", baseDir);
		}

		String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

		String zipName = String.format("%s_%s_%s.zip", reportType + "-report", jobId, dateTime);

		Path zipPath = baseDir.resolve(zipName);

		try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {

			byte[] buffer = new byte[8 * 1024];
			int fileCount = 0;

			for (MerchantReportTable report : reports) {

				Path filePath = Paths.get(report.getFilePath());

				if (!Files.exists(filePath)) {
					log.warn("Missing file | jobId={} | path={}", jobId, filePath);
					continue;
				}
				fileCount++;

				log.info("Adding file to ZIP | jobId={} | file={}", jobId, filePath.getFileName());

				try (InputStream is = Files.newInputStream(filePath)) {

					ZipEntry zipEntry = new ZipEntry(filePath.getFileName().toString());

					zos.putNextEntry(zipEntry);

					int len;
					while ((len = is.read(buffer)) > 0) {
						zos.write(buffer, 0, len);
					}
					zos.closeEntry();
				}
			}
			if (fileCount == 0) {
				Files.deleteIfExists(zipPath);
				throw new ResourceNotFoundException("No csv files found for jobId=" + jobId);
			}
		}
		log.info("ZIP creation completed | jobId={} | zipFile={}", jobId, zipPath);

		return zipPath;
	}

}
