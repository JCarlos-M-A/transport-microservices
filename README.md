# Transport Microservices

API REST de gestión de órdenes de transporte dividida en dos servicios Spring Boot.

## Servicios

- `auth-service` (`8090`): login y emisión de JWT.
- `transport-service` (`8091`): órdenes, conductores, asignaciones y adjuntos.
- MySQL (`3306`): persistencia compartida.

## Requisitos

- Docker con Docker Compose
- Java 17 y Maven para ejecución local

## Ejecutar con Docker

1. Copia `.env.example` a `.env` y cambia las credenciales asi como la generacion del JWT_SECRET.
2. Ejecuta:

```bash
docker compose up --build
```

3. Swagger:
   - Auth: `http://localhost:8090/swagger-ui.html`
   - Transport: `http://localhost:8091/swagger-ui.html`

## Flujo de prueba

```bash
# Obtener JWT
  POST http://localhost:8090/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Crear y listar (usar el token devuelto)
  POST http://localhost:8091/api/orders \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{"origin":"Mexico","destination":"Toluca"}'
```
## Pruebas

```bash
cd auth-service && mvn test
cd ../transport-service && mvn test
```
