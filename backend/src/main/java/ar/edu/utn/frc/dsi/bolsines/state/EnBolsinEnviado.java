package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;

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
            LocalDateTime fechaActual) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado, fechaActual);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion proximoEstado = crearEstado();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(proximoEstado, fechaActual);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void noRecibir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado, fechaActual);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion proximoEstado = crearEstadoNoRecibida();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(proximoEstado, fechaActual);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void rechazar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado, fechaActual);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion proximoEstado = crearEstadoRecibidaYRechazada();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(proximoEstado, fechaActual);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void redirigir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActualDocumentacion(historialCambioEstado, fechaActual);
        actual.setFechaHoraFin(fechaActual);
        EstadoDocumentacion proximoEstado = crearEstadoParaRedirigir();
        CambioEstadoDocumentacion nuevo = crearCambioEstadoDocumentacion(proximoEstado, fechaActual);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    private CambioEstadoDocumentacion buscarCambioEstadoActualDocumentacion(
            List<CambioEstadoDocumentacion> historialCambioEstado, LocalDateTime fechaActual) {
        for (CambioEstadoDocumentacion cambioEstado : historialCambioEstado) {
            if (cambioEstado.sosActual()) {
                return cambioEstado;
            }
        }
        throw new IllegalStateException("La documentación no tiene un cambio de estado actual.");
    }

    private CambioEstadoDocumentacion crearCambioEstadoDocumentacion(EstadoDocumentacion estado,
            LocalDateTime fechaHoraActual) {
        return new CambioEstadoDocumentacion(estado, fechaHoraActual);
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
