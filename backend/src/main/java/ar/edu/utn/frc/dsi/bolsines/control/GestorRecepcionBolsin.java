package ar.edu.utn.frc.dsi.bolsines.control;

import ar.edu.utn.frc.dsi.bolsines.boundary.InterfazEmail;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.BolsinResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.DetalleBolsinResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.DocumentacionResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.InicioResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.NotificacionResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.OpcionRecepcionResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.PedidoConfirmacionResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.RemitoResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.ResultadoRecepcionResponse;
import ar.edu.utn.frc.dsi.bolsines.entity.Bolsin;
import ar.edu.utn.frc.dsi.bolsines.entity.ComisionMedica;
import ar.edu.utn.frc.dsi.bolsines.entity.DetalleRemito;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;
import ar.edu.utn.frc.dsi.bolsines.entity.Estado;
import ar.edu.utn.frc.dsi.bolsines.entity.Remito;
import ar.edu.utn.frc.dsi.bolsines.repository.BolsinRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.EmpleadoRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.EstadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <<control>> del CU 28 Registrar recepción de bolsín.
 *
 * Los pasos 1 a 9 (buscar bolsines, mostrar contenido, elegir opción) vienen de la realización de
 * análisis. La parte rediseñada con el patrón State es tomarConfirmacion() y sigue el diagrama de
 * secuencia de diseño.
 */
@Service
public class GestorRecepcionBolsin {

    // Opciones de recepción del paso 7
    private static final int OPCION_CONTENIDO_IGUAL = 1;
    private static final int OPCION_NO_SE_RECIBE_TODA = 2;
    private static final int OPCION_NO_CORRESPONDE_AL_DESTINO = 3;
    private static final int OPCION_REDIRIGIR_A_OTRA_AREA = 4;

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final BolsinRepository bolsinRepository;
    private final EstadoRepository estadoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final InterfazEmail interfazEmail;

    // Atributos del diagrama de clases de diseño
    private LocalDateTime fechaHoraActual;
    private Bolsin bolsinSeleccionado;
    private Empleado empleadoLogueado;

    // Datos elegidos en los pasos anteriores a la confirmación (realización de análisis)
    private ComisionMedica cmUsuarioLogueado;
    private Integer opcionSeleccionada;
    private List<Integer> documentacionSeleccionada = new ArrayList<>();
    private String areaDestino;

    public GestorRecepcionBolsin(BolsinRepository bolsinRepository, EstadoRepository estadoRepository,
                                 EmpleadoRepository empleadoRepository, InterfazEmail interfazEmail) {
        this.bolsinRepository = bolsinRepository;
        this.estadoRepository = estadoRepository;
        this.empleadoRepository = empleadoRepository;
        this.interfazEmail = interfazEmail;
    }

    // ================================================================== Pasos 1 a 4

    @Transactional(readOnly = true)
    public InicioResponse nuevaRecepcionBolsin(String codigoCMUsuarioLogueado) {
        limpiarSeleccion();
        this.empleadoLogueado = buscarEmpleadoLogueado(codigoCMUsuarioLogueado);
        this.cmUsuarioLogueado = empleadoLogueado.getCM();
        List<BolsinResponse> bolsines = buscarBolsinesEnviados().stream().map(this::mostrarDatosBolsin).toList();
        return new InicioResponse(cmUsuarioLogueado.getNombre(), cmUsuarioLogueado.esCentral(),
                empleadoLogueado.getNombreCompleto(), bolsines);
    }

    /**
     * No se implementa el inicio de sesión (CU 5): para la demostración el usuario logueado es el
     * Encargado de Bolsines asignado a la comisión médica elegida.
     */
    private Empleado buscarEmpleadoLogueado(String codigoCM) {
        if (codigoCM == null || codigoCM.isBlank()) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "No hay una comisión médica seleccionada.");
        }
        for (Empleado empleado : empleadoRepository.findAll()) {
            if (empleado.getCM().tenesCodigo(codigoCM.trim())) {
                return empleado;
            }
        }
        throw new ReglaNegocioException(HttpStatus.NOT_FOUND,
                "No hay un empleado logueado en la comisión médica " + codigoCM + ".");
    }

    private List<Bolsin> buscarBolsinesEnviados() {
        List<Bolsin> enviados = new ArrayList<>();
        for (Bolsin bolsin : bolsinRepository.findAll()) {
            if (bolsin.esTuCMDestino(cmUsuarioLogueado) && bolsin.sosEnviado()) {
                enviados.add(bolsin);
            }
        }
        return enviados;
    }

    private BolsinResponse mostrarDatosBolsin(Bolsin bolsin) {
        return new BolsinResponse(bolsin.getNumeroBolsin(), bolsin.getNombreCMOrigen(),
                String.valueOf(bolsin.getNumeroPrecinto()));
    }

    /** Filtro por número de precinto y/o CM origen (flujos alternativos A1 y A2). */
    @Transactional(readOnly = true)
    public List<BolsinResponse> tomarFiltroBolsines(String numeroPrecinto, String cmOrigen) {
        validarCUIniciado();
        List<Bolsin> bolsines = buscarBolsinesEnviados();
        if (numeroPrecinto != null && !numeroPrecinto.isBlank()) {
            Integer precinto = parsearPrecinto(numeroPrecinto.trim());
            bolsines = bolsines.stream().filter(b -> precinto != null && b.tenesPrecinto(precinto)).toList();
            if (bolsines.isEmpty()) {
                throw new ReglaNegocioException(HttpStatus.NOT_FOUND,
                        "No se encuentra bolsín con el número de precinto ingresado.");
            }
        }
        if (cmOrigen != null && !cmOrigen.isBlank()) {
            bolsines = bolsines.stream().filter(b -> b.tuCMOrigenSeLlama(cmOrigen.trim())).toList();
            if (bolsines.isEmpty()) {
                throw new ReglaNegocioException(HttpStatus.NOT_FOUND,
                        "No se encuentra bolsín con la CM de origen ingresada.");
            }
        }
        return bolsines.stream().map(this::mostrarDatosBolsin).toList();
    }

    private Integer parsearPrecinto(String texto) {
        try {
            return Integer.valueOf(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ================================================================== Pasos 5 a 7

    @Transactional(readOnly = true)
    public DetalleBolsinResponse tomarSeleccionBolsin(Integer numeroBolsin) {
        validarCUIniciado();
        Bolsin seleccionado = null;
        for (Bolsin bolsin : buscarBolsinesEnviados()) {
            if (bolsin.esTuNumero(numeroBolsin)) {
                seleccionado = bolsin;
            }
        }
        if (seleccionado == null) {
            throw new ReglaNegocioException(HttpStatus.NOT_FOUND,
                    "El bolsín seleccionado no está pendiente de recepción en esta comisión médica.");
        }
        this.bolsinSeleccionado = seleccionado;
        this.opcionSeleccionada = null;
        return new DetalleBolsinResponse(seleccionado.getNumeroBolsin(), seleccionado.getNombreCMOrigen(),
                String.valueOf(seleccionado.getNumeroPrecinto()), buscarRemitos(seleccionado),
                buscarOpcionesRecepcion(seleccionado));
    }

    private List<RemitoResponse> buscarRemitos(Bolsin bolsin) {
        List<RemitoResponse> remitos = new ArrayList<>();
        for (Remito remito : bolsin.getRemitos()) {
            List<DocumentacionResponse> documentacion = new ArrayList<>();
            for (DetalleRemito detalle : remito.getDetalleRemito()) {
                Documentacion doc = detalle.getDocumentacion();
                documentacion.add(new DocumentacionResponse(doc.getNumero(), doc.getAsunto(),
                        doc.mostrarTipoDocumentacion(), doc.getNombreEstadoActual(), detalle.getAreaCMCDestino()));
            }
            remitos.add(new RemitoResponse(remito.getNumero(), remito.getEstado().getDescripcion(), documentacion));
        }
        return remitos;
    }

    /** La opción 4 solo se habilita si la CM destino del bolsín es la Comisión Médica Central. */
    private List<OpcionRecepcionResponse> buscarOpcionesRecepcion(Bolsin bolsin) {
        return List.of(
                new OpcionRecepcionResponse(OPCION_CONTENIDO_IGUAL,
                        descripcionOpcion(OPCION_CONTENIDO_IGUAL), false, false, true),
                new OpcionRecepcionResponse(OPCION_NO_SE_RECIBE_TODA,
                        descripcionOpcion(OPCION_NO_SE_RECIBE_TODA), true, false, true),
                new OpcionRecepcionResponse(OPCION_NO_CORRESPONDE_AL_DESTINO,
                        descripcionOpcion(OPCION_NO_CORRESPONDE_AL_DESTINO), true, false, true),
                new OpcionRecepcionResponse(OPCION_REDIRIGIR_A_OTRA_AREA,
                        descripcionOpcion(OPCION_REDIRIGIR_A_OTRA_AREA), true, true, bolsin.tuDestinoEsCentral()));
    }

    private String descripcionOpcion(int opcion) {
        return switch (opcion) {
            case OPCION_CONTENIDO_IGUAL -> "El contenido del bolsín es igual al registrado";
            case OPCION_NO_SE_RECIBE_TODA ->
                    "No se recibe toda la documentación asociada a los remitos que contiene el bolsín";
            case OPCION_NO_CORRESPONDE_AL_DESTINO -> "Existe documentación que no corresponde al destino";
            case OPCION_REDIRIGIR_A_OTRA_AREA -> "La documentación se debe redirigir a otra área";
            default -> throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                    "Debe seleccionar una opción de recepción válida.");
        };
    }

    // ================================================================== Pasos 8 y 9

    @Transactional(readOnly = true)
    public PedidoConfirmacionResponse tomarSeleccionOpcion(Integer opcion, List<Integer> numerosDocumentacion,
                                                           String area) {
        Bolsin bolsin = recuperarBolsinSeleccionado();
        if (opcion == null) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Debe seleccionar una opción de recepción válida.");
        }
        String descripcion = descripcionOpcion(opcion);
        List<Integer> documentacion = numerosDocumentacion == null ? List.of() : List.copyOf(numerosDocumentacion);

        if (opcion == OPCION_REDIRIGIR_A_OTRA_AREA && !bolsin.tuDestinoEsCentral()) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "La opción solo puede usarse cuando la CM destino es la Comisión Médica Central.");
        }
        if (opcion == OPCION_CONTENIDO_IGUAL) {
            documentacion = List.of();
        } else if (documentacion.isEmpty()) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                    "Debe indicar al menos una documentación para la opción seleccionada.");
        } else if (!bolsin.contieneDocumentaciones(documentacion)) {
            throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                    "La documentación indicada no pertenece al bolsín seleccionado.");
        }
        String areaElegida = null;
        if (opcion == OPCION_REDIRIGIR_A_OTRA_AREA) {
            if (area == null || area.isBlank()) {
                throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
                        "Debe indicar el área de la sede central a la que se redirige la documentación.");
            }
            areaElegida = area.trim();
        }

        this.opcionSeleccionada = opcion;
        this.documentacionSeleccionada = documentacion;
        this.areaDestino = areaElegida;

        return new PedidoConfirmacionResponse(opcion, descripcion, bolsin.getNumeroBolsin(), documentacion,
                areaElegida, "¿Confirma el registro de la recepción del bolsín N° " + bolsin.getNumeroBolsin() + "?");
    }

    // ================================================================== Pasos 10 a 12 (rediseño con State)

    /**
     * Mensaje tomarConfirmacion() del diagrama de secuencia de diseño:
     * actualizarEstadoDocumentacion() (que empieza con getFechaHora()), y después
     * actualizarEstadoBolsin() y actualizarEstadoRemito() con la misma fecha y hora.
     */
    @Transactional
    public ResultadoRecepcionResponse tomarConfirmacion() {
        this.bolsinSeleccionado = recuperarBolsinSeleccionado();
        validarOpcionSeleccionada();

        actualizarEstadoDocumentacion();
        actualizarEstadoBolsin();
        actualizarEstadoRemito();
        bolsinRepository.save(bolsinSeleccionado);

        List<NotificacionResponse> notificaciones = enviarNotificacion();
        ResultadoRecepcionResponse resultado = new ResultadoRecepcionResponse(true,
                "La recepción del bolsín N° " + bolsinSeleccionado.getNumeroBolsin() + " se registró con éxito.",
                bolsinSeleccionado.getNumeroBolsin(), bolsinSeleccionado.getNombreEstadoActual(),
                fechaHoraActual.format(FORMATO_FECHA_HORA), empleadoLogueado.getNombreCompleto(),
                buscarRemitos(bolsinSeleccionado), notificaciones);
        finCU();
        return resultado;
    }

    private LocalDateTime getFechaHora() {
        return LocalDateTime.now().withNano(0);
    }

    /** El bolsín pasa a "Recibido en CM destino" usando la clase Estado del dominio (sin State). */
    private void actualizarEstadoBolsin() {
        Estado recibidoEnCMDestino = null;
        for (Estado estado : estadoRepository.findAll()) {
            if (estado.esAmbitoBolsin() && estado.esRecibidoEnCMDestino()) {
                recibidoEnCMDestino = estado;
            }
        }
        if (recibidoEnCMDestino == null) {
            throw new IllegalStateException("No está parametrizado el estado Recibido en CM destino.");
        }
        bolsinSeleccionado.actualizarEstado(recibidoEnCMDestino, fechaHoraActual, empleadoLogueado);
    }

    /**
     * Cada remito pasa a "Recibido y aceptado" (Estado del dominio, sin State). Si contiene
     * documentación marcada como no recibida (A3) o que no corresponde al destino (A4) queda
     * "Recibido y aceptado parcial", según la regla de negocio de la ERS.
     */
    private void actualizarEstadoRemito() {
        Estado recibidoYAceptado = null;
        Estado recibidoYAceptadoParcial = null;
        for (Estado estado : estadoRepository.findAll()) {
            if (estado.esAmbitoRemito() && estado.esRecibidoYAceptado()) {
                recibidoYAceptado = estado;
            }
            if (estado.esAmbitoRemito() && estado.esRecibidoYAceptadoParcial()) {
                recibidoYAceptadoParcial = estado;
            }
        }
        if (recibidoYAceptado == null || recibidoYAceptadoParcial == null) {
            throw new IllegalStateException("No están parametrizados los estados de recepción del remito.");
        }
        for (Remito remito : bolsinSeleccionado.getRemitos()) {
            if (esRecepcionParcial(remito)) {
                remito.setEstado(recibidoYAceptadoParcial);
            } else {
                remito.setEstado(recibidoYAceptado);
            }
        }
    }

    private boolean esRecepcionParcial(Remito remito) {
        boolean opcionParcial = opcionSeleccionada == OPCION_NO_SE_RECIBE_TODA
                || opcionSeleccionada == OPCION_NO_CORRESPONDE_AL_DESTINO;
        return opcionParcial && remito.contieneAlgunaDocumentacion(documentacionSeleccionada);
    }

    /**
     * Acá entra el patrón State. Flujo principal: bolsinSeleccionado.actualizarEstadoDocumentacion(fecha),
     * igual que en el diagrama de secuencia. Los flujos alternativos recorren la misma cadena
     * Bolsin -> Remito -> DetalleRemito -> Documentacion con el evento que corresponde.
     */
    private void actualizarEstadoDocumentacion() {
        this.fechaHoraActual = getFechaHora();
        switch (opcionSeleccionada) {
            case OPCION_CONTENIDO_IGUAL ->
                    bolsinSeleccionado.actualizarEstadoDocumentacion(fechaHoraActual, empleadoLogueado);
            case OPCION_NO_SE_RECIBE_TODA ->
                    bolsinSeleccionado.actualizarEstadoDocumentacionNoRecibida(documentacionSeleccionada,
                            fechaHoraActual, empleadoLogueado);
            case OPCION_NO_CORRESPONDE_AL_DESTINO ->
                    bolsinSeleccionado.actualizarEstadoDocumentacionRechazada(documentacionSeleccionada,
                            fechaHoraActual, empleadoLogueado);
            case OPCION_REDIRIGIR_A_OTRA_AREA ->
                    bolsinSeleccionado.actualizarEstadoDocumentacionParaRedirigir(documentacionSeleccionada,
                            areaDestino, fechaHoraActual, empleadoLogueado);
            default -> throw new IllegalStateException("Opción de recepción desconocida.");
        }
    }

    /** CU 29 Notificar recepción de bolsín (include): un e-mail simulado por cada CM de origen. */
    private List<NotificacionResponse> enviarNotificacion() {
        Map<String, List<String>> lineasPorCodigoCM = new LinkedHashMap<>();
        Map<String, ComisionMedica> cmPorCodigo = new LinkedHashMap<>();
        for (Remito remito : bolsinSeleccionado.getRemitos()) {
            for (DetalleRemito detalle : remito.getDetalleRemito()) {
                Documentacion doc = detalle.getDocumentacion();
                String linea = "- Remito " + remito.getNumero() + " | " + doc.getDatosDocumentacion() + ": "
                        + doc.getNombreEstadoActual()
                        + (detalle.getAreaCMCDestino() != null ? " -> " + detalle.getAreaCMCDestino() : "");
                ComisionMedica origen = doc.getCmOrigen();
                cmPorCodigo.putIfAbsent(origen.getCodigo(), origen);
                lineasPorCodigoCM.computeIfAbsent(origen.getCodigo(), c -> new ArrayList<>()).add(linea);
            }
        }
        List<NotificacionResponse> notificaciones = new ArrayList<>();
        for (Map.Entry<String, List<String>> entrada : lineasPorCodigoCM.entrySet()) {
            ComisionMedica cm = cmPorCodigo.get(entrada.getKey());
            String asunto = "Recepción del bolsín N° " + bolsinSeleccionado.getNumeroBolsin() + " en "
                    + cmUsuarioLogueado.getNombre();
            String cuerpo = "El bolsín N° " + bolsinSeleccionado.getNumeroBolsin() + " (precinto "
                    + bolsinSeleccionado.getNumeroPrecinto() + ") fue recibido el "
                    + fechaHoraActual.format(FORMATO_FECHA_HORA) + ".\nSituación de la documentación enviada:\n"
                    + String.join("\n", entrada.getValue());
            interfazEmail.enviarCorreo(cm.getEmail(), asunto, cuerpo);
            notificaciones.add(new NotificacionResponse(cm.getNombre() + " <" + cm.getEmail() + ">", asunto, cuerpo));
        }
        return notificaciones;
    }

    // ================================================================== A6, cancelación y soporte

    /** A6: el EB no confirma. Se descarta la opción elegida y puede volver a elegir. */
    @Transactional(readOnly = true)
    public ResultadoRecepcionResponse tomarNoConfirmacion() {
        Bolsin bolsin = recuperarBolsinSeleccionado();
        validarOpcionSeleccionada();
        this.opcionSeleccionada = null;
        this.documentacionSeleccionada = new ArrayList<>();
        this.areaDestino = null;
        return new ResultadoRecepcionResponse(false,
                "No se registró la recepción. Puede seleccionar nuevamente la opción de recepción.",
                bolsin.getNumeroBolsin(), bolsin.getNombreEstadoActual(), null, null, List.of(), List.of());
    }

    /** Observación 1: el EB puede cancelar el caso de uso cuando lo decida. */
    public void cancelarCU() {
        finCU();
    }

    private void finCU() {
        limpiarSeleccion();
        this.cmUsuarioLogueado = null;
        this.empleadoLogueado = null;
    }

    private void limpiarSeleccion() {
        this.bolsinSeleccionado = null;
        this.opcionSeleccionada = null;
        this.documentacionSeleccionada = new ArrayList<>();
        this.areaDestino = null;
        this.fechaHoraActual = null;
    }

    private void validarCUIniciado() {
        if (cmUsuarioLogueado == null) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT,
                    "Debe iniciar el registro de recepción de bolsín antes de continuar.");
        }
    }

    private void validarOpcionSeleccionada() {
        if (opcionSeleccionada == null) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Primero debe seleccionar una opción de recepción.");
        }
    }

    /**
     * El bolsín seleccionado se guarda entre pedidos HTTP; acá se vuelve a leer de la base dentro de
     * la transacción actual para poder recorrer sus remitos y guardar los cambios.
     */
    private Bolsin recuperarBolsinSeleccionado() {
        validarCUIniciado();
        if (bolsinSeleccionado == null) {
            throw new ReglaNegocioException(HttpStatus.CONFLICT, "Primero debe seleccionar un bolsín.");
        }
        return bolsinRepository.findById(bolsinSeleccionado.getId())
                .orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "No se encuentra el bolsín."));
    }
}
