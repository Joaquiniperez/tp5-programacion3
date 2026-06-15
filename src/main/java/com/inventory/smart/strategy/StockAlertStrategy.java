package com.inventory.smart.strategy;

import com.inventory.smart.config.StockConfig;
import com.inventory.smart.model.NivelAlerta;

/**
 * Strategy used to classify a product stock level.
 *
 * @author Valentina Perez
 * @since 1.0
 */
public interface StockAlertStrategy {

    /**
     * Checks whether this strategy handles the current stock.
     *
     * @param stock current stock
     * @param config configured thresholds
     * @return {@code true} when this strategy applies
     */
    boolean matches(int stock, StockConfig config);

    /**
     * Returns the alert level represented by this strategy.
     *
     * @return alert level
     */
    NivelAlerta level();
}
