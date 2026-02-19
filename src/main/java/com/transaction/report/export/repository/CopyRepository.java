package com.transaction.report.export.repository;


import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.util.AppUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Repository
@Slf4j
public class CopyRepository {
	private final JdbcTemplate jdbcTemplate;

    public void executeCopy(String copySql) {
        jdbcTemplate.execute(copySql);
    }
	 public long countRecords(ReportJob job) {

	        String tableName = AppUtil.getTableName(job.getReportType());
	        log.info("Table name is : {}",tableName);

	        String merchantCondition =
	        		AppUtil.buildMerchantConditionWithId(job.getMerchantIds());
	        String dateCondition = AppUtil.buildMerchantConditionWithDate(job);
	        String sidCondition = AppUtil.buildMerchantConditionWithSid(job);
	        String virtualAccountCondition = AppUtil.buildMerchantConditionWithVirtualAccount(job);

	        String sql = """
	            SELECT COUNT(*)
	            FROM %s
	            %s
	            %s
	            %s
	            %s
	        """.formatted(tableName,dateCondition, merchantCondition,sidCondition,virtualAccountCondition);

	        return jdbcTemplate.queryForObject(
	                sql,
	                Long.class
	        );
	    }

}