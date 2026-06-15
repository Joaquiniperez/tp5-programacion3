package com.inventory.smart.dto;

import java.util.Map;

/**
 * Benchmark results for an independent product dataset.
 *
 * @param productCount number of products in the dataset
 * @param operations metrics keyed by endpoint
 * @author Valentina Perez
 * @since 1.0
 */
public record DatasetPerformanceResponse(
        int productCount,
        Map<String, OperationMetricResponse> operations) {
}
