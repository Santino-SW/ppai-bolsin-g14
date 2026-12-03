package ar.edu.utn.frc.dsi.bolsines.dto;

import java.util.List;

/**
 * Datos que viajan entre la pantalla (React + controller REST) y el gestor.
 * Nunca se devuelve una entidad a la pantalla.
 */
public final class Dtos {

    private Dtos() {
    }

    // ---- Requests ----
    public record IniciarRequest(String codigoCM) {
    }

    public record FiltrarBolsinesRequest(String numeroPrecinto, String cmOrigen) {
    }

    public record SeleccionarBolsinRequest(Integer numeroBolsin) {
    }

    public record SeleccionarOpcionRequest(Integer opcion, List<Integer> numerosDocumentacion, String areaDestino) {
    }

    // ---- Responses ----
    public record BolsinResponse(Integer numeroBolsin, String cmOrigen, String numeroPrecinto) {
    }

    public record InicioResponse(String comisionMedica, boolean esCentral, String empleadoLogueado,
                                 List<BolsinResponse> bolsines) {
    }

    public record DocumentacionResponse(Integer numero, String asunto, String tipoDocumento, String estado,
                                        String areaDestino) {
    }

    public record RemitoResponse(Integer numeroRemito, String estado, List<DocumentacionResponse> documentacion) {
    }

    public record OpcionRecepcionResponse(Integer codigo, String descripcion, boolean requiereSeleccionDocumentacion,
                                          boolean requiereAreaDestino, boolean habilitada) {
    }

    public record DetalleBolsinResponse(Integer numeroBolsin, String cmOrigen, String numeroPrecinto,
                                        List<RemitoResponse> remitos, List<OpcionRecepcionResponse> opciones) {
    }

    public record PedidoConfirmacionResponse(Integer opcion, String descripcion, Integer numeroBolsin,
                                             List<Integer> numerosDocumentacion, String areaDestino, String mensaje) {
    }

    public record NotificacionResponse(String destinatario, String asunto, String cuerpo) {
    }

    public record ResultadoRecepcionResponse(boolean registrado, String mensaje, Integer numeroBolsin,
                                             String estadoBolsin, String fechaHora, String responsable,
                                             List<RemitoResponse> remitos, List<NotificacionResponse> notificaciones) {
    }

    public record ComisionMedicaResponse(String codigo, String nombre, String empleado) {
    }

    public record MensajeResponse(String mensaje) {
    }
}
