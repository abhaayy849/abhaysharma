package com.transaction.report.export.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.transaction.report.export.dto.request.MerchantReportArchive;
import com.transaction.report.export.util.AppUtility;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class CopyRepository2 {

    private final JdbcTemplate readJdbcTemplate;

    public CopyRepository2(@Qualifier("readJdbcTemplate") JdbcTemplate readJdbcTemplate) {
        this.readJdbcTemplate = readJdbcTemplate;
    }

    public long countRecords(MerchantReportArchive job, String loginMid) {

        String tableName = AppUtility.getTableName(job.getReportType());
        log.info("Table name is : {}", tableName);

        String dateCondition = AppUtility.buildMerchantConditionWithDate(job);
        String merchantCondition = " AND mid = '" + loginMid + "'";

        String sql = """
                SELECT COUNT(*)
                FROM %s
                WHERE 1=1
                %s
                %s
                """.formatted(tableName, dateCondition, merchantCondition);

        return readJdbcTemplate.queryForObject(sql, Long.class);
    }
    public void executeCopy(String sql) {

        log.info("Executing COPY query");

        readJdbcTemplate.execute(sql);

        log.info("COPY query executed successfully");
    }
}

