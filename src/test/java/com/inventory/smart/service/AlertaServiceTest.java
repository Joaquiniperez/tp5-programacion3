package com.inventory.smart.service;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.model.NivelAlerta;
import com.inventory.smart.repository.InMemoryProductoRepository;
import com.inventory.smart.strategy.CriticalStockAlertStrategy;
import com.inventory.smart.strategy.LowStockAlertStrategy;
import com.inventory.smart.strategy.NormalStockAlertStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlertaServiceTest {

    private AlertaService service;

    @BeforeEach
    void setUp() {
        StockConfig config = new StockConfig();
        config.setMinimo(10);
        config.setCritico(3);
        service = new AlertaServiceImpl(
                new InMemoryProductoRepository(),
                config,
                List.of(new CriticalStockAlertStrategy(),
                        new LowStockAlertStrategy(),
                        new NormalStockAlertStrategy()));
    }

    @Test
    void respetaLimitesCriticoBajoYNormal() {
        assertEquals(NivelAlerta.CRITICO, service.evaluarNivelStock(2, 10, 3));
        assertEquals(NivelAlerta.BAJO, service.evaluarNivelStock(3, 10, 3));
        assertEquals(NivelAlerta.BAJO, service.evaluarNivelStock(9, 10, 3));
        assertEquals(NivelAlerta.NORMAL, service.evaluarNivelStock(10, 10, 3));
    }
}
