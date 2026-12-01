package ar.edu.utn.frc.dsi.bolsines.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ComisionMedica {

    private static final String CODIGO_CENTRAL = "CMC";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;
    private String direccion;
    private String email;
    private String nombre;
    private String telefono;

    protected ComisionMedica() {
    }

    public ComisionMedica(String codigo, String nombre, String direccion, String email, String telefono) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.email = email;
        this.telefono = telefono;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEmail() {
        return email;
    }

    public boolean esCentral() {
        return CODIGO_CENTRAL.equals(codigo);
    }

    public boolean sosVos(ComisionMedica otra) {
        return otra != null && codigo.equals(otra.codigo);
    }

    public boolean tenesCodigo(String codigo) {
        return this.codigo.equalsIgnoreCase(codigo);
    }
}
