package com.transaction.report.export.entity;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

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

import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Table(name = "report")
@Data
@NoArgsConstructor  
@AllArgsConstructor 
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private String requestId; 

    @Column(name = "file_path")
    private String filePath; 
    
    @Column(nullable = false,name="report_type")
    private String reportType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status;

    @Column(length = 2000,name="error_message")
    private String errorMessage;
    
    @Column(name="requested_at")
    private LocalDateTime requestedAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(columnDefinition = "TEXT",name="request_filter_payload")
    private String requestJson;
   
    @PrePersist
    void onCreate() {
        this.requestedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ReportStatus.INITIATED; 
        }
    }
}
