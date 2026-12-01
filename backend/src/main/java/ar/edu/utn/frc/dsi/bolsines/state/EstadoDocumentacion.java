package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · rol <<State>> (clase abstracta).
 *
 * Declara todos los métodos de la máquina de estados de Documentación. Por defecto cada uno lanza
 * una excepción: si el estado concreto no lo redefine, esa transición no sale de él.
 */
public abstract class EstadoDocumentacion {

    private final String nombre;

    protected EstadoDocumentacion(String nombre) {
        this.nombre = nombre;
    }

    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                        LocalDateTime fechaActual) {
        throw transicionInvalida("aceptar");
    }

    public void noRecibir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                          LocalDateTime fechaActual) {
        throw transicionInvalida("noRecibir");
    }

    public void rechazar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                         LocalDateTime fechaActual) {
        throw transicionInvalida("rechazar");
    }

    public void redirigir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                          LocalDateTime fechaActual) {
        throw transicionInvalida("redirigir");
    }

    public void retomarRegistro(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                                LocalDateTime fechaActual) {
        throw transicionInvalida("retomarRegistro");
    }

    public void darDeBaja(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
                          LocalDateTime fechaActual) {
        throw transicionInvalida("darDeBaja");
    }

    public String getNombre() {
        return nombre;
    }

    private IllegalStateException transicionInvalida(String evento) {
        return new IllegalStateException(
                "La documentación en estado \"" + nombre + "\" no admite la transición " + evento + "().");
    }
}
