package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Patrón State · <<State>> (clase abstracta).
 *
 * Declara todos los métodos de la máquina de estados de Documentación (una transición = un método).
 * Por defecto cada uno lanza una excepción: si el estado concreto no lo redefine, esa transición no
 * sale de él.
 */
public abstract class EstadoDocumentacion {

    private final String nombre;

    protected EstadoDocumentacion(String nombre) {
        this.nombre = nombre;
    }

    public void asignarARemito(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("asignarARemito");
    }

    public void cancelarRemito(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("cancelarRemito");
    }

    public void agregarABolsin(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("agregarABolsin");
    }

    public void quitarDeBolsin(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("quitarDeBolsin");
    }

    public void registrarRetiro(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("registrarRetiro");
    }

    public void aceptar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("aceptar");
    }

    public void noRecibir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("noRecibir");
    }

    public void rechazar(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("rechazar");
    }

    public void redirigir(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("redirigir");
    }

    public void retomarRegistro(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
        throw transicionInvalida("retomarRegistro");
    }

    public void darDeBaja(Documentacion documentacion, List<CambioEstadoDocumentacion> historialCambioEstado,
            LocalDateTime fechaActual, Empleado empleadoLogueado) {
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
