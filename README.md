# PPAI 2026 · Bolsines · CU 28 Registrar recepción de bolsín

Entrega 2 (Diseño) · Grupo 14 · 3K2. Implementación del CU 28 con el patrón **State** (con historial) sobre la máquina de estados de **Documentación**, siguiendo el diagrama de secuencia y el diagrama de clases de diseño.

| | |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.3 (API REST) |
| Tecnología | Web: backend Spring Boot + frontend React 18 (Vite) |
| Base de datos | H2 en archivo (`backend/data/bolsines.mv.db`) |
| Persistencia | Spring Data JPA / Hibernate |

## Cómo ejecutar

Requisitos: JDK 21, Maven y Node.js 18 o superior.

```bash
# Terminal 1: backend (http://localhost:8080)
cd backend
mvn spring-boot:run
```

```bash
# Terminal 2: frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Abrir http://localhost:5173.

- La primera vez la base se crea sola con datos de prueba. Para dejarla como al principio: "Volver a cargar los datos de prueba" (abajo en el menú lateral) o borrar `backend/data/`.
- Si `mvn spring-boot:run` falla con "Process terminated with exit code 1", el puerto 8080 está ocupado: `lsof -ti tcp:8080 | xargs kill`.
- Tests (máquina de estados + CU completo contra la base): `cd backend && mvn test`.

## Guion para la defensa

En el menú lateral, "Usuario logueado" simula el Encargado de Bolsines que inició sesión (uno por comisión médica: Laura Gómez en Córdoba, Martín Pérez en la Central, etc.). Queda registrado como responsable de cada cambio de estado. Si tenías una base creada con la versión anterior (sin Empleado), al arrancar se vuelven a cargar los datos de prueba.

| CM | Bolsines enviados | Para mostrar |
|---|---|---|
| Comisión Médica Córdoba | 1, 2, 3, 7, 8 | Flujo principal, A1, A2, A3, A4, A6 |
| Comisión Médica Central | 4, 5, 9, 10 | A5 (redirigir a otra área, solo en la Central) |
| Comisión Médica Mendoza | 11 | Opción 4 deshabilitada |
| Comisión Médica Rosario | ninguno | Listado vacío |

1. **Flujo principal**: Córdoba → Registrar recepción → bolsín 1 → "El contenido del bolsín es igual al registrado" → Registrar recepción → Confirmar.
2. **A1 / A2**: filtrar por precinto `999999` o por CM de origen `Salta`.
3. **A3**: bolsín 2 → "No se recibe toda la documentación" → marcar una documentación → Confirmar. Esa queda *No recibida*, el resto *Recibida y aceptada* y el remito *Recibido y aceptado parcial*.
4. **A4**: bolsín 3 → "Existe documentación que no corresponde al destino" → queda *Recibida y rechazada*.
5. **A5**: Central → bolsín 4 → "La documentación se debe redirigir a otra área" → queda *Para redirigir*.
6. **A6**: en la confirmación elegir "No confirmar": no se modifica nada.
7. **Persistencia**: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/bolsines`, usuario `sa`, sin contraseña).

```sql
SELECT d.numero, d.estado_actual, c.estado, c.fecha_hora_inicio, c.fecha_hora_fin
FROM documentacion d JOIN cambio_estado_documentacion c ON c.documentacion_id = d.id
ORDER BY d.numero, c.id;
```

## Del diagrama al código

### Flujo principal (diagrama de secuencia)

```
PantallaRegistrarRecepcion.tomarConfirmacion()
 └─ GestorRecepcionBolsin.tomarConfirmacion()
     ├─ actualizarEstadoDocumentacion()
     │   ├─ getFechaHora()
     │   └─ Bolsin.actualizarEstadoDocumentacion(fechaActual, empleadoLogueado)
     │       └─ loop remitos: Remito.actualizarEstadoDoc(fechaActual, empleadoLogueado)
     │           └─ loop detalles: DetalleRemito.aceptarDocumentacion(fechaActual, empleadoLogueado)
     │               └─ Documentacion.aceptar(fechaActual, empleadoLogueado)
     │                   └─ estadoActual.aceptar(this, historialCambioEstado, fechaActual, empleadoLogueado)  ← EnBolsinEnviado
     │                       ├─ buscarCambioEstadoActualDocumentacion(historialCambioEstado)
     │                       │   └─ *sosActual()
     │                       ├─ actual.setFechaHoraFin(fechaActual)
     │                       ├─ crearEstado()                                  new RecibidaYAceptada()
     │                       ├─ crearCambioEstadoDocumentacion(estado, fechaHoraActual, empleadoLogueado)
     │                       │   └─ new CambioEstadoDocumentacion(estado, fechaHoraActual, empleadoLogueado)
     │                       ├─ documentacion.agregarCambioEstado(cambioEstado)
     │                       └─ documentacion.setEstado(estado)
     ├─ actualizarEstadoBolsin()     Bolsin.actualizarEstado(estado, fecha, empleadoLogueado)   (Estado del dominio, sin State)
     ├─ actualizarEstadoRemito()     Remito.setEstado(estado)                                   (Estado del dominio, sin State)
     ├─ enviarNotificacion()         CU 29 (include)
     └─ finCU()
```

Los flujos alternativos A3, A4 y A5 recorren la misma cadena (`Bolsin → Remito → DetalleRemito → Documentacion`) y a la documentación marcada le mandan `noRecibir`, `rechazar` o `redirigir`; `EnBolsinEnviado` los resuelve con el mismo patrón y crea `NoRecibida`, `RecibidaYRechazada` o `ParaRedirigir`.

### Dónde está cada clase

| Elemento del modelo | Código (`backend/src/main/java/ar/edu/utn/frc/dsi/bolsines/`) |
|---|---|
| `<<boundary>>` PantallaRegistrarRecepcion | `boundary/PantallaRegistrarRecepcion.java` (controller REST) + `frontend/src/App.jsx` |
| `<<control>>` GestorRecepcionBolsin | `control/GestorRecepcionBolsin.java` |
| `<<Context>>` Documentacion (los 11 eventos de la máquina de estados; `new()` la deja en Registrada) | `entity/Documentacion.java` (atributos `estadoActual` e `historialCambioEstado`) |
| `<<State>>` EstadoDocumentacion (abstracta, declara los 11 métodos de la máquina de estados; por defecto lanzan excepción) | `state/EstadoDocumentacion.java` |
| `<<ConcreteState>>` EnBolsinEnviado (aceptar, noRecibir, rechazar, redirigir) | `state/EnBolsinEnviado.java` |
| `<<ConcreteState>>` ParaRedirigir (aceptar, rechazar) | `state/ParaRedirigir.java` |
| `<<ConcreteState>>` NoRecibida, RecibidaYRechazada (retomarRegistro, darDeBaja) | `state/NoRecibida.java`, `state/RecibidaYRechazada.java` |
| `<<ConcreteState>>` RecibidaYAceptada (sin transiciones) | `state/RecibidaYAceptada.java` |
| `<<ConcreteState>>` Registrada (asignarARemito, darDeBaja), EnRemito (cancelarRemito, agregarABolsin), EnBolsinSaliente (quitarDeBolsin, registrarRetiro), DeBaja (sin transiciones); no participan del CU 28 | `state/` |
| Historial: CambioEstadoDocumentacion (con `responsableCE: Empleado`) | `entity/CambioEstadoDocumentacion.java` |
| Bolsin, CambioEstadoBolsin, Remito, DetalleRemito, Estado, ComisionMedica, TipoDocumento, Empleado | `entity/` |
| Persistencia del estado (nombre ↔ objeto) | `state/EstadoDocumentacionConverter.java` |
| Repositorios JPA | `repository/` |
| Datos de prueba y endpoints de demo (fuera del CU) | `soporte/` |
| Tests | `backend/src/test/` |

El envío de e-mails del CU 29 se simula: se muestran en la pantalla de resultado y se escriben en el log del backend.
