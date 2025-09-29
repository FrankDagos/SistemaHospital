package org.jcr;

import org.jcr.entidades.*;
import org.jcr.repositorios.InMemoryRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class Main {

    // Repos en memoria
    private static final InMemoryRepository<Hospital> repoHospital = new InMemoryRepository<>();
    private static final InMemoryRepository<Departamento> repoDepartamentos = new InMemoryRepository<>();
    private static final InMemoryRepository<Sala> repoSalas = new InMemoryRepository<>();
    private static final InMemoryRepository<Medico> repoMedicos = new InMemoryRepository<>();
    private static final InMemoryRepository<Paciente> repoPacientes = new InMemoryRepository<>();
    private static final InMemoryRepository<Cita> repoCitas = new InMemoryRepository<>();

    public static void main(String[] args) {
        try {
            // 1) Inicializar hospital + estructura
            Hospital hospital = inicializarHospital();

            // 2) Crear/registrar médicos y pacientes
            List<Medico> medicos = crearMedicos(hospital);
            List<Paciente> pacientes = registrarPacientes(hospital);

            // 2.1) Mostrar nombres del hospital, departamentos, médicos, salas y pacientes
            mostrarDatosHospitalDetallado(hospital);

            // 3) Programar citas médicas (válidas) con CitaManager
            CitaManager citaManager = new CitaManager();
            programarCitas(citaManager, medicos, pacientes, hospital);

            // 4) Mostrar información base del sistema (incluye médico/sala por cita)
            mostrarInformacionCompleta(hospital, citaManager);

            // 5) Prueba de persistencia CSV (guardar y volver a cargar)
            probarPersistencia(citaManager, pacientes, medicos, hospital);

            // 6) Pruebas de validación de negocio
            ejecutarPruebasValidacion(citaManager, medicos, pacientes, hospital);

            // 7) Algunas estadísticas al final
            mostrarEstadisticasFinales(hospital, citaManager);

            System.out.println("\n===== SISTEMA EJECUTADO EXITOSAMENTE =====");
        } catch (Exception e) {
            System.err.println("Error en el sistema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================
    // ===== MÉTODOS DE INICIO ====
    // ============================

    private static Hospital inicializarHospital() {
        System.out.println("Inicializando hospital y departamentos...");

        // Datos distintos a los del profe
        Hospital hospital = new Hospital(
                "Hospital San Martín del Oeste",
                "Av. Mitre 2450, Mendoza",
                "0261-555-1234"
        );
        repoHospital.save(hospital);

        // Departamentos
        Departamento cardio = new Departamento("Unidad de Cardiología", EspecialidadMedica.CARDIOLOGIA);
        Departamento pedia  = new Departamento("Centro Pediátrico Integral", EspecialidadMedica.PEDIATRIA);
        Departamento trauma = new Departamento("Traumatología y Rehabilitación", EspecialidadMedica.TRAUMATOLOGIA);

        hospital.agregarDepartamento(cardio);
        hospital.agregarDepartamento(pedia);
        hospital.agregarDepartamento(trauma);

        repoDepartamentos.save(cardio);
        repoDepartamentos.save(pedia);
        repoDepartamentos.save(trauma);

        crearSalas(cardio, pedia, trauma);

        System.out.println("Hospital inicializado con " + hospital.getDepartamentos().size() + " departamentos\n");
        return hospital;
    }

    private static void crearSalas(Departamento cardio, Departamento pedia, Departamento trauma) {
        // Usamos el método del Departamento para mantener la relación
        Sala s1 = cardio.crearSala("CARD-201", "Consultorio");
        Sala s2 = cardio.crearSala("CARD-202", "Quirófano");
        Sala s3 = pedia.crearSala("PED-401", "Consultorio");
        Sala s4 = trauma.crearSala("TRA-701", "Emergencias");

        repoSalas.save(s1);
        repoSalas.save(s2);
        repoSalas.save(s3);
        repoSalas.save(s4);
    }

    private static List<Medico> crearMedicos(Hospital hospital) {
        System.out.println("Registrando médicos especialistas...");

        Medico m1 = new Medico(
                "Valeria","Rivas","41777888",
                LocalDate.of(1982,2,14),
                TipoSangre.A_POSITIVO,
                "MP-84211",
                EspecialidadMedica.CARDIOLOGIA
        );
        Medico m2 = new Medico(
                "Joaquín","Luna","40555999",
                LocalDate.of(1987,9,3),
                TipoSangre.O_NEGATIVO,
                "MP-55302",
                EspecialidadMedica.PEDIATRIA
        );
        Medico m3 = new Medico(
                "Nicolás","Pardo","39222444",
                LocalDate.of(1979,12,29),
                TipoSangre.B_POSITIVO,
                "MP-79110",
                EspecialidadMedica.TRAUMATOLOGIA
        );

        // Asignar a su departamento según especialidad
        for (Departamento d : repoDepartamentos.findAll()) {
            switch (d.getEspecialidad()) {
                case CARDIOLOGIA   -> d.agregarMedico(m1);
                case PEDIATRIA     -> d.agregarMedico(m2);
                case TRAUMATOLOGIA -> d.agregarMedico(m3);
                default -> {}
            }
        }

        repoMedicos.save(m1);
        repoMedicos.save(m2);
        repoMedicos.save(m3);

        System.out.println("Registrados 3 médicos especialistas\n");
        return List.of(m1, m2, m3);
    }

    private static List<Paciente> registrarPacientes(Hospital hospital) {
        System.out.println("Registrando pacientes...");

        Paciente p1 = new Paciente(
                "Lucía","Cabrera","30111222",
                LocalDate.of(1990,5,6),
                TipoSangre.A_POSITIVO,
                "0261-111-1111","9 de Julio 700"
        );
        Paciente p2 = new Paciente(
                "Mateo","Soria","51222333",
                LocalDate.of(2012,8,21),
                TipoSangre.O_POSITIVO,
                "0261-222-2222","San Lorenzo 1540"
        );
        Paciente p3 = new Paciente(
                "Rocío","Duarte","28999111",
                LocalDate.of(1993,1,17),
                TipoSangre.AB_NEGATIVO,
                "0261-333-3333","Necochea 220"
        );

        hospital.agregarPaciente(p1);
        hospital.agregarPaciente(p2);
        hospital.agregarPaciente(p3);

        // Historias clínicas de demo
        p1.getHistoriaClinica().agregarDiagnostico("Hipertensión controlada");
        p1.getHistoriaClinica().agregarAlergia("Penicilina");
        p2.getHistoriaClinica().agregarDiagnostico("Chequeo anual pediátrico");
        p3.getHistoriaClinica().agregarDiagnostico("Esguince de tobillo");

        repoPacientes.save(p1);
        repoPacientes.save(p2);
        repoPacientes.save(p3);

        System.out.println("Registrados 3 pacientes con historias clínicas\n");
        return List.of(p1, p2, p3);
    }

    // =============================
    // ===== GESTIÓN DE CITAS ======
    // =============================

    private static void programarCitas(CitaManager cm, List<Medico> medicos, List<Paciente> pacientes, Hospital hospital) throws CitaException {
        System.out.println("Programando citas médicas...");

        // (Opcional) debug de salas por departamento
        // verificarSalasPorDepartamento(hospital);

        Sala salaCardio = obtenerSalaPorEspecialidad(hospital, EspecialidadMedica.CARDIOLOGIA);
        if (salaCardio == null) throw new IllegalStateException("No hay sala asignada para CARDIOLOGIA");

        Sala salaPedia = obtenerSalaPorEspecialidad(hospital, EspecialidadMedica.PEDIATRIA);
        if (salaPedia == null) throw new IllegalStateException("No hay sala asignada para PEDIATRIA");

        Sala salaTrauma = obtenerSalaPorEspecialidad(hospital, EspecialidadMedica.TRAUMATOLOGIA);
        if (salaTrauma == null) throw new IllegalStateException("No hay sala asignada para TRAUMATOLOGIA");

        LocalDateTime base = LocalDateTime.now().plusDays(1);

        Cita c1 = cm.programarCita(
                pacientes.get(0),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.CARDIOLOGIA),
                salaCardio,
                base.withHour(9).withMinute(0),
                new BigDecimal("150000.00")
        );
        c1.setObservaciones("Control post ejercicio");

        Cita c2 = cm.programarCita(
                pacientes.get(1),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.PEDIATRIA),
                salaPedia,
                base.withHour(10).withMinute(30),
                new BigDecimal("80000.00")
        );
        c2.setObservaciones("Chequeo escolar");

        Cita c3 = cm.programarCita(
                pacientes.get(2),
                obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.TRAUMATOLOGIA),
                salaTrauma,
                base.plusDays(1).withHour(11).withMinute(15),
                new BigDecimal("120000.00")
        );
        c3.setObservaciones("Dolor de rodilla");

        repoCitas.save(c1); repoCitas.save(c2); repoCitas.save(c3);
        System.out.println("Citas programadas y almacenadas en InMemoryRepository.\n");
    }

    private static Medico obtenerMedicoPorEspecialidad(List<Medico> medicos, EspecialidadMedica esp) {
        return medicos.stream()
                .filter(m -> m.getEspecialidad() == esp)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No hay médico para " + esp));
    }

    private static Sala obtenerSalaPorEspecialidad(Hospital hospital, EspecialidadMedica esp) {
        return hospital.getDepartamentos().stream()
                .filter(dep -> dep.getEspecialidad() == esp)
                .flatMap(dep -> dep.getSalas().stream())
                .findFirst()
                .orElse(null);
    }

    private static void verificarSalasPorDepartamento(Hospital hospital) {
        System.out.println("=== DEBUG Salas por Departamento ===");
        for (Departamento d : hospital.getDepartamentos()) {
            System.out.println("Depto " + d.getEspecialidad() + " -> salas: " + d.getSalas().size());
            for (Sala s : d.getSalas()) {
                System.out.println("   - " + s.getNumero() + " (" + s.getTipo() + ")");
            }
        }
        System.out.println("====================================");
    }

    // =================================
    // ===== PERSISTENCIA (CSV) ========
    // =================================

    private static void probarPersistencia(CitaManager cm, List<Paciente> pacientes, List<Medico> medicos, Hospital hospital) {
        System.out.println("===== PRUEBA DE PERSISTENCIA =====");
        try {
            String archivo = "citas_sanmartin.csv";
            cm.guardarCitas(archivo);
            System.out.println("✓ Citas guardadas en " + archivo);

            CitaManager cm2 = new CitaManager();
            Map<String, Paciente> mapPac = crearMapaPacientes(pacientes);
            Map<String, Medico>   mapMed = crearMapaMedicos(medicos);
            Map<String, Sala>     mapSal = crearMapaSalas(hospital);

            cm2.cargarCitas(archivo, mapPac, mapMed, mapSal);
            System.out.println("✓ Citas cargadas exitosamente desde archivo");

            int total = 0;
            for (Paciente p : pacientes) total += cm2.getCitasPorPaciente(p).size();
            System.out.println("✓ Total de citas cargadas: " + total + "\n");
        } catch (Exception e) {
            System.err.println("✗ Error en persistencia: " + e.getMessage() + "\n");
        }
    }

    private static Map<String, Paciente> crearMapaPacientes(List<Paciente> pacientes) {
        Map<String, Paciente> m = new HashMap<>();
        for (Paciente p : pacientes) m.put(p.getDni(), p);
        return m;
    }

    private static Map<String, Medico> crearMapaMedicos(List<Medico> medicos) {
        Map<String, Medico> m = new HashMap<>();
        for (Medico md : medicos) m.put(md.getDni(), md);
        return m;
    }

    private static Map<String, Sala> crearMapaSalas(Hospital hospital) {
        Map<String, Sala> m = new HashMap<>();
        for (Departamento d : hospital.getDepartamentos()) {
            for (Sala s : d.getSalas()) m.put(s.getNumero(), s);
        }
        return m;
    }

    // =================================
    // ===== PRUEBAS DE VALIDACIÓN =====
    // =================================

    private static void ejecutarPruebasValidacion(CitaManager cm, List<Medico> medicos, List<Paciente> pacientes, Hospital hospital) {
        System.out.println("===== PRUEBAS DE VALIDACIÓN =====");

        Paciente paciente = pacientes.get(0);
        Medico medico = medicos.get(0);
        Sala sala = hospital.getDepartamentos().get(0).getSalas().get(0);

        // 1) Cita en el pasado
        try {
            cm.programarCita(paciente, medico, sala,
                    LocalDateTime.of(2020, 1, 1, 10, 0),
                    new BigDecimal("100000.00"));
            System.out.println("✗ ERROR: Se permitió cita en el pasado");
        } catch (CitaException e) {
            System.out.println("✓ Validación fecha pasado: " + e.getMessage());
        }

        // 2) Costo negativo
        try {
            cm.programarCita(paciente, medico, sala,
                    LocalDateTime.now().plusDays(2).withHour(9),
                    new BigDecimal("-50000.00"));
            System.out.println("✗ ERROR: Se permitió costo negativo");
        } catch (CitaException e) {
            System.out.println("✓ Validación costo negativo: " + e.getMessage());
        }

        // 3) Especialidad incompatible (cardiólogo en sala de pediatría)
        try {
            Medico cardiologo = obtenerMedicoPorEspecialidad(medicos, EspecialidadMedica.CARDIOLOGIA);
            Sala salaPediatria = obtenerSalaPorEspecialidad(hospital, EspecialidadMedica.PEDIATRIA);
            cm.programarCita(paciente, cardiologo, salaPediatria,
                    LocalDateTime.now().plusDays(3).withHour(11),
                    new BigDecimal("100000.00"));
            System.out.println("✗ ERROR: Se permitió especialidad incompatible");
        } catch (CitaException e) {
            System.out.println("✓ Validación especialidad incompatible: " + e.getMessage());
        }

        System.out.println();
    }

    // =================================
    // ===== REPORTES / LISTADOS =======
    // =================================

    // NUEVO: mostrar datos completos del hospital, sus departamentos, médicos, salas y pacientes
    private static void mostrarDatosHospitalDetallado(Hospital hospital) {
        System.out.println("===== DATOS DEL HOSPITAL =====");
        System.out.println("Nombre     : " + hospital.getNombre());
        System.out.println("Dirección  : " + hospital.getDireccion());
        System.out.println("Teléfono   : " + hospital.getTelefono());
        System.out.println("Departamentos (" + hospital.getDepartamentos().size() + "):");

        for (Departamento d : hospital.getDepartamentos()) {
            System.out.println("  • " + d.getNombre() + " [" + d.getEspecialidad() + "]");
            // Médicos del departamento
            if (d.getMedicos().isEmpty()) {
                System.out.println("     Médicos: (sin médicos asignados)");
            } else {
                System.out.println("     Médicos (" + d.getMedicos().size() + "):");
                for (Medico m : d.getMedicos()) {
                    System.out.println("       - " + m.getNombreCompleto()
                            + " | DNI " + m.getDni()
                            + " | Mat. " + m.getMatricula().getNumero()
                            + " | Esp. " + m.getEspecialidad());
                }
            }
            // Salas del departamento
            if (d.getSalas().isEmpty()) {
                System.out.println("     Salas: (sin salas registradas)");
            } else {
                System.out.println("     Salas (" + d.getSalas().size() + "):");
                for (Sala s : d.getSalas()) {
                    System.out.println("       - " + s.getNumero() + " (" + s.getTipo() + ")");
                }
            }
        }

        // Pacientes del hospital
        System.out.println("\nPacientes (" + hospital.getPacientes().size() + "):");
        for (Paciente p : hospital.getPacientes()) {
            System.out.println("  - " + p.getNombreCompleto()
                    + " | DNI " + p.getDni()
                    + " | Tel. " + p.getTelefono()
                    + " | Dir. " + p.getDireccion()
                    + " | HC " + p.getHistoriaClinica().getNumeroHistoria());
        }
        System.out.println();
    }

    // Muestra citas por paciente, incluyendo el MÉDICO y la SALA asignados
    private static void mostrarInformacionCompleta(Hospital hospital, CitaManager cm) {
        System.out.println("===== INFORME INICIAL =====");
        System.out.println("Hospital: " + hospital.getNombre());
        System.out.println("Departamentos: " + hospital.getDepartamentos().size());
        System.out.println("- Médicos: " + repoMedicos.findAll().size());
        System.out.println("- Pacientes: " + repoPacientes.findAll().size());
        System.out.println();

        System.out.println("===== CITAS PROGRAMADAS =====");
        for (Paciente p : hospital.getPacientes()) {
            List<Cita> citas = cm.getCitasPorPaciente(p);
            if (!citas.isEmpty()) {
                System.out.println("Citas de " + p.getNombreCompleto() + ":");
                for (Cita c : citas) {
                    System.out.println("  " + c); // id, fecha, costo, estado, obs (sin paciente/medico/sala por @ToString)
                    System.out.println("    Médico: " + c.getMedico().getNombreCompleto()
                            + " (" + c.getMedico().getEspecialidad() + ") | Mat. "
                            + c.getMedico().getMatricula().getNumero());
                    System.out.println("    Sala: " + c.getSala().getNumero()
                            + " - " + c.getSala().getTipo()
                            + " | Depto: " + c.getSala().getDepartamento().getNombre());
                    if (c.getObservaciones() != null && !c.getObservaciones().isEmpty()) {
                        System.out.println("    Observaciones: " + c.getObservaciones());
                    }
                }
                System.out.println();
            }
        }
    }

    private static void mostrarEstadisticasFinales(Hospital hospital, CitaManager cm) {
        System.out.println("===== ESTADÍSTICAS =====");
        long totalCitas = hospital.getPacientes().stream()
                .mapToLong(p -> cm.getCitasPorPaciente(p).size()).sum();
        System.out.println("Total de citas: " + totalCitas);

        Map<EspecialidadMedica, Long> porEspecialidad =
                repoCitas.findAll().stream()
                        .collect(Collectors.groupingBy(
                                c -> c.getSala().getDepartamento().getEspecialidad(),
                                Collectors.counting()));
        for (var e : porEspecialidad.entrySet()) {
            System.out.println("- " + e.getKey() + ": " + e.getValue());
        }
        System.out.println();
    }
}
