package com.inventory.smart.service;

import com.inventory.smart.exception.BusinessRuleException;
import com.inventory.smart.model.Categoria;
import com.inventory.smart.model.Producto;
import com.inventory.smart.repository.InMemoryCategoriaRepository;
import com.inventory.smart.repository.InMemoryProductoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoriaServiceTest {

    @Test
    void noEliminaCategoriaConProductosAsociados() {
        InMemoryCategoriaRepository categorias = new InMemoryCategoriaRepository();
        InMemoryProductoRepository productos = new InMemoryProductoRepository();
        Categoria categoria = categorias.save(new Categoria(null, "Activa", "Categoria con productos"));
        productos.save(new Producto(null, "Producto", "Producto asociado", 5.0, 1, categoria.getId()));
        CategoriaService service = new CategoriaServiceImpl(categorias, productos);

        assertThrows(BusinessRuleException.class, () -> service.delete(categoria.getId()));
        assertTrue(categorias.existsById(categoria.getId()));
    }
}
