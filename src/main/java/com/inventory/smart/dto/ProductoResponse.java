package com.inventory.smart.dto;

import com.inventory.smart.model.Producto;

/**
 * DTO de respuesta para un producto y su categorÃ­a compuesta.
 *
 * @param id identificador del producto
 * @param nombre nombre del producto
 * @param descripcion descripciÃ³n del producto
 * @param precio precio unitario
 * @param stock stock actual
 * @param categoriaId identificador de la categorÃ­a
 * @param categoriaNombre nombre de la categorÃ­a
 * @author Docente de Programacion III
 * @author Valentina Perez
 * @since 1.0
 */
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        double precio,
        int stock,
        Long categoriaId,
        String categoriaNombre) {

    /**
     * Convierte una entidad producto a DTO.
     *
     * @param producto producto con categorÃ­a asociada
     * @return DTO de respuesta
     */
    public static ProductoResponse fromProducto(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre());
    }
}
