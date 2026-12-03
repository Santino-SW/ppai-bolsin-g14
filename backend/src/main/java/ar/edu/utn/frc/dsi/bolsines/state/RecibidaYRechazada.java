package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. La documentación vuelve al origen. Salen de acá (CU 31): retomarRegistro -> Registrada,
 * darDeBaja -> De baja.
 */
public class RecibidaYRechazada extends EstadoDocumentacion {

    public RecibidaYRechazada() {
        super("Recibida y rechazada");
    }

    @Override
    public void retomarRegistro(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoRegistrada();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(estado, fechaActual, empleadoLogueado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(estado);
    }

    @Override
    public void darDeBaja(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoDeBaja();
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

    private EstadoDocumentacion crearEstadoRegistrada() {
        return new Registrada();
    }

    private EstadoDocumentacion crearEstadoDeBaja() {
        return new DeBaja();
    }
}
