package hospital;

import java.awt.GraphicsEnvironment;
import hospital.controlador.ControladorHospital;
import hospital.modelo.archivos.Bitacora;
import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.pacientes.PacienteEspecialidad;
import hospital.modelo.pacientes.PacienteGeneral;
import hospital.modelo.personal.EnfermeroEspecialista;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.Medico;
import hospital.modelo.personal.MedicoEspecialista;
import hospital.modelo.personal.MedicoGeneral;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.modelo.sistema.Sistema;
import hospital.vista.VentanaHospital;

/**
 * Clase principal de arranque del Simulador de Sistema Hospitalario Autónomo (Etapa 3).
 * <p>
 * Ensambla la arquitectura Modelo-Vista-Controlador (MVC):
 * </p>
 * <ul>
 *   <li>Inicializa el <b>Modelo</b> ({@link Sistema}, {@link Bitacora} y {@link SimulacionHospitalaria}) con
 *       4 médicos, 4 enfermeros (incluyendo al {@link JefeEnfermeria}) y 12 pacientes de distintas
 *       especialidades para demostrar la ejecución concurrente de consultas y tratamientos, tal como
 *       se ilustra en la Figura 1 de la especificación.</li>
 *   <li>Inicializa la <b>Vista</b> ({@link VentanaHospital}) en Java Swing.</li>
 *   <li>Inicializa el <b>Controlador</b> ({@link ControladorHospital}) que coordina la interacción.</li>
 * </ul>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class Main {

    /**
     * Constructor privado para prevenir la instanciación directa de la clase principal.
     */
    private Main() {
    }

    /**
     * Punto de entrada principal de la aplicación.
     * Configura el Modelo con el personal médico, de enfermería y pacientes,
     * y despliega la interfaz gráfica de usuario en el hilo de eventos de Swing.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String[] args) {
        final Sistema hospital = new Sistema("Hospital General de Especialidades Médicas");
        cargarDatosDeSimulacion(hospital);

        final Bitacora bitacora = new Bitacora(hospital.getNombreHospital());
        final SimulacionHospitalaria simulacion = new SimulacionHospitalaria(hospital, bitacora);

        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Entorno sin pantalla gráfica detectado. Ejecutando simulación en consola...");
            try {
                simulacion.iniciarSimulacion();
                simulacion.esperarFinalizacion();
                String ruta = simulacion.generarBitacora(null);
                System.out.println("Simulación concluida. Bitácora generada en: " + ruta);
            } catch (Exception e) {
                System.err.println("Error durante la ejecución: " + e.getMessage());
            }
            return;
        }

        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaHospital ventana = new VentanaHospital(hospital.getNoPacientes());
                new ControladorHospital(simulacion, ventana);
                ventana.setVisible(true);
            }
        });
    }

    /**
     * Carga en el sistema hospitalario 4 médicos, 4 enfermeros y 12 pacientes
     * distribuidos en Medicina General, Cardiología y Pediatría para demostrar
     * la ejecución concurrente de consultas y tratamientos respetando todas las
     * restricciones de especialidad y límites de cupo.
     *
     * @param hospital Instancia de {@link Sistema} donde se registran los datos iniciales.
     */
    public static void cargarDatosDeSimulacion(Sistema hospital) {
        if (hospital == null) {
            return;
        }

        // 1. Registro de 4 Médicos (2 Generales y 2 Especialistas)
        MedicoGeneral medGarcia = new MedicoGeneral("García", "MED-10101", "Consultorio 1 - Planta Baja");
        MedicoGeneral medPerez = new MedicoGeneral("Pérez", "MED-10102", "Consultorio 2 - Planta Baja");
        MedicoEspecialista medMendez = new MedicoEspecialista("Méndez", "MED-20201", "CARDIOLOGIA", 12, "Ecocardiografía");
        MedicoEspecialista medSalas = new MedicoEspecialista("Salas", "MED-30301", "PEDIATRIA", 9, "Neonatología");

        hospital.registrarMedico(medGarcia);
        hospital.registrarMedico(medPerez);
        hospital.registrarMedico(medMendez);
        hospital.registrarMedico(medSalas);

        // 2. Registro de 4 Enfermeros (3 Especialistas y 1 Jefe de Enfermería)
        EnfermeroEspecialista enfTorres = new EnfermeroEspecialista("Torres", "ENF-40401", "GENERAL", "Cuidados Clínicos Generales");
        JefeEnfermeria jefaLozano = new JefeEnfermeria("Lozano", "ENF-60601", "MATUTINO", 1);
        EnfermeroEspecialista enfCastillo = new EnfermeroEspecialista("Castillo", "ENF-40402", "CARDIOLOGIA", "Soporte Vital Avanzado (ACLS)");
        EnfermeroEspecialista enfGomez = new EnfermeroEspecialista("Gómez", "ENF-50501", "PEDIATRIA", "Cuidados Pediátricos Críticos (PALS)");

        hospital.registrarEnfermero(enfTorres);
        hospital.registrarEnfermero(jefaLozano);
        hospital.registrarEnfermero(enfCastillo);
        hospital.registrarEnfermero(enfGomez);

        // 3. Registro de 12 Pacientes (6 de Medicina General, 3 de Cardiología y 3 de Pediatría)
        hospital.registrarPaciente(new PacienteGeneral("Ana López", "Cefalea tensional y control de presión"));
        hospital.registrarPaciente(new PacienteGeneral("Luis Díaz", "Infección respiratoria aguda"));
        hospital.registrarPaciente(new PacienteGeneral("Carlos Ruiz", "Dolor abdominal y gastritis"));
        hospital.registrarPaciente(new PacienteGeneral("María Fernanda", "Revisión general y fatiga crónica"));
        hospital.registrarPaciente(new PacienteGeneral("Jorge Sánchez", "Faringitis bacteriana"));
        hospital.registrarPaciente(new PacienteGeneral("Sofía Hernández", "Control glucémico preventivo"));

        hospital.registrarPaciente(new PacienteEspecialidad("Roberto Vargas", "CARDIOLOGIA", 4, "Arritmia sinusal"));
        hospital.registrarPaciente(new PacienteEspecialidad("Elena Morales", "CARDIOLOGIA", 3, "Hipertensión arterial sistémica"));
        hospital.registrarPaciente(new PacienteEspecialidad("Miguel Ángel", "CARDIOLOGIA", 5, "Taquicardia supraventricular"));

        hospital.registrarPaciente(new PacienteEspecialidad("Lucía Ramos", "PEDIATRIA", 2, "Control mensual de crecimiento"));
        hospital.registrarPaciente(new PacienteEspecialidad("Mateo Jiménez", "PEDIATRIA", 3, "Síndrome febril pediátrico"));
        hospital.registrarPaciente(new PacienteEspecialidad("Valentina Cruz", "PEDIATRIA", 4, "Bronquiolitis aguda"));
    }

    /**
     * Conserva la demostración de polimorfismo dinámico y estático desarrollada en la Etapa 2.
     *
     * @param hospital Instancia del sistema hospitalario base.
     */
    public static void demostrarPolimorfismo(Sistema hospital) {
        System.out.println("\n=======================================================");
        System.out.println("      DEMOSTRACIÓN DE POLIMORFISMO (ESTÁTICO Y DINÁMICO)");
        System.out.println("=======================================================");

        AtencionMedica[] profesionales = new AtencionMedica[3];
        profesionales[0] = new MedicoGeneral("DRA. GABRIELA RUIZ", "MED-0099", "Consultorio 102");
        profesionales[1] = new MedicoEspecialista("DR. HÉCTOR VEGA", "MED-0088", "CARDIOLOGIA", 15, "Hemodinamia");
        profesionales[2] = new EnfermeroEspecialista("LIC. CARMEN SOSA", "ENF-0077", "CARDIOLOGIA", "ACLS");

        Paciente pacDemo = new PacienteEspecialidad("VALENTINA LOPEZ", "CARDIOLOGIA", 4, "Dolor torácico");

        for (AtencionMedica profesional : profesionales) {
            System.out.println("Ejecutando darConsulta() en objeto de tipo real: "
                    + profesional.getClass().getSimpleName());
            profesional.darConsulta(pacDemo);
        }

        if (hospital != null && hospital.getNoMedicos() > 0) {
            Medico med = hospital.getMedicos()[0];
            med.darTratamiento(pacDemo);
            med.darTratamiento(pacDemo, "Enalapril 10mg cada 12 horas por 30 días.");
        }
    }
}
