package ar.edu.utn.frc.dsi.bolsines.entity;

import jakarta.persistence.CascadeType;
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

@Entity
public class Bolsin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;
    private Integer numeroBolsin;
    private Integer numeroPrecinto;
    private Double peso;

    @ManyToOne(optional = false)
    private ComisionMedica origen;

    @ManyToOne(optional = false)
    private ComisionMedica destino;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "bolsin_id")
    @OrderBy("id ASC")
    private List<Remito> remito = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "bolsin_id")
    @OrderBy("fechaHoraInicio ASC, id ASC")
    private List<CambioEstadoBolsin> cambioEstado = new ArrayList<>();

    protected Bolsin() {
    }

    public Bolsin(Integer numeroBolsin, LocalDateTime fecha, Double peso, Integer numeroPrecinto,
                  ComisionMedica origen, ComisionMedica destino) {
        this.numeroBolsin = numeroBolsin;
        this.fecha = fecha;
        this.peso = peso;
        this.numeroPrecinto = numeroPrecinto;
        this.origen = origen;
        this.destino = destino;
    }

    // ---------------------------------------------------------------- Cambio de estado (sin State)

    /** Cierra el cambio de estado actual y crea uno nuevo con el estado recibido. */
    public void actualizarEstado(Estado nuevoEstado, LocalDateTime fechaHora, Empleado empleadoLogueado) {
        CambioEstadoBolsin actual = buscarCambioEstadoActual();
        if (actual != null) {
            actual.setFechaHoraFin(fechaHora);
        }
        cambioEstado.add(new CambioEstadoBolsin(fechaHora, nuevoEstado, empleadoLogueado));
    }

    private CambioEstadoBolsin buscarCambioEstadoActual() {
        for (CambioEstadoBolsin cambio : cambioEstado) {
            if (cambio.sosActual()) {
                return cambio;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- Documentación (entra al State)

    /** Flujo principal: loop [mientras haya remitos] -> actualizarEstadoDoc(fecha). */
    public void actualizarEstadoDocumentacion(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        for (Remito r : remito) {
            r.actualizarEstadoDoc(fechaActual, empleadoLogueado);
        }
    }

    /** A3: No se recibe toda la documentación. */
    public void actualizarEstadoDocumentacionNoRecibida(List<Integer> noRecibidas, LocalDateTime fechaActual,
                                                       Empleado empleadoLogueado) {
        for (Remito r : remito) {
            r.actualizarEstadoDocNoRecibida(noRecibidas, fechaActual, empleadoLogueado);
        }
    }

    /** A4: Existe documentación que no corresponde al destino. */
    public void actualizarEstadoDocumentacionRechazada(List<Integer> rechazadas, LocalDateTime fechaActual,
                                                      Empleado empleadoLogueado) {
        for (Remito r : remito) {
            r.actualizarEstadoDocRechazada(rechazadas, fechaActual, empleadoLogueado);
        }
    }

    /** A5: La documentación se debe redirigir a otra área. */
    public void actualizarEstadoDocumentacionParaRedirigir(List<Integer> aRedirigir, String area,
                                                          LocalDateTime fechaActual, Empleado empleadoLogueado) {
        for (Remito r : remito) {
            r.actualizarEstadoDocParaRedirigir(aRedirigir, area, fechaActual, empleadoLogueado);
        }
    }

    // ---------------------------------------------------------------- Consultas

    public boolean sosEnviado() {
        CambioEstadoBolsin actual = buscarCambioEstadoActual();
        return actual != null && actual.getEstado().esEnviado();
    }

    public boolean esTuCMDestino(ComisionMedica cm) {
        return destino.sosVos(cm);
    }

    public boolean tuDestinoEsCentral() {
        return destino.esCentral();
    }

    public boolean tenesPrecinto(Integer precinto) {
        return numeroPrecinto.equals(precinto);
    }

    public boolean tuCMOrigenSeLlama(String texto) {
        return origen.getNombre().toLowerCase().contains(texto.toLowerCase());
    }

    public boolean esTuNumero(Integer numero) {
        return numeroBolsin.equals(numero);
    }

    public boolean contieneDocumentaciones(List<Integer> numeros) {
        for (Integer numero : numeros) {
            boolean encontrada = false;
            for (Remito r : remito) {
                if (r.contieneAlgunaDocumentacion(List.of(numero))) {
                    encontrada = true;
                }
            }
            if (!encontrada) {
                return false;
            }
        }
        return true;
    }

    public String getNombreEstadoActual() {
        CambioEstadoBolsin actual = buscarCambioEstadoActual();
        return actual == null ? "" : actual.getEstado().getDescripcion();
    }

    public void agregarRemito(Remito nuevo) {
        remito.add(nuevo);
    }

    public Long getId() {
        return id;
    }

    public Integer getNumeroBolsin() {
        return numeroBolsin;
    }

    public Integer getNumeroPrecinto() {
        return numeroPrecinto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public ComisionMedica getOrigen() {
        return origen;
    }

    public ComisionMedica getDestino() {
        return destino;
    }

    public String getNombreCMOrigen() {
        return origen.getNombre();
    }

    public List<Remito> getRemitos() {
        return remito;
    }

    public List<CambioEstadoBolsin> getCambioEstado() {
        return cambioEstado;
    }
}
