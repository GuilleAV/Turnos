# BackendTurnos - API quick guide

Endpoints (base path depende de tu configuración JAX-RS, por ejemplo `/api`):

1) Turnos
- POST /turnos
  - Crear turno con JSON (ejemplo):
    {
      "nombreCliente": "María Gómez",
      "telefono": "341-1234567",
      "direccion": "Av. Siempreviva 123",
      "localidad": "Rosario",
      "servicioIds": [1,2],
      "fecha": "2026-01-15",
      "hora": "10:30",
      "estado": "CONFIRMADO"
    }
  - Respuestas: 201 Created (dto con id), 400 Bad Request, 409 Conflict

- GET /turnos
- GET /turnos/{id}
- GET /turnos/fecha/{yyyy-MM-dd}

2) Usuarios
- POST /usuarios
- GET /usuarios
- GET /usuarios/{id}
- PUT /usuarios/{id}
- DELETE /usuarios/{id}
- POST /usuarios/{id}/initDisponibilidades?abierto=false  -> crea 7 disponibilidades por defecto

3) Servicios
- POST /servicios (consumir ServicioDTO — nombre, precio, minutos, usuarioId)
- GET /servicios
- GET /servicios/{id}
- PUT /servicios/{id}
- DELETE /servicios/{id}

4) Disponibilidades
- POST /disponibilidades (usuarioId, dia (LUNES..DOMINGO), abierto)
- GET /disponibilidades
- GET /disponibilidades/{id}
- PUT /disponibilidades/{id}
- DELETE /disponibilidades/{id}

5) Horarios de Disponibilidad
- POST /horarios (disponibilidadId, horaInicio: "HH:mm", horaFin: "HH:mm")
  - Valida que la disponibilidad esté abierta y que no existan solapamientos.
- GET /horarios/disponibilidad/{id}
- DELETE /horarios/{id}

Ejemplo curl para crear horario (suponiendo app en http://localhost:8080/api):

curl -X POST http://localhost:8080/api/horarios \
  -H "Content-Type: application/json" \
  -d '{"disponibilidadId": 1, "horaInicio": "08:00", "horaFin": "13:00"}'

Notas y recomendaciones:
- Asegúrate de registrar la aplicación JAX-RS con el path base deseado en `web.xml` o mediante una clase `Application`.
- Los DTOs son simples y no validan tipos; la API hace comprobaciones básicas.
- Recomendado: agregar autenticación, manejo de errores estandarizado y pruebas.


