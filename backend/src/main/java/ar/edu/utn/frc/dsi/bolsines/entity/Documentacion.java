package ar.edu.utn.frc.dsi.bolsines.entity;

import ar.edu.utn.frc.dsi.bolsines.state.EstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.state.EstadoDocumentacionConverter;
import ar.edu.utn.frc.dsi.bolsines.state.Registrada;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón State · rol <<Context>>. Conserva todos sus atributos y métodos del dominio y agrega
 * estadoActual. Los eventos de la máquina de estados se delegan en el estado actual.
 */
@Entity
public class Documentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String asunto;
    private LocalDateTime fechaPase;
    private Integer numero;

    @ManyToOne
    private TipoDocumento tipoDocumento;

    @ManyToOne
    private ComisionMedica cmOrigen;

    @Convert(converter = EstadoDocumentacionConverter.class)
    private EstadoDocumentacion estadoActual;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "documentacion_id")
    @OrderBy("fechaHoraInicio ASC, id ASC")
    private List<CambioEstadoDocumentacion> historialCambioEstado = new ArrayList<>();

    protected Documentacion() {
    }

    /**
     * CU 7 Registrar documentación / new(): la documentación nace en estado Registrada, con su primer
     * cambio de estado y el empleado responsable.
     */
    public Documentacion(Integer numero, String asunto, LocalDateTime fechaPase, TipoDocumento tipoDocumento,
                         ComisionMedica cmOrigen, LocalDateTime fechaActual, Empleado empleadoLogueado) {
        this.numero = numero;
        this.asunto = asunto;
        this.fechaPase = fechaPase;
        this.tipoDocumento = tipoDocumento;
        this.cmOrigen = cmOrigen;
        this.estadoActual = new Registrada();
        agregarCambioEstado(new CambioEstadoDocumentacion(estadoActual, fechaActual, empleadoLogueado));
    }

    // ---------------------------------------------------------------- Eventos (delegan en el estado)

    public void asignarARemito(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.asignarARemito(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void cancelarRemito(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.cancelarRemito(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void agregarABolsin(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.agregarABolsin(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void quitarDeBolsin(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.quitarDeBolsin(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void registrarRetiro(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.registrarRetiro(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void aceptar(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.aceptar(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void noRecibir(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.noRecibir(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void rechazar(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.rechazar(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void redirigir(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.redirigir(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void retomarRegistro(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.retomarRegistro(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    public void darDeBaja(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        estadoActual.darDeBaja(this, historialCambioEstado, fechaActual, empleadoLogueado);
    }

    // ---------------------------------------------------------------- Los llama el estado concreto

    public void agregarCambioEstado(CambioEstadoDocumentacion cambioEstado) {
        this.historialCambioEstado.add(cambioEstado);
    }

    public void setEstado(EstadoDocumentacion estado) {
        this.estadoActual = estado;
    }

    // ---------------------------------------------------------------- Consultas

    public String getAsunto() {
        return asunto;
    }

    public String getDatosDocumentacion() {
        return "N° " + numero + " - " + asunto + " (" + mostrarTipoDocumentacion() + ")";
    }

    public String mostrarTipoDocumentacion() {
        return tipoDocumento.getNombre();
    }

    public Integer getNumero() {
        return numero;
    }

    public ComisionMedica getCmOrigen() {
        return cmOrigen;
    }

    public EstadoDocumentacion getEstadoActual() {
        return estadoActual;
    }

    public String getNombreEstadoActual() {
        return estadoActual.getNombre();
    }

    public List<CambioEstadoDocumentacion> getHistorialCambioEstado() {
        return historialCambioEstado;
    }
}
