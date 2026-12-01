package ar.edu.utn.frc.dsi.bolsines.soporte;

import ar.edu.utn.frc.dsi.bolsines.control.GestorRecepcionBolsin;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.ComisionMedicaResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.MensajeResponse;
import ar.edu.utn.frc.dsi.bolsines.repository.ComisionMedicaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints solo para la demostración (no son parte del CU 28). */
@RestController
@RequestMapping("/api/demo")
public class SoporteDemoController {

    private final ComisionMedicaRepository comisiones;
    private final DatosIniciales datosIniciales;
    private final GestorRecepcionBolsin gestor;

    public SoporteDemoController(ComisionMedicaRepository comisiones, DatosIniciales datosIniciales,
                                 GestorRecepcionBolsin gestor) {
        this.comisiones = comisiones;
        this.datosIniciales = datosIniciales;
        this.gestor = gestor;
    }

    /** Comisiones médicas para simular "la CM del usuario logueado". */
    @GetMapping("/comisiones")
    public List<ComisionMedicaResponse> comisiones() {
        return comisiones.findAll().stream()
                .map(cm -> new ComisionMedicaResponse(cm.getCodigo(), cm.getNombre()))
                .toList();
    }

    @PostMapping("/reiniciar-datos")
    public ResponseEntity<MensajeResponse> reiniciarDatos() {
        gestor.cancelarCU();
        datosIniciales.reiniciar();
        return ResponseEntity.ok(new MensajeResponse("Se volvieron a cargar los datos de prueba."));
    }
}
