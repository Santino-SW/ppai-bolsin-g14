package ar.edu.utn.frc.dsi.bolsines.entity;

import ar.edu.utn.frc.dsi.bolsines.state.EstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.state.EstadoDocumentacionConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

/** Historial de estados de la Documentación (State con historial). */
@Entity
public class CambioEstadoDocumentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;

    @Convert(converter = EstadoDocumentacionConverter.class)
    private EstadoDocumentacion estado;

    @ManyToOne
    private Empleado responsableCE;

    protected CambioEstadoDocumentacion() {
    }

    public CambioEstadoDocumentacion(EstadoDocumentacion estado, LocalDateTime fechaHoraActual,
                                     Empleado empleadoLogueado) {
        this.fechaHoraInicio = fechaHoraActual;
        this.estado = estado;
        this.responsableCE = empleadoLogueado;
    }

    public boolean sosActual() {
        return fechaHoraFin == null;
    }

    public void setFechaHoraFin(LocalDateTime fechaActual) {
        this.fechaHoraFin = fechaActual;
    }

    public EstadoDocumentacion getEstado() {
        return estado;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    public Empleado getResponsableCE() {
        return responsableCE;
    }
}
