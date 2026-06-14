# Performance Report

## Complejidad teorica

Se usa `n` para productos, `c` para categorias, `m` para movimientos, `k` para los
movimientos de un producto y `q` para la longitud del texto buscado.

| Endpoint | Operacion dominante | Big O |
|---|---|---:|
| `GET /api/productos` | Copia, filtros y conversion a DTO | O(n), u O(c+n) con filtro de categoria |
| `GET /api/productos/{id}` | `ConcurrentHashMap.get` | O(1) amortizado |
| `POST /api/productos` | Busqueda de categoria e insercion | O(1) amortizado |
| `PUT /api/productos/{id}` | Busquedas y reemplazo por clave | O(1) amortizado |
| `DELETE /api/productos/{id}` | Busqueda y eliminacion por clave | O(1) amortizado |
| `GET /api/productos/buscar?q=` | Recorrido y `String.contains` | O(n*q) |
| `GET /api/productos/ordenados` | Copia y ordenamiento | O(n log n) |
| `GET /api/categorias` | Copia y conversion a DTO | O(c) |
| `GET /api/categorias/{id}` | `ConcurrentHashMap.get` | O(1) amortizado |
| `POST /api/categorias` | Insercion en mapa | O(1) amortizado |
| `PUT /api/categorias/{id}` | Busqueda y reemplazo por clave | O(1) amortizado |
| `DELETE /api/categorias/{id}` | Verificacion de productos asociados | O(n) |
| `POST /api/movimientos` | CAS sobre stock e inserciones en mapas | O(1) amortizado |
| `GET /api/movimientos/producto/{id}` | Filtro de `m` y ordenamiento de `k` | O(m + k log k) |
| `GET /api/alertas/stock-bajo` | Recorrido y evaluacion de estrategias | O(n) |
| `GET /api/admin/performance-report` | Generacion y medicion de tres datasets | O(N log N), dominado por ordenar el mayor dataset |

Las operaciones de `ConcurrentHashMap` se consideran O(1) amortizado. Colisiones,
redimensionamientos o alta contencion pueden modificar el costo puntual.

## Metodologia

El endpoint crea datasets nuevos de 1.000, 10.000 y 100.000 productos. No lee ni
modifica los repositorios de la aplicacion, de modo que cada tamaño es independiente.
Para cada operacion ejecuta tres iteraciones de calentamiento y cinco mediciones con
`System.nanoTime()`. Informa promedio, minimo y maximo en nanosegundos.

La medicion cubre la operacion dominante en memoria, no latencia HTTP, serializacion
JSON, red ni carga concurrente. Es un benchmark educativo; para decisiones de
produccion corresponderia usar JMH, forks separados y control estadistico del entorno.

## Muestra observada

Ejecucion local del 14 de junio de 2026 con Java 21.0.11 sobre Windows. Los valores
son promedios en nanosegundos y cambiaran entre equipos y ejecuciones.

| Operacion | 1k | 10k | 100k |
|---|---:|---:|---:|
| `GET /api/productos/{id}` | 1.000 | 3.240 | 1.100 |
| `GET /api/productos` | 19.320 | 1.261.760 | 7.409.400 |
| `POST /api/productos` | 1.820 | 8.120 | 1.820 |
| `GET /api/productos/buscar?q=Producto` | 170.740 | 1.185.060 | 13.673.260 |
| `GET /api/productos/ordenados?campo=precio&orden=asc` | 71.300 | 492.820 | 17.080.840 |
| `GET /api/alertas/stock-bajo` | 3.498.460 | 10.806.500 | 63.281.540 |

## Reproduccion

```bash
mvn clean package
java -jar target/tp5-inventario-1.0.0.jar
curl http://localhost:8081/api/admin/performance-report
```

El JSON contiene los tres datasets, las iteraciones, la complejidad teorica y las
estadisticas de cada operacion.

## Discrepancias entre teoria y medicion

- O(1) no significa tiempo identico. JIT, caches de CPU, asignaciones y
  redimensionamientos explican variaciones entre tamaños.
- Los datasets pequeños estan dominados por overhead fijo del reloj, lambdas y streams.
- La busqueda depende tambien de la longitud y distribucion del texto, no solo de `n`.
- El dataset de precios tiene patrones repetidos; TimSort puede aprovechar orden parcial.
- La clasificacion de alertas crea pipelines de stream y evalua estrategias, por lo que
  su constante es mayor que la de una copia lineal aunque ambas sean O(n).
- GC, planificacion del sistema operativo y calentamiento incompleto introducen ruido;
  por eso se publican minimo y maximo ademas del promedio en el endpoint.
