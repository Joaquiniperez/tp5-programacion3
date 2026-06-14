package com.inventory.smart.service;

import com.inventory.smart.dto.MovimientoRequest;
import com.inventory.smart.exception.InsufficientStockException;
import com.inventory.smart.model.Categoria;
import com.inventory.smart.model.Producto;
import com.inventory.smart.model.TipoMovimiento;
import com.inventory.smart.repository.InMemoryCategoriaRepository;
import com.inventory.smart.repository.InMemoryMovimientoRepository;
import com.inventory.smart.repository.InMemoryProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MovimientoServiceTest {

    private InMemoryProductoRepository productoRepository;
    private InMemoryMovimientoRepository movimientoRepository;
    private MovimientoService service;
    private Producto producto;

    @BeforeEach
    void setUp() {
        InMemoryCategoriaRepository categoriaRepository = new InMemoryCategoriaRepository();
        Categoria categoria = categoriaRepository.save(new Categoria(null, "Pruebas", "Categoria de pruebas"));
        productoRepository = new InMemoryProductoRepository();
        movimientoRepository = new InMemoryMovimientoRepository();
        producto = productoRepository.save(new Producto(
                null, "Producto", "Producto de pruebas", 10.0, 10, categoria.getId()));
        service = new MovimientoServiceImpl(movimientoRepository, productoRepository);
    }

    @Test
    void registraEntradaYSalidaActualizandoStock() {
        service.registrarMovimiento(new MovimientoRequest(
                producto.getId(), TipoMovimiento.ENTRADA, 5, "Ingreso"));
        service.registrarMovimiento(new MovimientoRequest(
                producto.getId(), TipoMovimiento.SALIDA, 3, "Egreso"));

        assertEquals(12, producto.getStock());
        assertEquals(2, service.historialPorProducto(producto.getId()).size());
    }

    @Test
    void rechazaSalidaSinStockSinRegistrarMovimiento() {
        assertThrows(InsufficientStockException.class, () -> service.registrarMovimiento(
                new MovimientoRequest(producto.getId(), TipoMovimiento.SALIDA, 11, "Egreso imposible")));

        assertEquals(10, producto.getStock());
        assertEquals(0, movimientoRepository.count());
    }
}
