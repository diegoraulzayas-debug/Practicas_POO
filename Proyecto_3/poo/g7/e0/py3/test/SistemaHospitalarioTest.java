package test;

import java.io.File;
import java.io.IOException;
import hospital.Main;
import hospital.modelo.archivos.Bitacora;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;
import hospital.modelo.pacientes.PacienteGeneral;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.EnfermeroEspecialista;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.MedicoEspecialista;
import hospital.modelo.personal.MedicoGeneral;
import hospital.modelo.simulacion.EstadoSimulacionException;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.modelo.sistema.EspecialidadIncompatibleException;
import hospital.modelo.sistema.LimitePacientesExcedidoException;
import hospital.modelo.sistema.Sistema;

/**
 * Suite de pruebas automatizadas de unidad, concurrencia, manejo de excepciones
 * y generación de bitácoras para el Proyecto - Etapa 3.
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class SistemaHospitalarioTest {

    /** Contador de pruebas superadas. */
    private static int pruebasExitosas = 0;
    /** Contador de pruebas totales ejecutadas. */
    private static int pruebasTotales = 0;

    /**
     * Constructor privado para la clase de pruebas.
     */
    private SistemaHospitalarioTest() {
    }

    /**
     * Ejecuta todas las pruebas automatizadas de la Etapa 2 y Etapa 3.
     *
     * @param args Argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  INICIANDO SUITE DE PRUEBAS - PROYECTO ETAPA 3  ");
        System.out.println("==================================================");

        testFuncionalidadesEtapa2();
        testExcepcionesEspecialidadYCupo();
        testExcepcionBitacoraAntesDeFinalizar();
        testSimulacionConcurrenteYBitacora();
        testH001PacienteSinMedicoNoFinalizaSimulacion();
        testH002MasDeTresPacientesPorEnfermeroEnTurnosSucesivos();

        System.out.println("\n--------------------------------------------------");
        System.out.println("RESULTADO FINAL: " + pruebasExitosas + "/" + pruebasTotales + " pruebas superadas.");
        if (pruebasExitosas == pruebasTotales) {
            System.out.println(">>> TODAS LAS PRUEBAS PASARON EXITOSAMENTE. <<<");
        } else {
            System.out.println(">>> ALGUNAS PRUEBAS FALLARON. REVISAR IMPLEMENTACIÓN. <<<");
        }
        System.out.println("--------------------------------------------------");
    }

    /**
     * Registra el resultado de una aserción de prueba.
     *
     * @param condicion Condición booleana esperada como verdadera.
     * @param nombrePrueba Descripción de la prueba evaluada.
     */
    private static void afirmar(boolean condicion, String nombrePrueba) {
        pruebasTotales++;
        if (condicion) {
            System.out.println("[PASS] " + nombrePrueba);
            pruebasExitosas++;
        } else {
            System.err.println("[FAIL] " + nombrePrueba);
        }
    }

    /**
     * Verifica que las funcionalidades desarrolladas en las etapas anteriores se conserven intactas.
     */
    private static void testFuncionalidadesEtapa2() {
        System.out.println("\n--- 1. Conservación de Funcionalidades de Etapas 1 y 2 ---");
        Paciente p = new PacienteGeneral(null, null);
        afirmar(p.getNombre().equals("PACIENTE_SIN_NOMBRE"), "Validación de nombre nulo en Paciente");
        afirmar(p.getEspecialidad().equals("GENERAL"), "Especialidad por defecto en PacienteGeneral");

        AtencionMedica profesional = new MedicoGeneral("Dra. Sol", "M-SOL", "C-2");
        Paciente pac = new PacienteGeneral("Ernesto", "Fiebre");
        profesional.darConsulta(pac);
        afirmar(pac.isEstaEnConsulta(), "darConsulta polimórfico marca al paciente en consulta");

        profesional.darTratamiento(pac, "Paracetamol 500mg");
        afirmar(!pac.isEstaEnConsulta() && pac.isEstaEnTratamiento(),
                "darTratamiento finaliza consulta y pasa a tratamiento");

        JefeEnfermeria jefe = new JefeEnfermeria("Jefa Marta", "J-01", "VESPERTINO", 3);
        Enfermero[] equipo = new Enfermero[] {
            new EnfermeroEspecialista("Enf 1", "01", "UCI", "ACLS"),
            new EnfermeroEspecialista("Enf 2", "02", "PEDIATRIA", "PALS")
        };
        jefe.supervisarGuardia(equipo, 2);
        afirmar(jefe.getPisoAsignado() == 3, "Supervisión de guardia ejecutada por JefeEnfermeria");
    }

    /**
     * Verifica el lanzamiento y captura de EspecialidadIncompatibleException y LimitePacientesExcedidoException.
     */
    private static void testExcepcionesEspecialidadYCupo() {
        System.out.println("\n--- 2. Pruebas de Excepciones Propias (Especialidad y Límite de Cupo) ---");
        Sistema sistema = new Sistema("Hospital Pruebas");
        MedicoEspecialista cardio = new MedicoEspecialista("Dr. Cardio", "C-01", "CARDIOLOGIA", 10, "Clínica");
        EnfermeroEspecialista enfPediatria = new EnfermeroEspecialista("Enf. Ped", "E-01", "PEDIATRIA", "PALS");
        PacienteEspecialidad pacPediatria = new PacienteEspecialidad("Pedrito", "PEDIATRIA", 2, "Control");

        boolean lanzoEspecialidadMedico = false;
        try {
            sistema.asignarPacienteEstricto(pacPediatria, cardio);
        } catch (EspecialidadIncompatibleException e) {
            lanzoEspecialidadMedico = true;
        } catch (LimitePacientesExcedidoException e) {
            lanzoEspecialidadMedico = false;
        }
        afirmar(lanzoEspecialidadMedico,
                "Se lanza EspecialidadIncompatibleException al asignar paciente a médico de otra especialidad");

        PacienteEspecialidad pacCardio = new PacienteEspecialidad("Don Carlos", "CARDIOLOGIA", 4, "Arritmia");
        boolean lanzoEspecialidadEnfermero = false;
        try {
            sistema.asignarPacienteEstricto(pacCardio, enfPediatria);
        } catch (EspecialidadIncompatibleException e) {
            lanzoEspecialidadEnfermero = true;
        } catch (LimitePacientesExcedidoException e) {
            lanzoEspecialidadEnfermero = false;
        }
        afirmar(lanzoEspecialidadEnfermero,
                "Se lanza EspecialidadIncompatibleException al asignar paciente a enfermero de otra especialidad");

        MedicoGeneral medGeneral = new MedicoGeneral("Dr. Cupo", "M-10", "Consultorio 1");
        boolean lanzoLimiteMedico = false;
        try {
            for (int i = 1; i <= 11; i++) {
                sistema.asignarPacienteEstricto(new PacienteGeneral("Pac " + i, "Chequeo"), medGeneral);
            }
        } catch (LimitePacientesExcedidoException e) {
            lanzoLimiteMedico = true;
        } catch (EspecialidadIncompatibleException e) {
            lanzoLimiteMedico = false;
        }
        afirmar(lanzoLimiteMedico && medGeneral.getNoPacientes() == 10,
                "Se lanza LimitePacientesExcedidoException al intentar asignar un paciente 11 a un médico (máx 10)");

        boolean lanzoLimiteEnfermero = false;
        try {
            for (int i = 1; i <= 4; i++) {
                sistema.asignarPacienteEstricto(
                        new PacienteEspecialidad("Nene " + i, "PEDIATRIA", 2, "Control"),
                        enfPediatria
                );
            }
        } catch (LimitePacientesExcedidoException e) {
            lanzoLimiteEnfermero = true;
        } catch (EspecialidadIncompatibleException e) {
            lanzoLimiteEnfermero = false;
        }
        afirmar(lanzoLimiteEnfermero && enfPediatria.getNoPacientes() == 3,
                "Se lanza LimitePacientesExcedidoException al intentar superar los 3 pacientes de un enfermero");
    }

    /**
     * Verifica que intentar generar una bitácora antes de finalizar la simulación lance EstadoSimulacionException.
     */
    private static void testExcepcionBitacoraAntesDeFinalizar() {
        System.out.println("\n--- 3. Prueba de Excepción al Generar Bitácora sin Finalizar Simulación ---");
        Sistema hospital = new Sistema("Hospital Bitácora");
        Bitacora bitacora = new Bitacora(hospital.getNombreHospital());
        SimulacionHospitalaria sim = new SimulacionHospitalaria(hospital, bitacora);

        boolean lanzoExcepcion = false;
        try {
            sim.generarBitacora("test/bitacoras");
        } catch (EstadoSimulacionException e) {
            lanzoExcepcion = true;
        } catch (IOException e) {
            lanzoExcepcion = false;
        }
        afirmar(lanzoExcepcion,
                "Se lanza EstadoSimulacionException al intentar generar bitácora sin haber finalizado la simulación");
    }

    /**
     * Verifica la ejecución concurrente completa con 4 médicos, 4 enfermeros y 12 pacientes,
     * la restricción contra iniciar una segunda simulación simultánea y la generación del archivo .txt.
     */
    private static void testSimulacionConcurrenteYBitacora() {
        System.out.println("\n--- 4. Prueba de Simulación Concurrente con Hilos y Generación de Archivo .txt ---");
        Sistema hospital = new Sistema("Hospital General Universitario");
        Main.cargarDatosDeSimulacion(hospital);

        afirmar(hospital.getNoMedicos() == 4, "4 médicos registrados para la simulación");
        afirmar(hospital.getNoEnfermeros() == 4, "4 enfermeros registrados para la simulación");
        afirmar(hospital.getNoPacientes() == 12, "12 pacientes registrados para la simulación");

        Bitacora bitacora = new Bitacora(hospital.getNombreHospital());
        SimulacionHospitalaria simulacion = new SimulacionHospitalaria(hospital, bitacora);

        try {
            simulacion.iniciarSimulacion();

            // Intentar iniciar otra simulación mientras ya está en ejecución debe lanzar EstadoSimulacionException
            boolean bloqueoDobleInicio = false;
            try {
                simulacion.iniciarSimulacion();
            } catch (EstadoSimulacionException e) {
                bloqueoDobleInicio = true;
            }
            afirmar(bloqueoDobleInicio,
                    "Se lanza EstadoSimulacionException al intentar iniciar una simulación cuando ya hay una en ejecución");

            simulacion.esperarFinalizacion();

            afirmar(!simulacion.isEnEjecucion() && simulacion.isFinalizadaSatisfactoriamente(),
                    "La simulación concurrente finalizó satisfactoriamente");
            afirmar(simulacion.getPacientesAtendidosCompletos() == 12,
                    "Los 12 pacientes concluyeron consulta y tratamiento ("
                    + simulacion.getPacientesAtendidosCompletos() + "/12)");

            boolean todosAtendidos = true;
            for (int i = 0; i < hospital.getNoPacientes(); i++) {
                Paciente p = hospital.getPacientes()[i];
                if (!p.isConsultaFinalizada() || !p.isTratamientoFinalizado() || !p.isAtencionFinalizada()
                        || p.isEstaEnConsulta() || p.isEstaEnTratamiento()) {
                    todosAtendidos = false;
                    break;
                }
            }
            afirmar(todosAtendidos,
                    "Todos los pacientes tienen estado final ATENCIÓN FINALIZADA sin actividades pendientes");

            String rutaBitacora = simulacion.generarBitacora("test/bitacoras");
            File archivo = new File(rutaBitacora);
            afirmar(archivo.exists() && archivo.length() > 0 && rutaBitacora.endsWith(".txt"),
                    "Archivo de bitácora .txt creado y cerrado correctamente: " + archivo.getName());
        } catch (Exception e) {
            afirmar(false, "Excepción inesperada en prueba concurrente: " + e.getMessage());
        }
    }

    /**
     * Verifica la corrección de H-001: si un paciente no puede ser atendido (ej. sin médico compatible),
     * la simulación NO debe marcarse como finalizada satisfactoriamente ni permitir generar la bitácora.
     */
    private static void testH001PacienteSinMedicoNoFinalizaSimulacion() {
        System.out.println("\n--- 5. Prueba H-001: Paciente sin atender impide finalización satisfactoria y bitácora ---");
        Sistema hospital = new Sistema("Hospital H001");
        hospital.registrarMedico(new MedicoGeneral("Dr. General", "M-01", "Consultorio 1"));
        hospital.registrarEnfermero(new EnfermeroEspecialista("Enf. General", "E-01", "GENERAL", "ACLS"));
        hospital.registrarPaciente(new PacienteGeneral("Paciente Atendido", "Gripe"));
        // Paciente de NEUROLOGIA sin médico de esa especialidad registrado
        hospital.registrarPaciente(new PacienteEspecialidad("Paciente Sin Medico", "NEUROLOGIA", 4, "Migraña"));

        Bitacora bitacora = new Bitacora(hospital.getNombreHospital());
        SimulacionHospitalaria sim = new SimulacionHospitalaria(hospital, bitacora);
        try {
            sim.iniciarSimulacion();
            sim.esperarFinalizacion();

            afirmar(!sim.isFinalizadaSatisfactoriamente() && !bitacora.isSimulacionFinalizada(),
                    "H-001: La simulación con pacientes sin atender NO se marca como finalizada satisfactoriamente");

            boolean impidioBitacora = false;
            try {
                sim.generarBitacora("test/bitacoras");
            } catch (EstadoSimulacionException e) {
                impidioBitacora = true;
            }
            afirmar(impidioBitacora,
                    "H-001: Se impide generar la bitácora (EstadoSimulacionException) cuando quedaron pacientes sin atender");
        } catch (Exception e) {
            afirmar(false, "Excepción inesperada en prueba H-001: " + e.getMessage());
        }
    }

    /**
     * Verifica la corrección de H-002: un solo enfermero compatible puede atender a más de 3 pacientes
     * a lo largo de la simulación (respetando el máximo de 3 simultáneos a la vez y liberando su turno al terminar).
     */
    private static void testH002MasDeTresPacientesPorEnfermeroEnTurnosSucesivos() {
        System.out.println("\n--- 6. Prueba H-002: Enfermero atiende a más de 3 pacientes liberando cupos simultáneos ---");
        Sistema hospital = new Sistema("Hospital H002");
        hospital.registrarMedico(new MedicoEspecialista("Dr. Cardio 1", "MC-1", "CARDIOLOGIA", 8, "Clínica"));
        hospital.registrarMedico(new MedicoEspecialista("Dr. Cardio 2", "MC-2", "CARDIOLOGIA", 10, "Hemodinamia"));
        // Un único enfermero de CARDIOLOGIA (sin JefeEnfermeria) para atender a 6 pacientes de CARDIOLOGIA
        EnfermeroEspecialista unicoEnfermero = new EnfermeroEspecialista("Enf. Único Cardio", "EC-1", "CARDIOLOGIA", "ACLS");
        hospital.registrarEnfermero(unicoEnfermero);

        for (int i = 1; i <= 6; i++) {
            hospital.registrarPaciente(new PacienteEspecialidad("CardioPac " + i, "CARDIOLOGIA", 3, "Arritmia"));
        }

        Bitacora bitacora = new Bitacora(hospital.getNombreHospital());
        SimulacionHospitalaria sim = new SimulacionHospitalaria(hospital, bitacora);
        try {
            sim.iniciarSimulacion();
            sim.esperarFinalizacion();

            afirmar(sim.isFinalizadaSatisfactoriamente() && sim.getPacientesAtendidosCompletos() == 6,
                    "H-002: Los 6 pacientes fueron atendidos por un único enfermero compatible en turnos de hasta 3 simultáneos sin bloqueo");
            afirmar(unicoEnfermero.getPacientesEnTratamientoSimultaneo() == 0 && unicoEnfermero.getNoPacientes() == 0,
                    "H-002: Al concluir todos los tratamientos, los cupos simultáneos del enfermero quedaron liberados (0/3)");
        } catch (Exception e) {
            afirmar(false, "Excepción inesperada en prueba H-002: " + e.getMessage());
        }
    }
}
