package com.transaction.report.export;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TransactionReportExportServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransactionReportExportServiceApplication.class, args);
	}

}
