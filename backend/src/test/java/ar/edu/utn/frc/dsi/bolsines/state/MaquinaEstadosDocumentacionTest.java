package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.ComisionMedica;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;
import ar.edu.utn.frc.dsi.bolsines.entity.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias del patrón State (sin base de datos). Todos los eventos se disparan a través del
 * Context (Documentacion), nunca llamando directamente al estado.
 */
class MaquinaEstadosDocumentacionTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 27, 9, 0);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 12, 0);
    private static final LocalDateTime DESPUES = AHORA.plusDays(1);

    private final ComisionMedica cba = new ComisionMedica("CBA", "CM Córdoba", "", "", "");
    private final Empleado origen = new Empleado("Laura", "Gómez", "lgomez@x", cba);
    private final Empleado encargado = new Empleado("Martín", "Pérez", "mperez@x", cba);

    private Documentacion registrada() {
        return new Documentacion(1, "Expediente", T0, new TipoDocumento("Expediente", "Exp"), cba, T0, origen);
    }

    private Documentacion enBolsinEnviado() {
        Documentacion d = registrada();
        d.asignarARemito(T0.plusHours(1), origen);
        d.agregarABolsin(T0.plusHours(2), origen);
        d.registrarRetiro(T0.plusHours(3), origen);
        return d;
    }

    /** El cambio anterior se cierra y el nuevo queda actual, con su fecha y su empleado responsable. */
    private void verificarUltimoCambio(Documentacion d, Class<? extends EstadoDocumentacion> esperado,
                                       LocalDateTime fecha, Empleado responsable) {
        List<CambioEstadoDocumentacion> historial = d.getHistorialCambioEstado();
        CambioEstadoDocumentacion anterior = historial.get(historial.size() - 2);
        CambioEstadoDocumentacion ultimo = historial.get(historial.size() - 1);
        assertEquals(fecha, anterior.getFechaHoraFin(), "se cierra el cambio de estado anterior");
        assertInstanceOf(esperado, ultimo.getEstado());
        assertEquals(fecha, ultimo.getFechaHoraInicio());
        assertNull(ultimo.getFechaHoraFin(), "el nuevo cambio queda como actual");
        assertSame(responsable, ultimo.getResponsableCE(), "se registra el empleado responsable");
        assertInstanceOf(esperado, d.getEstadoActual());
    }

    @Test
    void cu7_new_naceRegistradaConSuPrimerCambioDeEstado() {
        Documentacion d = registrada();
        assertInstanceOf(Registrada.class, d.getEstadoActual());
        assertEquals(1, d.getHistorialCambioEstado().size());
        assertSame(origen, d.getHistorialCambioEstado().get(0).getResponsableCE());
    }

    @Test
    void caminoHastaEnBolsinEnviado_cu15_cu19_cu27() {
        Documentacion d = enBolsinEnviado();
        assertInstanceOf(EnBolsinEnviado.class, d.getEstadoActual());
        assertEquals(4, d.getHistorialCambioEstado().size());
    }

    @Test
    void cu17_cancelarRemito_y_cu20_quitarDeBolsin() {
        Documentacion d = registrada();
        d.asignarARemito(AHORA, origen);
        d.cancelarRemito(DESPUES, origen);
        verificarUltimoCambio(d, Registrada.class, DESPUES, origen);

        Documentacion b = registrada();
        b.asignarARemito(AHORA, origen);
        b.agregarABolsin(AHORA.plusHours(1), origen);
        b.quitarDeBolsin(DESPUES, origen);
        verificarUltimoCambio(b, EnRemito.class, DESPUES, origen);
    }

    @Test
    void cu9_darDeBaja_desdeRegistrada() {
        Documentacion d = registrada();
        d.darDeBaja(AHORA, origen);
        verificarUltimoCambio(d, DeBaja.class, AHORA, origen);
    }

    @Test
    void flujoPrincipal_aceptar_pasaARecibidaYAceptada() {
        Documentacion d = enBolsinEnviado();
        d.aceptar(AHORA, encargado);
        verificarUltimoCambio(d, RecibidaYAceptada.class, AHORA, encargado);
    }

    @Test
    void a3_noRecibir_pasaANoRecibida() {
        Documentacion d = enBolsinEnviado();
        d.noRecibir(AHORA, encargado);
        verificarUltimoCambio(d, NoRecibida.class, AHORA, encargado);
    }

    @Test
    void a4_rechazar_pasaARecibidaYRechazada() {
        Documentacion d = enBolsinEnviado();
        d.rechazar(AHORA, encargado);
        verificarUltimoCambio(d, RecibidaYRechazada.class, AHORA, encargado);
    }

    @Test
    void a5_redirigir_pasaAParaRedirigir() {
        Documentacion d = enBolsinEnviado();
        d.redirigir(AHORA, encargado);
        verificarUltimoCambio(d, ParaRedirigir.class, AHORA, encargado);
    }

    @Test
    void cu31_desdeLosEstadosDelCU28() {
        Documentacion n = enBolsinEnviado();
        n.noRecibir(AHORA, encargado);
        n.retomarRegistro(DESPUES, origen);
        verificarUltimoCambio(n, Registrada.class, DESPUES, origen);

        Documentacion r = enBolsinEnviado();
        r.rechazar(AHORA, encargado);
        r.darDeBaja(DESPUES, origen);
        verificarUltimoCambio(r, DeBaja.class, DESPUES, origen);

        Documentacion p = enBolsinEnviado();
        p.redirigir(AHORA, encargado);
        p.aceptar(DESPUES, encargado);
        verificarUltimoCambio(p, RecibidaYAceptada.class, DESPUES, encargado);

        Documentacion n2 = enBolsinEnviado();
        n2.noRecibir(AHORA, encargado);
        n2.darDeBaja(DESPUES, origen);
        verificarUltimoCambio(n2, DeBaja.class, DESPUES, origen);

        Documentacion r2 = enBolsinEnviado();
        r2.rechazar(AHORA, encargado);
        r2.retomarRegistro(DESPUES, origen);
        verificarUltimoCambio(r2, Registrada.class, DESPUES, origen);

        Documentacion p2 = enBolsinEnviado();
        p2.redirigir(AHORA, encargado);
        p2.rechazar(DESPUES, encargado);
        verificarUltimoCambio(p2, RecibidaYRechazada.class, DESPUES, encargado);
    }

    @Test
    void transicionNoPermitida_seRechazaSinCambiarElEstado() {
        Documentacion d = enBolsinEnviado();
        d.aceptar(AHORA, encargado);
        assertThrows(IllegalStateException.class, () -> d.rechazar(DESPUES, encargado));
        assertThrows(IllegalStateException.class, () -> d.darDeBaja(DESPUES, encargado));
        assertInstanceOf(RecibidaYAceptada.class, d.getEstadoActual());
        assertEquals(5, d.getHistorialCambioEstado().size());

        Documentacion r = registrada();
        assertThrows(IllegalStateException.class, () -> r.aceptar(AHORA, encargado),
                "no se puede aceptar una documentación que no fue enviada");
        assertInstanceOf(Registrada.class, r.getEstadoActual());
    }
}
