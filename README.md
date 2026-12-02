# freska-api-java

API REST de **clientes y cobros** hecha con **Java 25 + Spring Boot 4**, con pruebas de comportamiento (BDD) en **Cucumber** escritas en español y pruebas unitarias con **JUnit 5**.

Las reglas salen de [FRESKA](https://sofia-garnier.vercel.app/), el sistema de gestión que hice y que usa un comercio real: clientes que compran al fiado y van pagando de a partes.

## Reglas cubiertas

- Un cobro descuenta del saldo del cliente.
- Varios cobros se acumulan.
- Se puede cancelar toda la deuda.
- No se puede cobrar más de lo que el cliente debe (respuesta 422 y el saldo no cambia).
- Montos en cero o negativos se rechazan (respuesta 400).

Los escenarios están en [`src/test/resources/features/cobros.feature`](src/test/resources/features/cobros.feature):

```gherkin
Escenario: No se puede cobrar más de lo que debe
  Dado un cliente "Almacén Don Pepe" con saldo de $10000
  Cuando registro un cobro de $12000
  Entonces la respuesta es 422
  Y el mensaje de error dice "El cobro supera el saldo del cliente"
  Y el saldo del cliente queda en $10000
```

## Cómo está armado

| Capa | Qué hace |
|---|---|
| `clientes/Cliente.java` | La regla de negocio vive en el modelo (`registrarCobro`). |
| `clientes/ClienteService.java` | Transacciones y acceso a la base (Spring Data JPA + H2). |
| `clientes/ClienteController.java` | Endpoints REST con validación (`jakarta.validation`). |
| `errores/ManejoDeErrores.java` | Errores en JSON con mensaje en español. |
| `test/.../ClienteTest.java` | Pruebas unitarias de la regla, sin Spring. |
| `test/.../bdd/` | Cucumber: levanta la API real en un puerto libre y le pega por HTTP. |

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/clientes` | Crea un cliente `{ "nombre", "saldoInicial" }` |
| GET | `/clientes/{id}` | Devuelve el cliente con su saldo |
| POST | `/clientes/{id}/cobros` | Registra un cobro `{ "monto" }` |
| GET | `/clientes/{id}/cobros` | Lista los cobros del cliente |

## Cómo correrlo

Necesitás Java 25. Maven no hace falta: viene el lanzador `mvnw`.

```bash
./mvnw test             # corre JUnit + Cucumber
./mvnw spring-boot:run  # levanta la API en http://localhost:8080
```

Después de `./mvnw test`, el informe de Cucumber queda en `target/cucumber-report.html`. En GitHub, las pruebas corren solas en cada push (GitHub Actions) y el informe se guarda como artefacto.
