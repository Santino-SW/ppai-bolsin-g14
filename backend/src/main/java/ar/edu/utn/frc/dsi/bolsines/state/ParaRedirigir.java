package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;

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
    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoRecibidaYAceptada();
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

    private EstadoDocumentacion crearEstadoRecibidaYAceptada() {
        return new RecibidaYAceptada();
    }

    private EstadoDocumentacion crearEstadoRecibidaYRechazada() {
        return new RecibidaYRechazada();
    }
}
