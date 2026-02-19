package com.transaction.report.export.dto.response;

import java.util.List;

public record ReportJobResponseDTO(
        String startDate,
        String endDate,
        String date,
        String reportType,
        List<String> merchantIds,
        List<String> sids,               // Required only for payin
        String virtualAccountNumber      // Required only for payout
) { }
