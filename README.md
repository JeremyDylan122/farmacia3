# Microservicios de farmacia con Spring Boot

Base multi-módulo Maven para una farmacia con tres microservicios:

- `ms-medicamentos`: catálogo de medicamentos y reglas de recetas.
- `ms-clientes-beneficios`: clientes, cobertura de salud y descuentos.
- `ms-inventario`: stock, movimientos, alertas y solicitudes de compra.

## Arquitectura incluida

Cada microservicio viene con:

- Estructura `model`, `repository`, `service`, `controller`.
- DTOs de entrada y salida para todas las operaciones principales.
- Validaciones con Jakarta Validation.
- Manejo global de excepciones.
- Logging transversal con AOP y logging funcional por servicio.
- Flyway para versionado de base de datos.
- JPA/Hibernate sobre PostgreSQL.
- Configuración lista para Supabase.
- OpenFeign para integración entre microservicios.

## Requisitos

- Java 17 o superior.
- Maven 3.9+.

## Configuración de Supabase

1. Copia los valores de [.env.example](/C:/Users/Jeremy/Documents/Codex/2026-04-23/files-mentioned-by-the-user-idea/.env.example) en variables de entorno del sistema o en la configuración del IDE.
2. Cada microservicio usa el mismo PostgreSQL de Supabase, pero aislado por esquema:
   - `medicamentos`
   - `clientes_beneficios`
   - `inventario`
3. Flyway crea y mantiene las tablas por microservicio.

## Puertos

- `ms-medicamentos`: `8081`
- `ms-clientes-beneficios`: `8082`
- `ms-inventario`: `8083`

## Ejecución

Desde la raíz del proyecto:

```bash
mvn -pl ms-medicamentos spring-boot:run
mvn -pl ms-clientes-beneficios spring-boot:run
mvn -pl ms-inventario spring-boot:run
```

## Flujos principales

### MS1 Medicamentos y recetas

- Registrar medicamentos con código, nombre y cantidad de comprimidos.
- Asociar medicamentos a recetas opcionales.
- Buscar medicamentos por código o por nombre.
- Mantener tipos de receta `PRESENTACION`, `RETENIDA` y `CONTROLADO`.

### MS2 Clientes y beneficios

- Registrar clientes por `rut`, `dv`, `nombre`, `salud` y `edad`.
- Relacionar clientes con beneficios/descuentos.
- Buscar clientes por nombre, rut o tipo de salud.
- Exponer resumen de beneficio para futuras boletas o integraciones.

### MS3 Inventario

- Registrar inventario por código de medicamento.
- Gestionar entrada y salida de stock.
- Crear alertas por stock bajo.
- Generar solicitud de compra automática cuando el stock baja del mínimo.
- Validar existencia de medicamento usando Feign contra `ms-medicamentos`.

## Notas

- En este entorno no había Maven instalado, por lo que no pude ejecutar compilación local.
- La estructura quedó preparada para que puedas abrirla directamente en IntelliJ o VS Code y correrla donde tengas Maven disponible.
