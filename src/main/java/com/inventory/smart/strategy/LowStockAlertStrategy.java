package com.inventory.smart.strategy;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.model.NivelAlerta;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Classifies stock between the critical and minimum thresholds.
 *
 * @author Valentina Perez
 * @since 1.0
 */
@Component
@Order(2)
public class LowStockAlertStrategy implements StockAlertStrategy {

    /** {@inheritDoc} */
    @Override
    public boolean matches(int stock, StockConfig config) {
        return stock >= config.getCritico() && stock < config.getMinimo();
    }

    /** {@inheritDoc} */
    @Override
    public NivelAlerta level() {
        return NivelAlerta.BAJO;
    }
}
