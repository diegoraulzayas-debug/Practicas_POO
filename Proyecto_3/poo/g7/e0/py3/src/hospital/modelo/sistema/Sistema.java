package hospital.modelo.sistema;

import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.Medico;

/**
 * Gestor central del Modelo del hospital que coordina personal médico, de enfermería,
 * pacientes y actas administrativas.
 * Conserva los arreglos polimórficos dinámicos y sobrecarga de métodos de la Etapa 2,
 * incorporando sincronización thread-safe y métodos con propagación de excepciones
 * propias del sistema hospitalario para la Etapa 3.
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class Sistema {

    /** Nombre oficial del centro hospitalario. */
    private String nombreHospital;
    /** Arreglo polimórfico que almacena a los médicos adscritos al hospital. */
    private Medico[] medicos;
    /** Contador del número actual de médicos registrados. */
    private int noMedicos;
    /** Arreglo polimórfico que almacena al personal de enfermería adscrito. */
    private Enfermero[] enfermeros;
    /** Contador del número actual de enfermeros registrados. */
    private int noEnfermeros;
    /** Arreglo polimórfico que almacena a los pacientes ingresados. */
    private Paciente[] pacientes;
    /** Contador del número actual de pacientes ingresados. */
    private int noPacientes;
    /** Arreglo que almacena las actas administrativas y reportes levantados. */
    private ActaAdministrativa[] actasAdministrativas;
    /** Contador del número actual de actas administrativas registradas. */
    private int noActas;

    /** Capacidad inicial por defecto para el arreglo de médicos. */
    public static final int CAPACIDAD_INICIAL_MEDICOS = 50;
    /** Capacidad inicial por defecto para el arreglo de enfermeros. */
    public static final int CAPACIDAD_INICIAL_ENFERMEROS = 100;
    /** Capacidad inicial por defecto para el arreglo de pacientes. */
    public static final int CAPACIDAD_INICIAL_PACIENTES = 10;
    /** Capacidad inicial por defecto para el arreglo de actas administrativas. */
    public static final int CAPACIDAD_INICIAL_ACTAS = 20;

    /**
     * Constructor que inicializa el sistema hospitalario con un nombre personalizado
     * y capacidades iniciales para los arreglos dinámicos.
     *
     * @param nombreHospital Nombre institucional del hospital.
     */
    public Sistema(String nombreHospital) {
        setNombreHospital(nombreHospital);
        this.medicos = new Medico[CAPACIDAD_INICIAL_MEDICOS];
        this.noMedicos = 0;
        this.enfermeros = new Enfermero[CAPACIDAD_INICIAL_ENFERMEROS];
        this.noEnfermeros = 0;
        this.pacientes = new Paciente[CAPACIDAD_INICIAL_PACIENTES];
        this.noPacientes = 0;
        this.actasAdministrativas = new ActaAdministrativa[CAPACIDAD_INICIAL_ACTAS];
        this.noActas = 0;
    }

    /**
     * Constructor por defecto que asigna el nombre "Hospital Central Universitario".
     */
    public Sistema() {
        this("Hospital Central Universitario");
    }

    /**
     * Obtiene el nombre del hospital.
     *
     * @return Cadena de texto con el nombre institucional.
     */
    public synchronized String getNombreHospital() {
        return this.nombreHospital;
    }

    /**
     * Establece o actualiza el nombre del hospital con validación de valores nulos o vacíos.
     *
     * @param nombreHospital Nuevo nombre del hospital.
     */
    public synchronized void setNombreHospital(String nombreHospital) {
        if (nombreHospital == null || nombreHospital.trim().isEmpty()) {
            this.nombreHospital = "Hospital General";
        } else {
            this.nombreHospital = nombreHospital.trim();
        }
    }

    /**
     * Obtiene el arreglo polimórfico de médicos registrados.
     *
     * @return Arreglo de instancias de {@link Medico}.
     */
    public synchronized Medico[] getMedicos() {
        return this.medicos;
    }

    /**
     * Obtiene el número de médicos actualmente registrados.
     *
     * @return Cantidad de médicos.
     */
    public synchronized int getNoMedicos() {
        return this.noMedicos;
    }

    /**
     * Obtiene el arreglo polimórfico del personal de enfermería.
     *
     * @return Arreglo de instancias de {@link Enfermero}.
     */
    public synchronized Enfermero[] getEnfermeros() {
        return this.enfermeros;
    }

    /**
     * Obtiene el número de enfermeros actualmente registrados.
     *
     * @return Cantidad de enfermeros.
     */
    public synchronized int getNoEnfermeros() {
        return this.noEnfermeros;
    }

    /**
     * Obtiene el arreglo polimórfico de pacientes ingresados en el hospital.
     *
     * @return Arreglo de instancias de {@link Paciente}.
     */
    public synchronized Paciente[] getPacientes() {
        return this.pacientes;
    }

    /**
     * Obtiene el número de pacientes actualmente registrados.
     *
     * @return Cantidad de pacientes.
     */
    public synchronized int getNoPacientes() {
        return this.noPacientes;
    }

    /**
     * Obtiene el arreglo de actas administrativas registradas.
     *
     * @return Arreglo de instancias de {@link ActaAdministrativa}.
     */
    public synchronized ActaAdministrativa[] getActasAdministrativas() {
        return this.actasAdministrativas;
    }

    /**
     * Obtiene el total de actas administrativas emitidas.
     *
     * @return Cantidad de actas administrativas.
     */
    public synchronized int getNoActas() {
        return this.noActas;
    }

    /**
     * Busca y retorna al Jefe de Enfermería registrado en el hospital, si existe.
     *
     * @return Instancia de {@link JefeEnfermeria}, o null si no se ha registrado ninguno.
     */
    public synchronized JefeEnfermeria obtenerJefeEnfermeria() {
        for (int i = 0; i < this.noEnfermeros; i++) {
            if (this.enfermeros[i] instanceof JefeEnfermeria) {
                return (JefeEnfermeria) this.enfermeros[i];
            }
        }
        return null;
    }

    /**
     * Registra un acta administrativa en el sistema, redimensionando dinámicamente
     * el arreglo si se alcanza la capacidad máxima actual.
     *
     * @param acta Instancia de {@link ActaAdministrativa} a registrar.
     */
    public synchronized void registrarActa(ActaAdministrativa acta) {
        if (acta == null) {
            System.out.println("Error: No se puede registrar un acta nula.");
            return;
        }
        if (this.noActas == this.actasAdministrativas.length) {
            ActaAdministrativa[] nuevoArreglo = new ActaAdministrativa[this.actasAdministrativas.length * 2];
            for (int i = 0; i < this.actasAdministrativas.length; i++) {
                nuevoArreglo[i] = this.actasAdministrativas[i];
            }
            this.actasAdministrativas = nuevoArreglo;
        }
        this.actasAdministrativas[this.noActas] = acta;
        this.noActas++;
        System.out.println("Acta Administrativa folio ACTA-" + acta.getFolio()
                + " registrada con éxito en el sistema.");
    }

    /**
     * Despliega en consola el listado completo y detalle de todas las actas
     * administrativas levantadas en el hospital.
     */
    public synchronized void listarActas() {
        System.out.println("\n=== REGISTRO GENERAL DE ACTAS ADMINISTRATIVAS (" + this.noActas + ") ===");
        if (this.noActas == 0) {
            System.out.println("No se han levantado actas administrativas en el hospital.");
            return;
        }
        for (int i = 0; i < this.noActas; i++) {
            this.actasAdministrativas[i].mostrarDetalleActa();
        }
    }

    /**
     * Registra un médico en el hospital aplicando polimorfismo dinámico.
     * Evita duplicados y redimensiona el arreglo dinámico al doble si se llena.
     *
     * @param medico Instancia de {@link Medico} (general o especialista) a registrar.
     */
    public synchronized void registrarMedico(Medico medico) {
        if (medico == null) {
            System.out.println("Error: No se puede registrar un médico nulo.");
            return;
        }
        for (int i = 0; i < this.noMedicos; i++) {
            if (this.medicos[i] == medico) {
                System.out.println("Aviso: El médico " + medico.getNombre()
                        + " ya está registrado en el hospital.");
                return;
            }
        }
        if (this.noMedicos == this.medicos.length) {
            Medico[] nuevoArreglo = new Medico[this.medicos.length * 2];
            for (int i = 0; i < this.medicos.length; i++) {
                nuevoArreglo[i] = this.medicos[i];
            }
            this.medicos = nuevoArreglo;
        }
        this.medicos[this.noMedicos] = medico;
        this.noMedicos++;
        System.out.println(medico.getTipoMedico() + " Dr./Dra. "
                + medico.getNombre() + " registrado exitosamente.");
    }

    /**
     * Registra un enfermero en el hospital aplicando polimorfismo dinámico.
     * Evita duplicados y redimensiona el arreglo dinámico al doble si se llena.
     *
     * @param enfermero Instancia de {@link Enfermero} (especialista o jefe) a registrar.
     */
    public synchronized void registrarEnfermero(Enfermero enfermero) {
        if (enfermero == null) {
            System.out.println("Error: No se puede registrar un enfermero nulo.");
            return;
        }
        for (int i = 0; i < this.noEnfermeros; i++) {
            if (this.enfermeros[i] == enfermero) {
                System.out.println("Aviso: El enfermero " + enfermero.getNombre()
                        + " ya está registrado en el hospital.");
                return;
            }
        }
        if (this.noEnfermeros == this.enfermeros.length) {
            Enfermero[] nuevoArreglo = new Enfermero[this.enfermeros.length * 2];
            for (int i = 0; i < this.enfermeros.length; i++) {
                nuevoArreglo[i] = this.enfermeros[i];
            }
            this.enfermeros = nuevoArreglo;
        }
        this.enfermeros[this.noEnfermeros] = enfermero;
        this.noEnfermeros++;
        System.out.println(enfermero.getCargo() + " "
                + enfermero.getNombre() + " registrado exitosamente.");
    }

    /**
     * Registra un paciente en el sistema general aplicando polimorfismo dinámico.
     * Evita duplicados y redimensiona el arreglo dinámico al doble si se llena.
     *
     * @param paciente Instancia de {@link Paciente} (general o de especialidad) a registrar.
     */
    public synchronized void registrarPaciente(Paciente paciente) {
        if (paciente == null) {
            System.out.println("Error: No se puede registrar un paciente nulo.");
            return;
        }
        for (int i = 0; i < this.noPacientes; i++) {
            if (this.pacientes[i] == paciente) {
                System.out.println("Aviso: El paciente " + paciente.getNombre()
                        + " ya está registrado en el hospital.");
                return;
            }
        }

        if (this.noPacientes == this.pacientes.length) {
            Paciente[] nuevoArreglo = new Paciente[this.pacientes.length * 2];
            for (int i = 0; i < this.pacientes.length; i++) {
                nuevoArreglo[i] = this.pacientes[i];
            }
            this.pacientes = nuevoArreglo;
        }
        this.pacientes[this.noPacientes] = paciente;
        this.noPacientes++;
        System.out.println("Paciente " + paciente.getNombre()
                + " registrado en el sistema (" + paciente.obtenerTipoCondicion() + ").");
    }

    /**
     * Asigna un paciente a un médico lanzando excepciones comprobadas si la especialidad
     * no corresponde o si el médico ya alcanzó el límite de 10 pacientes.
     *
     * @param paciente Paciente a asignar.
     * @param medico Médico receptor.
     * @throws EspecialidadIncompatibleException Si la especialidad del médico no corresponde con la del paciente.
     * @throws LimitePacientesExcedidoException Si el médico supera el límite de 10 pacientes.
     */
    public synchronized void asignarPacienteEstricto(Paciente paciente, Medico medico)
            throws EspecialidadIncompatibleException, LimitePacientesExcedidoException {
        if (paciente == null || medico == null) {
            throw new IllegalArgumentException("El paciente y el médico no pueden ser nulos.");
        }
        medico.registrarAsignacion(paciente);
    }

    /**
     * Asigna un paciente a un enfermero lanzando excepciones comprobadas si la especialidad
     * no corresponde o si el enfermero ya alcanzó el límite de 3 pacientes.
     *
     * @param paciente Paciente a asignar.
     * @param enfermero Enfermero receptor.
     * @throws EspecialidadIncompatibleException Si la especialidad del enfermero no corresponde con la del paciente.
     * @throws LimitePacientesExcedidoException Si el enfermero supera el límite de 3 pacientes.
     */
    public synchronized void asignarPacienteEstricto(Paciente paciente, Enfermero enfermero)
            throws EspecialidadIncompatibleException, LimitePacientesExcedidoException {
        if (paciente == null || enfermero == null) {
            throw new IllegalArgumentException("El paciente y el enfermero no pueden ser nulos.");
        }
        enfermero.registrarAsignacion(paciente);
    }

    /**
     * Asigna un paciente a un médico verificando la compatibilidad clínica de especialidad
     * y atendiendo las excepciones correspondientes.
     * Demuestra polimorfismo estático mediante sobrecarga de métodos.
     *
     * @param paciente Paciente a admitir.
     * @param medico Médico al cual se asignará el paciente.
     */
    public synchronized void asignarPaciente(Paciente paciente, Medico medico) {
        if (paciente == null || medico == null) {
            System.out.println("Error: Datos no válidos para asignación a médico.");
            return;
        }
        try {
            asignarPacienteEstricto(paciente, medico);
        } catch (EspecialidadIncompatibleException | LimitePacientesExcedidoException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Asigna un paciente a un enfermero verificando la compatibilidad clínica de especialidad
     * y atendiendo las excepciones correspondientes.
     * Demuestra polimorfismo estático mediante sobrecarga de métodos.
     *
     * @param paciente Paciente a admitir.
     * @param enfermero Enfermero al cual se asignará el paciente.
     */
    public synchronized void asignarPaciente(Paciente paciente, Enfermero enfermero) {
        if (paciente == null || enfermero == null) {
            System.out.println("Error: Datos no válidos para asignación a enfermero.");
            return;
        }
        try {
            asignarPacienteEstricto(paciente, enfermero);
        } catch (EspecialidadIncompatibleException | LimitePacientesExcedidoException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Realiza una asignación automática de un paciente buscando un médico compatible
     * por especialidad que cuente con cupo disponible (balanceando la carga entre médicos de la misma especialidad).
     *
     * @param paciente Paciente que requiere asignación médica.
     * @return El {@link Medico} al que fue asignado el paciente, o null si ninguno tenía cupo/especialidad.
     */
    public synchronized Medico asignarPacienteAutomatico(Paciente paciente) {
        if (paciente == null) {
            return null;
        }

        Medico mejorCandidato = null;
        for (int i = 0; i < this.noMedicos; i++) {
            Medico m = this.medicos[i];
            if (m != null && m.puedeAtender(paciente) && m.getNoPacientes() < Medico.MAX_PACIENTES) {
                if (mejorCandidato == null || m.getNoPacientes() < mejorCandidato.getNoPacientes()) {
                    mejorCandidato = m;
                }
            }
        }

        if (mejorCandidato != null) {
            try {
                asignarPacienteEstricto(paciente, mejorCandidato);
                return mejorCandidato;
            } catch (EspecialidadIncompatibleException | LimitePacientesExcedidoException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }

        System.out.println("No hay médico disponible con cupo para la especialidad "
                + paciente.getEspecialidad() + " del paciente " + paciente.getNombre());
        return null;
    }

    /**
     * Reinicia el estado de atención de todos los pacientes y limpia las listas
     * de asignación de médicos y enfermeros para permitir una nueva simulación limpia.
     */
    public synchronized void prepararNuevaSimulacion() {
        for (int i = 0; i < this.noMedicos; i++) {
            if (this.medicos[i] != null) {
                this.medicos[i].reiniciarAsignaciones();
            }
        }
        for (int i = 0; i < this.noEnfermeros; i++) {
            if (this.enfermeros[i] != null) {
                this.enfermeros[i].reiniciarAsignaciones();
            }
        }
        for (int i = 0; i < this.noPacientes; i++) {
            if (this.pacientes[i] != null) {
                this.pacientes[i].reiniciarEstadoAtencion();
            }
        }
    }

    /**
     * Despliega en consola un resumen general con las estadísticas operativas del hospital:
     * cantidad de médicos, enfermeros, pacientes y actas administrativas.
     */
    public synchronized void mostrarEstadisticas() {
        System.out.println("\n=======================================================");
        System.out.println("       ESTADO ACTUAL DEL HOSPITAL: " + this.nombreHospital);
        System.out.println("=======================================================");
        System.out.println("Total de médicos registrados: " + this.noMedicos
                + " (Capacidad actual: " + this.medicos.length + ")");
        System.out.println("Total de enfermeros registrados: " + this.noEnfermeros
                + " (Capacidad actual: " + this.enfermeros.length + ")");
        System.out.println("Total de pacientes ingresados: " + this.noPacientes
                + " (Capacidad actual: " + this.pacientes.length + ")");
        System.out.println("Total de actas administrativas / quejas: " + this.noActas);
        System.out.println("=======================================================\n");
    }
}
