package ar.edu.utn.frc.dsi.bolsines.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Empleado del modelo de dominio. Queda registrado como responsable de cada cambio de estado. */
@Entity
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String apellido;
    private String email;
    private String nombre;

    @ManyToOne(optional = false)
    private ComisionMedica asignadoA;

    protected Empleado() {
    }

    public Empleado(String nombre, String apellido, String email, ComisionMedica asignadoA) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.asignadoA = asignadoA;
    }

    public boolean esTuCM(ComisionMedica comisionMedica) {
        return asignadoA.sosVos(comisionMedica);
    }

    public ComisionMedica getCM() {
        return asignadoA;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
