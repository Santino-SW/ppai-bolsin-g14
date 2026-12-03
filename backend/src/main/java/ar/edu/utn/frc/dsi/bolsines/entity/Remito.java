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
public class Remito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;
    private Integer numero;

    @ManyToOne(optional = false)
    private Estado estado;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "remito_id")
    @OrderBy("id ASC")
    private List<DetalleRemito> detalleRemito = new ArrayList<>();

    protected Remito() {
    }

    public Remito(Integer numero, LocalDateTime fecha, Estado estado) {
        this.numero = numero;
        this.fecha = fecha;
        this.estado = estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    /** Flujo principal: loop [mientras haya detalles de remito] -> aceptarDocumentacion(fecha). */
    public void actualizarEstadoDoc(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        for (DetalleRemito detalle : detalleRemito) {
            detalle.aceptarDocumentacion(fechaActual, empleadoLogueado);
        }
    }

    /** A3: la documentación marcada no se recibió; el resto se acepta. */
    public void actualizarEstadoDocNoRecibida(List<Integer> noRecibidas, LocalDateTime fechaActual,
                                             Empleado empleadoLogueado) {
        for (DetalleRemito detalle : detalleRemito) {
            if (detalle.esDeAlgunaDocumentacion(noRecibidas)) {
                detalle.noRecibirDocumentacion(fechaActual, empleadoLogueado);
            } else {
                detalle.aceptarDocumentacion(fechaActual, empleadoLogueado);
            }
        }
    }

    /** A4: la documentación marcada no corresponde al destino; el resto se acepta. */
    public void actualizarEstadoDocRechazada(List<Integer> rechazadas, LocalDateTime fechaActual,
                                             Empleado empleadoLogueado) {
        for (DetalleRemito detalle : detalleRemito) {
            if (detalle.esDeAlgunaDocumentacion(rechazadas)) {
                detalle.rechazarDocumentacion(fechaActual, empleadoLogueado);
            } else {
                detalle.aceptarDocumentacion(fechaActual, empleadoLogueado);
            }
        }
    }

    /** A5: la documentación marcada se redirige a un área de la CMC; el resto se acepta. */
    public void actualizarEstadoDocParaRedirigir(List<Integer> aRedirigir, String area, LocalDateTime fechaActual,
                                                 Empleado empleadoLogueado) {
        for (DetalleRemito detalle : detalleRemito) {
            if (detalle.esDeAlgunaDocumentacion(aRedirigir)) {
                detalle.redirigirDocumentacion(fechaActual, area, empleadoLogueado);
            } else {
                detalle.aceptarDocumentacion(fechaActual, empleadoLogueado);
            }
        }
    }

    public boolean contieneAlgunaDocumentacion(List<Integer> numeros) {
        for (DetalleRemito detalle : detalleRemito) {
            if (detalle.esDeAlgunaDocumentacion(numeros)) {
                return true;
            }
        }
        return false;
    }

    public void agregarDetalle(DetalleRemito detalle) {
        detalleRemito.add(detalle);
    }

    public Integer getNumero() {
        return numero;
    }

    public Estado getEstado() {
        return estado;
    }

    public List<DetalleRemito> getDetalleRemito() {
        return detalleRemito;
    }
}
