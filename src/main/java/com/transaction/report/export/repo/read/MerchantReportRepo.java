package com.transaction.report.export.repo.read;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.transaction.report.export.entity.MerchantReportTable;
import com.transaction.report.export.enumClasses.ReportStatus;

public interface MerchantReportRepo extends JpaRepository<MerchantReportTable,Long> {
	
		List<MerchantReportTable> findByRequestId(String jobId);

		List<MerchantReportTable> findByRequestIdAndStatus(String requestId, ReportStatus status);

		MerchantReportTable findByRequestIdAndMerchantId(String requestId, String merchantId);
		
		MerchantReportTable findByRequestIdAndMerchantIdAndStatus(String requestId, String merchantId, ReportStatus status);
		
		Page<MerchantReportTable> findByMerchantId(String merchantId,Pageable pageable);
		
		
		
	}
