package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<ConcreteState>>. Salen de acá (CU 31): retomarRegistro -> Registrada,
 * darDeBaja -> De baja.
 */
public class RecibidaYRechazada extends EstadoDocumentacion {

    public RecibidaYRechazada() {
        super("Recibida y rechazada");
    }

    @Override
    public void retomarRegistro(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoRegistrada();
        CambioEstadoDocumentacion nuevo = crearCambioEstado(fechaHora, proximoEstado);
        documentacion.agregarCambioEstado(nuevo);
        documentacion.setEstado(proximoEstado);
    }

    @Override
    public void darDeBaja(Documentacion documentacion, List<CambioEstadoDocumentacion> cambiosEstado,
            LocalDateTime fechaHora) {
        CambioEstadoDocumentacion actual = buscarCambioEstadoActual(cambiosEstado);
        actual.setFechaHoraFin(fechaHora);
        EstadoDocumentacion proximoEstado = crearEstadoDeBaja();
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

    private EstadoDocumentacion crearEstadoRegistrada() {
        return new Registrada();
    }

    private EstadoDocumentacion crearEstadoDeBaja() {
        return new DeBaja();
    }
}
