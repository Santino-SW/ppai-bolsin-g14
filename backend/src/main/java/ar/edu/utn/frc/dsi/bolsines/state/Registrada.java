package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. Estado inicial (CU 7). Salen de acá: asignarARemito (CU 15) y darDeBaja (CU 9).
 */
public class Registrada extends EstadoDocumentacion {

    public Registrada() {
        super("Registrada");
    }

    @Override
    public void asignarARemito(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoEnRemito();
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

    private EstadoDocumentacion crearEstadoEnRemito() {
        return new EnRemito();
    }

    private EstadoDocumentacion crearEstadoDeBaja() {
        return new DeBaja();
    }
}
