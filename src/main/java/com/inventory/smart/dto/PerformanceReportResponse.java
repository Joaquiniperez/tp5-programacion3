package com.inventory.smart.dto;

import java.util.List;
import java.util.Map;

/**
 * Reproducible performance report returned by the administrative endpoint.
 *
 * @param title report title
 * @param warmupIterations warmup executions per operation
 * @param measurementIterations measured executions per operation
 * @param datasets results for independent datasets
 * @param methodology benchmark methodology summary
 * @author Valentina Perez
 * @since 1.0
 */
public record PerformanceReportResponse(
        String title,
        int warmupIterations,
        int measurementIterations,
        List<DatasetPerformanceResponse> datasets,
        Map<String, String> methodology) {
}
