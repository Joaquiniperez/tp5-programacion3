package com.inventory.smart.service;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.dto.DatasetPerformanceResponse;
import com.inventory.smart.dto.OperationMetricResponse;
import com.inventory.smart.dto.PerformanceReportResponse;
import com.inventory.smart.model.Categoria;
import com.inventory.smart.model.NivelAlerta;
import com.inventory.smart.model.Producto;
import com.inventory.smart.strategy.StockAlertStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Builds a performance report using isolated in-memory datasets and nanoTime measurements.
 *
 * @author Docente de Programacion III
 * @author Valentina Perez
 * @since 1.0
 */
@Service
public class PerformanceReportService {

    private static final int[] DATASET_SIZES = {1_000, 10_000, 100_000};
    private static final int WARMUP_ITERATIONS = 3;
    private static final int MEASUREMENT_ITERATIONS = 5;

    private final StockConfig stockConfig;
    private final List<StockAlertStrategy> strategies;

    /**
     * Creates the benchmark service.
     *
     * @param stockConfig configured alert thresholds
     * @param strategies stock classification strategies
     */
    public PerformanceReportService(StockConfig stockConfig, List<StockAlertStrategy> strategies) {
        this.stockConfig = stockConfig;
        this.strategies = List.copyOf(strategies);
    }

    /**
     * Measures the required operations on independent datasets of 1k, 10k and 100k products.
     *
     * @return structured performance report DTO
     */
    public PerformanceReportResponse generarReporte() {
        List<DatasetPerformanceResponse> results = new ArrayList<>();
        for (int size : DATASET_SIZES) {
            results.add(benchmark(createDataset(size)));
        }

        Map<String, String> methodology = new LinkedHashMap<>();
        methodology.put("clock", "System.nanoTime()");
        methodology.put("isolation", "Each size uses a newly generated dataset; application repositories are not modified");
        methodology.put("statistics", "Average, minimum and maximum elapsed nanoseconds after warmup");
        return new PerformanceReportResponse(
                "Smart Inventory Performance Report",
                WARMUP_ITERATIONS,
                MEASUREMENT_ITERATIONS,
                List.copyOf(results),
                Collections.unmodifiableMap(new LinkedHashMap<>(methodology)));
    }

    private DatasetPerformanceResponse benchmark(BenchmarkDataset dataset) {
        Map<String, OperationMetricResponse> metrics = new LinkedHashMap<>();
        long sampleId = Math.max(1, dataset.products().size() / 2L);

        metrics.put("GET /api/productos/{id}", measure(
                () -> dataset.byId().get(sampleId), "O(1) amortized"));
        metrics.put("GET /api/productos", measure(
                () -> new ArrayList<>(dataset.byId().values()), "O(n)"));
        metrics.put("POST /api/productos", measure(() -> {
            long id = dataset.products().size() + 1L;
            Categoria category = dataset.products().get(0).getCategoria();
            Producto created = new Producto(id, "Benchmark new", "Benchmark", 1.0, 20, category);
            dataset.byId().put(id, created);
            return dataset.byId().remove(id);
        }, "O(1) amortized"));
        metrics.put("GET /api/productos/buscar?q=Producto", measure(
                () -> dataset.products().stream()
                        .filter(product -> product.getNombre().contains("Producto"))
                        .toList(), "O(n*m)"));
        metrics.put("GET /api/productos/ordenados?campo=precio&orden=asc", measure(() -> {
            List<Producto> copy = new ArrayList<>(dataset.products());
            copy.sort(Comparator.comparingDouble(Producto::getPrecio));
            return copy;
        }, "O(n log n)"));
        metrics.put("GET /api/alertas/stock-bajo", measure(
                () -> dataset.products().stream()
                        .filter(product -> classify(product.getStock()) != NivelAlerta.NORMAL)
                        .toList(), "O(n)"));

        return new DatasetPerformanceResponse(
                dataset.products().size(),
                Collections.unmodifiableMap(new LinkedHashMap<>(metrics)));
    }

    private NivelAlerta classify(int stock) {
        return strategies.stream()
                .filter(strategy -> strategy.matches(stock, stockConfig))
                .findFirst()
                .map(StockAlertStrategy::level)
                .orElseThrow();
    }

    private OperationMetricResponse measure(Supplier<?> operation, String complexity) {
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            operation.get();
        }

        long total = 0;
        long minimum = Long.MAX_VALUE;
        long maximum = Long.MIN_VALUE;
        for (int i = 0; i < MEASUREMENT_ITERATIONS; i++) {
            long start = System.nanoTime();
            operation.get();
            long elapsed = System.nanoTime() - start;
            total += elapsed;
            minimum = Math.min(minimum, elapsed);
            maximum = Math.max(maximum, elapsed);
        }
        return new OperationMetricResponse(total / MEASUREMENT_ITERATIONS, minimum, maximum, complexity);
    }

    private BenchmarkDataset createDataset(int size) {
        Map<Long, Producto> byId = new ConcurrentHashMap<>(size);
        List<Producto> products = new ArrayList<>(size);
        Categoria category = new Categoria(1L, "Benchmark", "Categoria de benchmark");
        for (long id = 1; id <= size; id++) {
            Producto product = new Producto(
                    id,
                    "Producto " + id,
                    "Dataset de benchmark",
                    (id % 10_000) / 10.0,
                    (int) (id % 20),
                    category);
            byId.put(id, product);
            products.add(product);
        }
        return new BenchmarkDataset(byId, List.copyOf(products));
    }

    private record BenchmarkDataset(Map<Long, Producto> byId, List<Producto> products) {
    }
}
