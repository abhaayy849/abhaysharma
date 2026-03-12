package com.transaction.report.export.entity;

import java.time.LocalDateTime;

import com.transaction.report.export.enumClasses.ReportStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Table(name = "report_table")
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class MerchantReportTable {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "merchant_id", nullable = false)
	private String merchantId;


	@Column(name = "job_id", nullable = false)
	private String requestId;

	@Column(name = "file_path")
	private String filePath;

	@Column(nullable = false)
	private String reportType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ReportStatus status;

	@Column(length = 2000)
	private String errorMessage;
	

	private LocalDateTime requestedAt;
	private LocalDateTime completedAt;

	@Column(columnDefinition = "TEXT",name = "request_filter_payload")
	private String requestJson;

	@PrePersist
	void onCreate() {
		this.requestedAt = LocalDateTime.now();
		if (this.status == null) {
			this.status = ReportStatus.INITIATED;
		}
	}

}
