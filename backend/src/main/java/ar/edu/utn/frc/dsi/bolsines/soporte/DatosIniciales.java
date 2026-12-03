package ar.edu.utn.frc.dsi.bolsines.soporte;

import ar.edu.utn.frc.dsi.bolsines.entity.Bolsin;
import ar.edu.utn.frc.dsi.bolsines.entity.ComisionMedica;
import ar.edu.utn.frc.dsi.bolsines.entity.DetalleRemito;
import ar.edu.utn.frc.dsi.bolsines.entity.Documentacion;
import ar.edu.utn.frc.dsi.bolsines.entity.Empleado;
import ar.edu.utn.frc.dsi.bolsines.entity.Estado;
import ar.edu.utn.frc.dsi.bolsines.entity.Remito;
import ar.edu.utn.frc.dsi.bolsines.entity.TipoDocumento;
import ar.edu.utn.frc.dsi.bolsines.repository.BolsinRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.ComisionMedicaRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.EmpleadoRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.EstadoRepository;
import ar.edu.utn.frc.dsi.bolsines.repository.TipoDocumentoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Datos de prueba para la demostración. Se cargan solo si la base está vacía.
 * No forman parte de la realización del caso de uso.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final EstadoRepository estados;
    private final ComisionMedicaRepository comisiones;
    private final TipoDocumentoRepository tipos;
    private final BolsinRepository bolsines;
    private final EmpleadoRepository empleados;

    private final Map<String, Estado> estadoPorClave = new HashMap<>();
    private final Map<String, Empleado> encargadoPorCM = new HashMap<>();
    private int numeroDocumentacion;
    private int numeroRemito;

    public DatosIniciales(EstadoRepository estados, ComisionMedicaRepository comisiones,
                          TipoDocumentoRepository tipos, BolsinRepository bolsines, EmpleadoRepository empleados) {
        this.estados = estados;
        this.comisiones = comisiones;
        this.tipos = tipos;
        this.bolsines = bolsines;
        this.empleados = empleados;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (estados.count() == 0) {
            cargar();
        } else if (empleados.count() == 0) {
            // Base creada con una versión anterior (sin Empleado): se vuelven a cargar los datos de prueba.
            reiniciar();
        }
    }

    @Transactional
    public void reiniciar() {
        bolsines.deleteAll();
        bolsines.flush();
        tipos.deleteAll();
        empleados.deleteAll();
        empleados.flush();
        comisiones.deleteAll();
        estados.deleteAll();
        estados.flush();
        cargar();
    }

    private void cargar() {
        estadoPorClave.clear();
        encargadoPorCM.clear();
        numeroDocumentacion = 1000;
        numeroRemito = 500;

        // Estados del dominio (Bolsín y Remito no usan State)
        estado(Estado.AMBITO_BOLSIN, "Creado", "Creado");
        estado(Estado.AMBITO_BOLSIN, "Cerrado", "Cerrado");
        estado(Estado.AMBITO_BOLSIN, "Enviado", "Enviado");
        estado(Estado.AMBITO_BOLSIN, "RecibidoEnCMDestino", "Recibido en CM destino");
        estado(Estado.AMBITO_REMITO, "EnBolsinSaliente", "En bolsín saliente");
        estado(Estado.AMBITO_REMITO, "EnBolsinEnviado", "En bolsín enviado");
        estado(Estado.AMBITO_REMITO, "RecibidoYAceptado", "Recibido y aceptado");
        estado(Estado.AMBITO_REMITO, "RecibidoYAceptadoParcial", "Recibido y aceptado parcial");

        ComisionMedica central = comisiones.save(new ComisionMedica("CMC", "Comisión Médica Central",
                "Av. Paseo Colón 1250, C.A.B.A.", "cmc@organismo.gob.ar", "011 4321-0000"));
        ComisionMedica cordoba = comisiones.save(new ComisionMedica("CBA", "Comisión Médica Córdoba",
                "Av. Colón 345, Córdoba", "cm.cordoba@organismo.gob.ar", "0351 422-1000"));
        ComisionMedica rosario = comisiones.save(new ComisionMedica("ROS", "Comisión Médica Rosario",
                "San Lorenzo 1055, Rosario", "cm.rosario@organismo.gob.ar", "0341 448-2000"));
        ComisionMedica mendoza = comisiones.save(new ComisionMedica("MZA", "Comisión Médica Mendoza",
                "San Martín 780, Mendoza", "cm.mendoza@organismo.gob.ar", "0261 429-3000"));
        ComisionMedica villaMaria = comisiones.save(new ComisionMedica("VMA", "Comisión Médica Villa María",
                "Mendoza 1100, Villa María", "cm.villamaria@organismo.gob.ar", "0353 453-4000"));

        // Un Encargado de Bolsines por comisión médica (el "usuario logueado" de la demostración)
        encargado("Martín", "Pérez", "mperez@organismo.gob.ar", central);
        encargado("Laura", "Gómez", "lgomez@organismo.gob.ar", cordoba);
        encargado("Diego", "Fernández", "dfernandez@organismo.gob.ar", rosario);
        encargado("Carla", "Sosa", "csosa@organismo.gob.ar", mendoza);
        encargado("Pablo", "Ríos", "prios@organismo.gob.ar", villaMaria);

        TipoDocumento expediente = tipos.save(new TipoDocumento("Expediente", "Expediente administrativo"));
        TipoDocumento dictamen = tipos.save(new TipoDocumento("Dictamen", "Dictamen médico"));
        TipoDocumento estudio = tipos.save(new TipoDocumento("Estudio médico", "Estudio médico complementario"));
        TipoDocumento carta = tipos.save(new TipoDocumento("Carta documento", "Carta documento"));

        // Enviados a CM Córdoba
        Bolsin b1 = bolsin(1, 1250, 100234, rosario, cordoba, true);
        Remito r1 = remito(b1, true);
        doc(r1, "Expediente 4521/26 - Accidente laboral", expediente, rosario, true);
        doc(r1, "Dictamen médico - Paciente Juárez", dictamen, rosario, true);
        Remito r2 = remito(b1, true);
        doc(r2, "Radiografías de columna - Paciente Juárez", estudio, rosario, true);
        bolsines.save(b1);

        Bolsin b2 = bolsin(2, 980, 100871, mendoza, cordoba, true);
        Remito r3 = remito(b2, true);
        doc(r3, "Expediente 3310/26 - Enfermedad profesional", expediente, mendoza, true);
        doc(r3, "Carta documento - Empleador Viñas del Sol", carta, mendoza, true);
        doc(r3, "Resonancia magnética - Paciente Ortiz", estudio, mendoza, true);
        bolsines.save(b2);

        Bolsin b3 = bolsin(3, 640, 200015, central, cordoba, true);
        Remito r4 = remito(b3, true);
        doc(r4, "Dictamen de apelación - Expediente 2987/25", dictamen, central, true);
        doc(r4, "Expediente 2987/25 - Devolución a CMJ", expediente, central, true);
        bolsines.save(b3);

        // Enviados a la Comisión Médica Central
        Bolsin b4 = bolsin(4, 1530, 300412, cordoba, central, true);
        Remito r5 = remito(b4, true);
        doc(r5, "Recurso de apelación - Expediente 1876/26", expediente, cordoba, true);
        doc(r5, "Liquidación de honorarios periciales", carta, cordoba, true);
        doc(r5, "Dictamen médico - Paciente Ferreyra", dictamen, cordoba, true);
        bolsines.save(b4);

        Bolsin b5 = bolsin(5, 870, 300977, rosario, central, true);
        Remito r6 = remito(b5, true);
        doc(r6, "Expediente 5102/26 - Elevación a CMC", expediente, rosario, true);
        Remito r7 = remito(b5, true);
        doc(r7, "Nota para Gerencia de Asuntos Legales", carta, rosario, true);
        doc(r7, "Electromiograma - Paciente Romero", estudio, rosario, true);
        bolsines.save(b5);

        // Cerrado, todavía no retirado: no debe aparecer en el listado
        Bolsin b6 = bolsin(6, 410, 400100, villaMaria, cordoba, false);
        Remito r8 = remito(b6, false);
        doc(r8, "Expediente 6001/26 - Accidente in itinere", expediente, villaMaria, false);
        bolsines.save(b6);

        Bolsin b7 = bolsin(7, 1120, 100455, villaMaria, cordoba, true);
        Remito r9 = remito(b7, true);
        doc(r9, "Expediente 7015/26 - Hipoacusia laboral", expediente, villaMaria, true);
        doc(r9, "Audiometría tonal - Paciente Benítez", estudio, villaMaria, true);
        Remito r10 = remito(b7, true);
        doc(r10, "Dictamen médico - Paciente Benítez", dictamen, villaMaria, true);
        doc(r10, "Carta documento - ART La Segunda", carta, villaMaria, true);
        bolsines.save(b7);

        Bolsin b8 = bolsin(8, 760, 100512, rosario, cordoba, true);
        Remito r11 = remito(b8, true);
        doc(r11, "Expediente 4688/26 - Lumbalgia crónica", expediente, rosario, true);
        doc(r11, "Tomografía lumbar - Paciente Acosta", estudio, rosario, true);
        bolsines.save(b8);

        Bolsin b9 = bolsin(9, 1890, 300530, mendoza, central, true);
        Remito r12 = remito(b9, true);
        doc(r12, "Recurso de apelación - Expediente 3402/26", expediente, mendoza, true);
        doc(r12, "Dictamen médico - Paciente Quiroga", dictamen, mendoza, true);
        Remito r13 = remito(b9, true);
        doc(r13, "Nota para Gerencia de Prestaciones", carta, mendoza, true);
        doc(r13, "Ecografía de hombro - Paciente Quiroga", estudio, mendoza, true);
        bolsines.save(b9);

        Bolsin b10 = bolsin(10, 520, 300618, villaMaria, central, true);
        Remito r14 = remito(b10, true);
        doc(r14, "Expediente 7120/26 - Elevación por divergencia", expediente, villaMaria, true);
        doc(r14, "Carta documento - Trabajador Medina", carta, villaMaria, true);
        bolsines.save(b10);

        // Enviados a CM Mendoza
        Bolsin b11 = bolsin(11, 940, 500210, cordoba, mendoza, true);
        Remito r15 = remito(b11, true);
        doc(r15, "Expediente 1990/26 - Traslado de trámite", expediente, cordoba, true);
        doc(r15, "Dictamen médico - Paciente Luna", dictamen, cordoba, true);
        bolsines.save(b11);
    }

    private void estado(String ambito, String nombre, String descripcion) {
        estadoPorClave.put(ambito + "|" + nombre, estados.save(new Estado(ambito, nombre, descripcion)));
    }

    private Estado estado(String ambito, String nombre) {
        return estadoPorClave.get(ambito + "|" + nombre);
    }

    private void encargado(String nombre, String apellido, String email, ComisionMedica cm) {
        encargadoPorCM.put(cm.getCodigo(), empleados.save(new Empleado(nombre, apellido, email, cm)));
    }

    private Bolsin bolsin(int numero, double peso, int precinto, ComisionMedica origen, ComisionMedica destino,
                          boolean enviado) {
        LocalDateTime creado = LocalDateTime.now().minusDays(4).withNano(0);
        Empleado responsable = encargadoPorCM.get(origen.getCodigo());
        Bolsin bolsin = new Bolsin(numero, creado, peso, precinto, origen, destino);
        bolsin.actualizarEstado(estado(Estado.AMBITO_BOLSIN, "Creado"), creado, responsable);
        bolsin.actualizarEstado(estado(Estado.AMBITO_BOLSIN, "Cerrado"), creado.plusHours(3), responsable);
        if (enviado) {
            bolsin.actualizarEstado(estado(Estado.AMBITO_BOLSIN, "Enviado"), creado.plusDays(1), responsable);
        }
        return bolsin;
    }

    private Remito remito(Bolsin bolsin, boolean enviado) {
        Remito remito = new Remito(++numeroRemito, bolsin.getFecha(),
                estado(Estado.AMBITO_REMITO, enviado ? "EnBolsinEnviado" : "EnBolsinSaliente"));
        bolsin.agregarRemito(remito);
        return remito;
    }

    /**
     * Lleva la documentación hasta "En bolsín enviado" (o "En bolsín saliente") con las transiciones de
     * la máquina de estados, a través del Context: new() -> asignarARemito() -> agregarABolsin() ->
     * registrarRetiro().
     */
    private void doc(Remito remito, String asunto, TipoDocumento tipo, ComisionMedica origen, boolean enviado) {
        LocalDateTime registrada = LocalDateTime.now().minusDays(5).withNano(0);
        Empleado responsable = encargadoPorCM.get(origen.getCodigo());
        Documentacion documentacion = new Documentacion(++numeroDocumentacion, asunto, registrada, tipo, origen,
                registrada, responsable);
        documentacion.asignarARemito(registrada.plusHours(2), responsable);
        documentacion.agregarABolsin(registrada.plusDays(1), responsable);
        if (enviado) {
            documentacion.registrarRetiro(registrada.plusDays(2), responsable);
        }
        remito.agregarDetalle(new DetalleRemito(documentacion));
    }
}
