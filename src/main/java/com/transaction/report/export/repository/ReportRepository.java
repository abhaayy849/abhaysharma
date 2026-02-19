package com.transaction.report.export.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.transaction.report.export.entity.Report;
import com.transaction.report.export.enumClasses.ReportStatus;

public interface ReportRepository extends JpaRepository<Report,Long> {

	List<Report> findByRequestId(String jobId);
    List<Report> findByRequestIdAndStatus(String requestId, ReportStatus status);

}
