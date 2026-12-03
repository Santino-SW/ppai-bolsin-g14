package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. Documentación que la CMC debe redirigir a un área interna.
 * Salen de acá (CU 31): aceptar -> Recibida y aceptada, rechazar -> Recibida y rechazada.
 */
public class ParaRedirigir extends EstadoDocumentacion {

    public ParaRedirigir() {
        super("Para redirigir");
    }

    @Override
    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoRecibidaYAceptada();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(estado, fechaActual, empleadoLogueado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(estado);
    }

    @Override
    public void rechazar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoRecibidaYRechazada();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(estado, fechaActual, empleadoLogueado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(estado);
    }

    private CambioEstadoDocumentacion buscarCambioEstadoActualDocumentacion(
            List<CambioEstadoDocumentacion> historialCambioEstado) {
        for (CambioEstadoDocumentacion cambioEstado : historialCambioEstado) {
            if (cambioEstado.sosActual()) {
                return cambioEstado;
            }
        }
        throw new IllegalStateException("La documentación no tiene un cambio de estado actual.");
    }

    private CambioEstadoDocumentacion crearCambioEstadoDocumentacion(EstadoDocumentacion estado,
            LocalDateTime fechaHoraActual, Empleado empleadoLogueado) {
        return new CambioEstadoDocumentacion(estado, fechaHoraActual, empleadoLogueado);
    }

    private EstadoDocumentacion crearEstadoRecibidaYAceptada() {
        return new RecibidaYAceptada();
    }

    private EstadoDocumentacion crearEstadoRecibidaYRechazada() {
        return new RecibidaYRechazada();
    }
}
