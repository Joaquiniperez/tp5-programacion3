package com.inventory.smart.strategy;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.model.NivelAlerta;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Classifies stock strictly below the critical threshold.
 *
 * @author Valentina Perez
 * @since 1.0
 */
@Component
@Order(1)
public class CriticalStockAlertStrategy implements StockAlertStrategy {

    /** {@inheritDoc} */
    @Override
    public boolean matches(int stock, StockConfig config) {
        return stock < config.getCritico();
    }

    /** {@inheritDoc} */
    @Override
    public NivelAlerta level() {
        return NivelAlerta.CRITICO;
    }
}
