package ar.edu.utn.frc.dsi.bolsines.state;

/**
 * Patrón State · <<ConcreteState>>. No participa del CU 28: existe para registrar el historial de la
 * documentación y como destino de otras transiciones. Sus transiciones pertenecen a otros casos de uso
 * (CU 9, 15, 17, 19, 20, 21, 27) y siguen la misma estructura que EnBolsinEnviado.
 */
public class EnBolsinSaliente extends EstadoDocumentacion {

    public EnBolsinSaliente() {
        super("En bolsín saliente");
    }
}
