package com.transaction.report.export.repo.write;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transaction.report.export.entity.Report;

public interface ReportRepositoryWrite extends JpaRepository<Report,Long> {

}
