package com.inventory.smart.controller;

import com.inventory.smart.model.Categoria;
import com.inventory.smart.model.Producto;
import com.inventory.smart.repository.CategoriaRepository;
import com.inventory.smart.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConflictResponseIntegrationTest {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @LocalServerPort
    private int port;

    @Autowired
    ConflictResponseIntegrationTest(CategoriaRepository categoriaRepository,
                                    ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Test
    void devuelve409ParaStockInsuficienteYCategoriaConProductos() throws Exception {
        Categoria categoria = categoriaRepository.save(
                new Categoria(null, "Conflictos", "Categoria para conflictos"));
        Producto producto = productoRepository.save(
                new Producto(null, "Limitado", "Producto con poco stock", 1.0, 1, categoria));
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest movimiento = HttpRequest.newBuilder(uri("/api/movimientos"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"productoId":%d,"tipo":"SALIDA","cantidad":2,"motivo":"Prueba"}
                        """.formatted(producto.getId())))
                .build();
        HttpRequest eliminarCategoria = HttpRequest.newBuilder(
                        uri("/api/categorias/" + categoria.getId()))
                .DELETE()
                .build();

        assertEquals(409, client.send(movimiento, HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(409, client.send(eliminarCategoria, HttpResponse.BodyHandlers.discarding()).statusCode());
    }

    @Test
    void devuelve400ParaBusquedaVacia() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri("/api/productos/buscar?q="))
                .GET()
                .build();

        assertEquals(400, HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.discarding())
                .statusCode());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
