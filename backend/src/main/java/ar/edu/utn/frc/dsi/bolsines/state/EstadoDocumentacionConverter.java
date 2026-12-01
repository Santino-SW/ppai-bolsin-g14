package ar.edu.utn.frc.dsi.bolsines.state;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Persistencia del estado: en la base se guarda el nombre del estado y al leer se crea el
 * estado concreto correspondiente.
 */
@Converter
public class EstadoDocumentacionConverter implements AttributeConverter<EstadoDocumentacion, String> {

    @Override
    public String convertToDatabaseColumn(EstadoDocumentacion estado) {
        return estado == null ? null : estado.getNombre();
    }

    @Override
    public EstadoDocumentacion convertToEntityAttribute(String nombre) {
        if (nombre == null) {
            return null;
        }
        return switch (nombre) {
            case "Registrada" -> new Registrada();
            case "En remito" -> new EnRemito();
            case "En bolsín saliente" -> new EnBolsinSaliente();
            case "En bolsín enviado" -> new EnBolsinEnviado();
            case "Recibida y aceptada" -> new RecibidaYAceptada();
            case "No recibida" -> new NoRecibida();
            case "Recibida y rechazada" -> new RecibidaYRechazada();
            case "Para redirigir" -> new ParaRedirigir();
            case "De baja" -> new DeBaja();
            default -> throw new IllegalArgumentException("Estado de documentación desconocido: " + nombre);
        };
    }
}
