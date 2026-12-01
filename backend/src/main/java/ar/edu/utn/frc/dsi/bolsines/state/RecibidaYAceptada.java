package ar.edu.utn.frc.dsi.bolsines.state;

/**
 * Patrón State · <<ConcreteState>>. Estado final: no sale ninguna transición, así que no redefine nada
 * (cualquier evento cae en la excepción de EstadoDocumentacion).
 */
public class RecibidaYAceptada extends EstadoDocumentacion {

    public RecibidaYAceptada() {
        super("Recibida y aceptada");
    }
}
