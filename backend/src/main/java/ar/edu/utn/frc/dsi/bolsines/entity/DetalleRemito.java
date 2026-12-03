package ar.edu.utn.frc.dsi.bolsines.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public class DetalleRemito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String areaCMCDestino;

    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    private Documentacion documentacion;

    protected DetalleRemito() {
    }

    public DetalleRemito(Documentacion documentacion) {
        this.documentacion = documentacion;
    }

    /** Flujo principal (diagrama de secuencia): delega en la documentación. */
    public void aceptarDocumentacion(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        documentacion.aceptar(fechaActual, empleadoLogueado);
    }

    /** A3: la documentación no llegó en el bolsín. */
    public void noRecibirDocumentacion(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        documentacion.noRecibir(fechaActual, empleadoLogueado);
    }

    /** A4: la documentación no corresponde a la CM destino. */
    public void rechazarDocumentacion(LocalDateTime fechaActual, Empleado empleadoLogueado) {
        documentacion.rechazar(fechaActual, empleadoLogueado);
    }

    /** A5: la documentación se redirige a un área de la CMC. */
    public void redirigirDocumentacion(LocalDateTime fechaActual, String area, Empleado empleadoLogueado) {
        this.areaCMCDestino = area;
        documentacion.redirigir(fechaActual, empleadoLogueado);
    }

    public boolean esDeAlgunaDocumentacion(List<Integer> numeros) {
        return numeros.contains(documentacion.getNumero());
    }

    public Documentacion getDocumentacion() {
        return documentacion;
    }

    public String getAreaCMCDestino() {
        return areaCMCDestino;
    }
}
