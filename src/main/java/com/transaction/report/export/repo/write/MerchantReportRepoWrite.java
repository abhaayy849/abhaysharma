package com.transaction.report.export.repo.write;

import org.springframework.data.jpa.repository.JpaRepository;

import com.transaction.report.export.entity.MerchantReportTable;

public interface MerchantReportRepoWrite extends JpaRepository<MerchantReportTable,Long> {

}

