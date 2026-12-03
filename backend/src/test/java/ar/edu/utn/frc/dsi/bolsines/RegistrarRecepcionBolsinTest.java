package ar.edu.utn.frc.dsi.bolsines;

import ar.edu.utn.frc.dsi.bolsines.entity.Bolsin;
import ar.edu.utn.frc.dsi.bolsines.entity.DetalleRemito;
import ar.edu.utn.frc.dsi.bolsines.entity.Remito;
import ar.edu.utn.frc.dsi.bolsines.repository.BolsinRepository;
import ar.edu.utn.frc.dsi.bolsines.soporte.DatosIniciales;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ejecuta el CU 28 completo contra la API (boundary -> gestor -> entidades -> State -> base de datos)
 * y verifica lo que quedó persistido.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrarRecepcionBolsinTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    DatosIniciales datos;
    @Autowired
    BolsinRepository bolsines;
    @Autowired
    TransactionTemplate tx;

    @BeforeEach
    void reiniciar() {
        datos.reiniciar();
    }

    private void llamar(String ruta, String json) throws Exception {
        mvc.perform(post("/api/recepcion-bolsin" + ruta).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    /** Estado persistido de cada documentación del bolsín (número -> estado) y de cada remito. */
    private Map<String, String> estadosPersistidos(int numeroBolsin) {
        return tx.execute(s -> {
            Map<String, String> estados = new HashMap<>();
            Bolsin b = bolsines.findAll().stream().filter(x -> x.esTuNumero(numeroBolsin)).findFirst().orElseThrow();
            estados.put("bolsin", b.getNombreEstadoActual());
            var cambiosBolsin = b.getCambioEstado();
            var ultimoBolsin = cambiosBolsin.get(cambiosBolsin.size() - 1).getResponsableCE();
            estados.put("responsable bolsin", ultimoBolsin == null ? null : ultimoBolsin.getNombreCompleto());
            for (Remito r : b.getRemitos()) {
                estados.put("remito " + r.getNumero(), r.getEstado().getDescripcion());
                for (DetalleRemito d : r.getDetalleRemito()) {
                    estados.put("doc " + d.getDocumentacion().getNumero(), d.getDocumentacion().getNombreEstadoActual());
                    estados.put("historial " + d.getDocumentacion().getNumero(),
                            String.valueOf(d.getDocumentacion().getHistorialCambioEstado().size()));
                    var historial = d.getDocumentacion().getHistorialCambioEstado();
                    var responsable = historial.get(historial.size() - 1).getResponsableCE();
                    estados.put("responsable " + d.getDocumentacion().getNumero(),
                            responsable == null ? null : responsable.getNombreCompleto());
                }
            }
            return estados;
        });
    }

    @Test
    void flujoPrincipal_contenidoIgualAlRegistrado() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CBA\"}");
        llamar("/seleccionar-bolsin", "{\"numeroBolsin\":1}");
        llamar("/seleccionar-opcion", "{\"opcion\":1,\"numerosDocumentacion\":[]}");
        mvc.perform(post("/api/recepcion-bolsin/confirmar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrado").value(true))
                .andExpect(jsonPath("$.estadoBolsin").value("Recibido en CM destino"));

        Map<String, String> e = estadosPersistidos(1);
        assertEquals("Recibido en CM destino", e.get("bolsin"));
        assertEquals("Recibido y aceptado", e.get("remito 501"));
        assertEquals("Recibido y aceptado", e.get("remito 502"));
        assertEquals("Recibida y aceptada", e.get("doc 1001"));
        assertEquals("Recibida y aceptada", e.get("doc 1002"));
        assertEquals("Recibida y aceptada", e.get("doc 1003"));
        assertEquals("5", e.get("historial 1001"), "Registrada, En remito, Saliente, Enviado, Aceptada");
        assertEquals("Laura Gómez", e.get("responsable 1001"), "el Encargado de Bolsines logueado (CM Córdoba)");
        assertEquals("Laura Gómez", e.get("responsable bolsin"));
    }

    @Test
    void a3_noSeRecibeTodaLaDocumentacion() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CBA\"}");
        llamar("/seleccionar-bolsin", "{\"numeroBolsin\":2}");
        llamar("/seleccionar-opcion", "{\"opcion\":2,\"numerosDocumentacion\":[1005]}");
        llamar("/confirmar", "{}");

        Map<String, String> e = estadosPersistidos(2);
        assertEquals("Recibida y aceptada", e.get("doc 1004"));
        assertEquals("No recibida", e.get("doc 1005"));
        assertEquals("Recibida y aceptada", e.get("doc 1006"));
        assertEquals("Recibido y aceptado parcial", e.get("remito 503"));
    }

    @Test
    void a4_documentacionQueNoCorrespondeAlDestino() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CBA\"}");
        llamar("/seleccionar-bolsin", "{\"numeroBolsin\":3}");
        llamar("/seleccionar-opcion", "{\"opcion\":3,\"numerosDocumentacion\":[1007]}");
        llamar("/confirmar", "{}");

        Map<String, String> e = estadosPersistidos(3);
        assertEquals("Recibida y rechazada", e.get("doc 1007"));
        assertEquals("Recibida y aceptada", e.get("doc 1008"));
    }

    @Test
    void a5_redirigirAOtraArea() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CMC\"}");
        llamar("/seleccionar-bolsin", "{\"numeroBolsin\":4}");
        llamar("/seleccionar-opcion",
                "{\"opcion\":4,\"numerosDocumentacion\":[1010],\"areaDestino\":\"Gerencia de Asuntos Legales\"}");
        llamar("/confirmar", "{}");

        Map<String, String> e = estadosPersistidos(4);
        assertEquals("Recibida y aceptada", e.get("doc 1009"));
        assertEquals("Para redirigir", e.get("doc 1010"));
    }

    @Test
    void a6_noConfirma_noCambiaNada() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CBA\"}");
        llamar("/seleccionar-bolsin", "{\"numeroBolsin\":1}");
        llamar("/seleccionar-opcion", "{\"opcion\":1,\"numerosDocumentacion\":[]}");
        mvc.perform(post("/api/recepcion-bolsin/no-confirmar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrado").value(false));

        Map<String, String> e = estadosPersistidos(1);
        assertEquals("Enviado", e.get("bolsin"));
        assertEquals("En bolsín enviado", e.get("doc 1001"));
    }

    @Test
    void a1_precintoInexistente() throws Exception {
        llamar("/iniciar", "{\"codigoCM\":\"CBA\"}");
        mvc.perform(post("/api/recepcion-bolsin/filtrar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPrecinto\":\"999999\",\"cmOrigen\":\"\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No se encuentra bolsín con el número de precinto ingresado."));
    }
}
