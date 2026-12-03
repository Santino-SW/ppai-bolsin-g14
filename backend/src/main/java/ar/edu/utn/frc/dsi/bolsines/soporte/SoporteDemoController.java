package ar.edu.utn.frc.dsi.bolsines.soporte;

import ar.edu.utn.frc.dsi.bolsines.control.GestorRecepcionBolsin;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.ComisionMedicaResponse;
import ar.edu.utn.frc.dsi.bolsines.dto.Dtos.MensajeResponse;
import ar.edu.utn.frc.dsi.bolsines.repository.EmpleadoRepository;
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

    private final EmpleadoRepository empleados;
    private final DatosIniciales datosIniciales;
    private final GestorRecepcionBolsin gestor;

    public SoporteDemoController(EmpleadoRepository empleados, DatosIniciales datosIniciales,
                                 GestorRecepcionBolsin gestor) {
        this.empleados = empleados;
        this.datosIniciales = datosIniciales;
        this.gestor = gestor;
    }

    /** Comisiones médicas con su Encargado de Bolsines, para simular "el usuario logueado". */
    @GetMapping("/comisiones")
    public List<ComisionMedicaResponse> comisiones() {
        return empleados.findAll().stream()
                .map(e -> new ComisionMedicaResponse(e.getCM().getCodigo(), e.getCM().getNombre(),
                        e.getNombreCompleto()))
                .toList();
    }

    @PostMapping("/reiniciar-datos")
    public ResponseEntity<MensajeResponse> reiniciarDatos() {
        gestor.cancelarCU();
        datosIniciales.reiniciar();
        return ResponseEntity.ok(new MensajeResponse("Se volvieron a cargar los datos de prueba."));
    }
}
