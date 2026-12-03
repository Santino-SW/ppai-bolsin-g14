package ar.edu.utn.frc.dsi.bolsines.state;

/**
 * Patrón State · <<ConcreteState>>. No participa del CU 28. Estado final: no sale ninguna transición,
 * así que no redefine nada (cualquier evento cae en la excepción de EstadoDocumentacion).
 */
public class DeBaja extends EstadoDocumentacion {

    public DeBaja() {
        super("De baja");
    }
}
