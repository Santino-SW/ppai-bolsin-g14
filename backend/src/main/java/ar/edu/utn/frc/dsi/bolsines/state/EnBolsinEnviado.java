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
    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearProximoEstado();
        CambioEstadoDocumentacion nuevo = crearCambioEstado(fechaHora, proximoEstado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void noRecibir(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoNoRecibida();
        CambioEstadoDocumentacion nuevo = crearCambioEstado(fechaHora, proximoEstado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void rechazar(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoRecibidaYRechazada();
        CambioEstadoDocumentacion nuevo = crearCambioEstado(fechaHora, proximoEstado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void redirigir(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoParaRedirigir();
        CambioEstadoDocumentacion nuevo = crearCambioEstado(fechaHora, proximoEstado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    private CambioEstadoDocumentacion buscarCambioEstadoActual(List<CambioEstadoDocumentacion> cambiosEstado) {
        for (CambioEstadoDocumentacion cambioEstado : cambiosEstado) {
            if (cambioEstado.sosActual()) {
                return cambioEstado;
            }
        }
        throw new IllegalStateException("La documentación no tiene un cambio de estado actual.");
    }

    private CambioEstadoDocumentacion crearCambioEstado(LocalDateTime fechaHora, EstadoDocumentacion estado) {
        return new CambioEstadoDocumentacion(fechaHora, estado);
    }

    private EstadoDocumentacion crearProximoEstado() {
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
