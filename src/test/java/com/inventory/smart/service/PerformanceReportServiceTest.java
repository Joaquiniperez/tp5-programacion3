package com.inventory.smart.service;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.dto.PerformanceReportResponse;
import com.inventory.smart.strategy.CriticalStockAlertStrategy;
import com.inventory.smart.strategy.LowStockAlertStrategy;
import com.inventory.smart.strategy.NormalStockAlertStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerformanceReportServiceTest {

    @Test
    void reportaDatasetsIndependientesDe1k10kY100k() {
        PerformanceReportService service = new PerformanceReportService(
                new StockConfig(),
                List.of(new CriticalStockAlertStrategy(),
                        new LowStockAlertStrategy(),
                        new NormalStockAlertStrategy()));

        PerformanceReportResponse report = service.generarReporte();

        assertEquals(List.of(1_000, 10_000, 100_000), report.datasets().stream()
                .map(dataset -> dataset.productCount())
                .toList());
        assertTrue(report.datasets().stream().allMatch(dataset -> dataset.operations().size() == 6));
        assertTrue(report.datasets().stream()
                .flatMap(dataset -> dataset.operations().values().stream())
                .allMatch(metric -> metric.averageNanoseconds() > 0));
    }
}
