package com.inventory.smart.strategy;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.model.NivelAlerta;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Fallback strategy for stock without an alert.
 *
 * @author Valentina Perez
 * @since 1.0
 */
@Component
@Order(3)
public class NormalStockAlertStrategy implements StockAlertStrategy {

    /** {@inheritDoc} */
    @Override
    public boolean matches(int stock, StockConfig config) {
        return stock >= config.getMinimo();
    }

    /** {@inheritDoc} */
    @Override
    public NivelAlerta level() {
        return NivelAlerta.NORMAL;
    }
}
