package com.inventory.smart.dto;

/**
 * Timing summary for one benchmarked endpoint operation.
 *
 * @param averageNanoseconds average measured duration
 * @param minimumNanoseconds fastest measured duration
 * @param maximumNanoseconds slowest measured duration
 * @param theoreticalComplexity expected Big O complexity
 * @author Valentina Perez
 * @since 1.0
 */
public record OperationMetricResponse(
        long averageNanoseconds,
        long minimumNanoseconds,
        long maximumNanoseconds,
        String theoreticalComplexity) {
}
