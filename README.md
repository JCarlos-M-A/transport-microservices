# Transport Microservices

API REST de gestión de órdenes de transporte dividida en dos servicios Spring Boot.

## Servicios

- `auth-service` (`8081`): login y emisión de JWT.
- `transport-service` (`8082`): órdenes, conductores, asignaciones y adjuntos.
- MySQL (`3306`): persistencia compartida.

## Requisitos

- Docker con Docker Compose
- Java 17 y Maven para ejecución local

## Ejecutar con Docker

1. Copia `.env.example` a `.env` y cambia las credenciales.
2. Ejecuta:

```bash
docker compose up --build
```

3. Swagger:
   - Auth: `http://localhost:8081/swagger-ui.html`
   - Transport: `http://localhost:8082/swagger-ui.html`

## Flujo de prueba

```bash
# Obtener JWT
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Crear orden (usar el token devuelto)
curl -X POST http://localhost:8082/api/orders \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{"origin":"Bogota","destination":"Medellin"}'
```

## Endpoints principales

- `POST /api/auth/login` (usuario inicial: `admin`, contraseña: `admin123`)
- `POST /api/orders`, `GET /api/orders/{id}`, `GET /api/orders`
- `PATCH /api/orders/{id}/status`
- `POST /api/drivers`, `GET /api/drivers`
- `POST /api/assignments` con `{ "orderId": "...", "driverId": "..." }`
- `POST /api/assignments/{orderId}/attachments?type=PDF|IMAGE`

Las órdenes permiten `CREATED -> IN_TRANSIT -> DELIVERED` y cancelación desde
`CREATED` o `IN_TRANSIT`. Las asignaciones solo aceptan órdenes `CREATED`,
conductores activos y sin otra orden activa. Cada asignación admite un PDF y una
imagen PNG/JPG de hasta 10 MB.

## Pruebas

```bash
cd auth-service && mvn test
cd ../transport-service && mvn test
```

## Seguridad

El secreto JWT debe tener al menos 32 caracteres y ser idéntico en ambos
servicios. Usa variables de entorno en producción; no subas `.env`.
