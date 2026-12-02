package ar.edu.utn.frc.dsi.bolsines.state;

import ar.edu.utn.frc.dsi.bolsines.entity.CambioEstadoDocumentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.ComisionMedica;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pruebas unitarias del patrón State (sin base de datos). */
class MaquinaEstadosDocumentacionTest {

    private static final LocalDateTime AYER = LocalDateTime.of(2026, 11, 30, 10, 0);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 1, 12, 0);

    private Documentacion enBolsinEnviado() {
        Documentacion d = new Documentacion(1, "Expediente", AYER, new TipoDocumento("Expediente", "Exp"),
                new ComisionMedica("CBA", "CM Córdoba", "", "", ""));
        d.agregarCambioEstado(new CambioEstadoDocumentacion(new EnBolsinEnviado(), AYER));
        d.setEstado(new EnBolsinEnviado());
        return d;
    }

    private void verificarHistorial(Documentacion d, Class<? extends EstadoDocumentacion> esperado) {
        List<CambioEstadoDocumentacion> historial = d.getHistorialCambioEstado();
        assertEquals(2, historial.size());
        assertEquals(AHORA, historial.get(0).getFechaHoraFin(), "se cierra el cambio de estado anterior");
        assertInstanceOf(esperado, historial.get(1).getEstado());
        assertEquals(AHORA, historial.get(1).getFechaHoraInicio());
        assertNull(historial.get(1).getFechaHoraFin(), "el nuevo cambio queda como actual");
        assertInstanceOf(esperado, d.getEstadoActual());
    }

    @Test
    void flujoPrincipal_aceptar_pasaARecibidaYAceptada() {
        Documentacion d = enBolsinEnviado();
        d.aceptar(AHORA);
        verificarHistorial(d, RecibidaYAceptada.class);
    }

    @Test
    void a3_noRecibir_pasaANoRecibida() {
        Documentacion d = enBolsinEnviado();
        d.noRecibir(AHORA);
        verificarHistorial(d, NoRecibida.class);
    }

    @Test
    void a4_rechazar_pasaARecibidaYRechazada() {
        Documentacion d = enBolsinEnviado();
        d.rechazar(AHORA);
        verificarHistorial(d, RecibidaYRechazada.class);
    }

    @Test
    void a5_redirigir_pasaAParaRedirigir() {
        Documentacion d = enBolsinEnviado();
        d.redirigir(AHORA);
        verificarHistorial(d, ParaRedirigir.class);
    }

    @Test
    void recibidaYAceptada_noAdmiteTransiciones() {
        Documentacion d = enBolsinEnviado();
        d.aceptar(AHORA);
        assertThrows(IllegalStateException.class, () -> d.aceptar(AHORA));
        assertThrows(IllegalStateException.class, () -> d.rechazar(AHORA));
    }

    @Test
    void transicionesDeCU31_desdeEstadosDelCU28() {
        Documentacion d = enBolsinEnviado();
        d.noRecibir(AHORA);
        d.getEstadoActual().retomarRegistro(d, d.getHistorialCambioEstado(), AHORA.plusDays(1));
        assertInstanceOf(Registrada.class, d.getEstadoActual());

        Documentacion r = enBolsinEnviado();
        r.redirigir(AHORA);
        r.getEstadoActual().aceptar(r, r.getHistorialCambioEstado(), AHORA.plusDays(1));
        assertInstanceOf(RecibidaYAceptada.class, r.getEstadoActual());
        assertEquals(3, r.getHistorialCambioEstado().size());
    }
}
