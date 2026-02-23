package com.transaction.report.export.repository;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.transaction.report.export.dto.request.ReportJob;
import com.transaction.report.export.util.AppUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class CopyRepository {
	private final JdbcTemplate readJdbcTemplate;

	public CopyRepository(@Qualifier("readJdbcTemplate")JdbcTemplate readJdbcTemplate) {
	    this.readJdbcTemplate = readJdbcTemplate;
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

	        return readJdbcTemplate.queryForObject(
	                sql,
	                Long.class
	        );
	    }

}