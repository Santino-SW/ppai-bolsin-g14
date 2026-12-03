package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. Estado de la documentación cuando el bolsín fue retirado (CU 27).
 * Redefine las cuatro transiciones del CU 28: aceptar (flujo principal), noRecibir (A3), rechazar (A4)
 * y redirigir (A5).
 */
public class EnBolsinEnviado extends EstadoDocumentacion {

    public EnBolsinEnviado() {
        super("En bolsín enviado");
    }

    @Override
    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstado();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(estado, fechaActual, empleadoLogueado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(estado);
    }

    @Override
    public void noRecibir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoNoRecibida();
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

    @Override
    public void redirigir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion estado = crearEstadoParaRedirigir();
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

    private EstadoDocumentacion crearEstado() {
        return new RecibidaYAceptada();
    }

    private EstadoDocumentacion crearEstadoNoRecibida() {
        return new NoRecibida();
    }

    private EstadoDocumentacion crearEstadoRecibidaYRechazada() {
        return new RecibidaYRechazada();
    }

    private EstadoDocumentacion crearEstadoParaRedirigir() {
        return new ParaRedirigir();
    }
}
