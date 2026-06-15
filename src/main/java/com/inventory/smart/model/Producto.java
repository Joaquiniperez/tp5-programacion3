package com.inventory.smart.model;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Producto del inventario compuesto por una {@link Categoria}.
 *
 * <p>El stock usa {@link AtomicInteger} para permitir actualizaciones atÃ³micas.</p>
 *
 * @author Docente de Programacion III
 * @author Valentina Perez
 * @since 1.0
 */
public class Producto {

    private final Long id;
    private final String nombre;
    private final String descripcion;
    private final double precio;
    private final AtomicInteger stock;
    private final Categoria categoria;

    /**
     * Construye un producto.
     *
     * @param id identificador, nulo para productos nuevos
     * @param nombre nombre del producto
     * @param descripcion descripciÃ³n del producto
     * @param precio precio unitario
     * @param stock stock inicial
     * @param categoria categorÃ­a asociada por composiciÃ³n
     * @throws NullPointerException si nombre, descripciÃ³n o categorÃ­a son nulos
     * @throws IllegalArgumentException si precio o stock son negativos
     */
    public Producto(Long id, String nombre, String descripcion, double precio,
                    int stock, Categoria categoria) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.id = id;
        this.nombre = Objects.requireNonNull(nombre, "El nombre no puede ser nulo");
        this.descripcion = Objects.requireNonNull(descripcion, "La descripciÃ³n no puede ser nula");
        this.precio = precio;
        this.stock = new AtomicInteger(stock);
        this.categoria = Objects.requireNonNull(categoria, "La categorÃ­a no puede ser nula");
    }

    /** @return identificador del producto */
    public Long getId() {
        return id;
    }

    /** @return nombre del producto */
    public String getNombre() {
        return nombre;
    }

    /** @return descripciÃ³n del producto */
    public String getDescripcion() {
        return descripcion;
    }

    /** @return precio unitario */
    public double getPrecio() {
        return precio;
    }

    /** @return stock actual */
    public int getStock() {
        return stock.get();
    }

    /** @return categorÃ­a asociada */
    public Categoria getCategoria() {
        return categoria;
    }

    /**
     * Incrementa el stock atÃ³micamente.
     *
     * @param cantidad unidades positivas a agregar
     * @return nuevo stock
     * @throws IllegalArgumentException si la cantidad no es positiva
     */
    public int incrementarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a incrementar debe ser positiva");
        }
        return stock.addAndGet(cantidad);
    }

    /**
     * Decrementa el stock mediante compare-and-set.
     *
     * @param cantidad unidades positivas a retirar
     * @return {@code true} si se descontÃ³; {@code false} si el stock era insuficiente
     * @throws IllegalArgumentException si la cantidad no es positiva
     */
    public boolean decrementarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a decrementar debe ser positiva");
        }
        int actual;
        int nuevo;
        do {
            actual = stock.get();
            if (actual < cantidad) {
                return false;
            }
            nuevo = actual - cantidad;
        } while (!stock.compareAndSet(actual, nuevo));
        return true;
    }

    /**
     * Compara productos por identificador.
     *
     * @param object objeto a comparar
     * @return {@code true} si ambos identificadores no nulos coinciden
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Producto producto)) {
            return false;
        }
        return id != null && Objects.equals(id, producto.id);
    }

    /** @return hash basado en el identificador */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /** @return representaciÃ³n legible del producto */
    @Override
    public String toString() {
        return "Producto{id=" + id + ", nombre='" + nombre + "', precio=" + precio
                + ", stock=" + stock.get() + ", categoria=" + categoria + "}";
    }
}
