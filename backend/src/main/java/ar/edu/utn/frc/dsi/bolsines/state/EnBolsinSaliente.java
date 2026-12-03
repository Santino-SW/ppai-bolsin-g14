package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. Salen de acá: quitarDeBolsin (CU 20 y CU 21) y registrarRetiro (CU 27).
 */
public class EnBolsinSaliente extends EstadoDocumentacion {

    public EnBolsinSaliente() {
        super("En bolsín saliente");
    }

    @Override
    public void quitarDeBolsin(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoEnRemito();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(estado, fechaActual, empleadoLogueado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(estado);
    }

    @Override
    public void registrarRetiro(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoEnBolsinEnviado();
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

    private EstadoDocumentacion crearEstadoEnBolsinEnviado() {
        return new EnBolsinEnviado();
    }
}
