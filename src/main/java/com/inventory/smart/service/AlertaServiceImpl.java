package com.inventory.smart.service;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.dto.AlertaStockResponse;
import com.inventory.smart.model.NivelAlerta;
import com.inventory.smart.repository.ProductoRepository;
import com.inventory.smart.strategy.StockAlertStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Detects stock alerts by delegating level classification to ordered strategies.
 *
 * @author Docente de Programacion III
 * @author Valentina Perez
 * @since 1.0
 */
@Service
public class AlertaServiceImpl implements AlertaService {

    private static final Logger log = LoggerFactory.getLogger(AlertaServiceImpl.class);

    private final ProductoRepository productoRepository;
    private final StockConfig stockConfig;
    private final List<StockAlertStrategy> strategies;

    /**
     * Creates the alert service.
     *
     * @param productoRepository product repository
     * @param stockConfig stock thresholds
     * @param strategies ordered classification strategies
     */
    public AlertaServiceImpl(ProductoRepository productoRepository,
                             StockConfig stockConfig,
                             List<StockAlertStrategy> strategies) {
        this.productoRepository = productoRepository;
        this.stockConfig = stockConfig;
        this.strategies = List.copyOf(strategies);
    }

    /** {@inheritDoc} */
    @Override
    public List<AlertaStockResponse> detectarStockBajo() {
        int minimo = stockConfig.getMinimo();
        int critico = stockConfig.getCritico();
        List<AlertaStockResponse> alerts = productoRepository.findAll().stream()
                .filter(producto -> producto.getStock() < minimo)
                .map(producto -> AlertaStockResponse.of(
                        producto.getId(),
                        producto.getNombre(),
                        producto.getStock(),
                        minimo,
                        evaluarNivelStock(producto.getStock(), minimo, critico)))
                .toList();
        log.info("Stock bajo detectado: {} producto(s)", alerts.size());
        return alerts;
    }

    /** {@inheritDoc} */
    @Override
    public NivelAlerta evaluarNivelStock(int stockActual, int stockMinimo, int stockCritico) {
        StockConfig thresholds = new StockConfig();
        thresholds.setMinimo(stockMinimo);
        thresholds.setCritico(stockCritico);
        return strategies.stream()
                .filter(strategy -> strategy.matches(stockActual, thresholds))
                .findFirst()
                .map(StockAlertStrategy::level)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe una estrategia para el stock " + stockActual));
    }
}
