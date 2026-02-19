//package com.transaction.report.export.util;
//
//import java.io.BufferedInputStream;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipOutputStream;
//
//import org.springframework.beans.factory.annotation.Value;
//
//import com.transaction.report.export.repository.ReportRepository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@RequiredArgsConstructor
//public class ZipUtil {
//	@Value("${report.export.path}")
//	private String exportPath;
//	private final ReportRepository reportRepository;
//
//	public void createZip(List<Path> csvPaths, String reportType, String jobId) throws IOException {
//
//		String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
//
//		String zipName = String.format("%s_%s_%s.zip", reportType + "-report", jobId, dateTime);
//
//		Path baseDir = Paths.get(exportPath);
//
//		Path zipPath = baseDir.resolve(zipName);
//
//		log.info("Creating ZIP | jobId={} | zipFile={}", jobId, zipPath);
//
//		try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
//
//			for (Path file : csvPaths) {
//
//				if (!Files.exists(file)) {
//					log.warn("Missing file | jobId={} | path={}", jobId, file);
//					continue;
//				}
//
//				try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file.toFile()))) {
//
//					ZipEntry zipEntry = new ZipEntry(file.getFileName().toString());
//					zos.putNextEntry(zipEntry);
//
//					byte[] buffer = new byte[8 * 1024];
//					int length;
//					while ((length = bis.read(buffer)) > 0) {
//						zos.write(buffer, 0, length);
//					}
//
//					zos.closeEntry();
//				}
//			}
//		}      
//	}
//}
