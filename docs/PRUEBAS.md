# Pruebas documentadas

Ejecutar: `mvn clean verify` (38 pruebas, cobertura mínima de líneas 80 %, PMD).

## PU-01 — El presupuesto suma precio por cantidad
| Campo | Detalle |
|---|---|
| Archivo | `src/test/java/pe/restaurante/servicio/PruebaDocumentadaTest.java` |
| Objetivo | Validar el presupuesto que el camarero informa al comensal |
| Precondición | Carta inicial en base H2 en memoria |
| Entrada | 2 × P001 (S/ 32.00) + 1 × B001 (S/ 15.00) |
| Procedimiento | Arrange-Act-Assert sobre `PedidoService.calcularPresupuesto` |
| Resultado esperado | S/ 79.00 |
| Resultado obtenido | Pasa |

## Casos CP01–CP16
| Casos | Alcance | Clase |
|---|---|---|
| CP01–CP05, CP07 | Registro de pedidos | `PedidoServiceTest` |
| CP05, CP06 | Cálculo de importes | `CalculadoraImportesTest` |
| CP08 | Persistencia y rollback | `PedidoDAOJdbcTest` |
| CP09, CP10 | Facturación | `FacturacionServiceTest` |
| CP11–CP13 | API web | `ApiWebTest` |
| CP14, CP15 | Valores límite de mesa y DNI | `ValoresLimiteTest` |
| CP16 | 50 emisiones simultáneas | `FacturacionConcurrenteTest` |
