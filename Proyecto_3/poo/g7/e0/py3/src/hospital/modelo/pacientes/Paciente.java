package hospital.modelo.pacientes;

import hospital.modelo.sistema.Sistema;

/**
 * Clase abstracta base que modela a un Paciente del sistema hospitalario.
 * Conserva íntegramente los atributos y métodos de la Etapa 2 e incorpora
 * mecanismos sincronizados para identificar el estado de atención del paciente
 * durante la simulación concurrente (Etapa 3), garantizando que un paciente
 * nunca pueda encontrarse simultáneamente en consulta y en tratamiento, y que
 * deba finalizar su consulta antes de comenzar su tratamiento.
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public abstract class Paciente {

    /** Estado inicial cuando el paciente ingresa y es registrado en el hospital. */
    public static final String ESTADO_REGISTRADO = "REGISTRADO EN ESPERA";

    /** Estado cuando el paciente ya fue asignado a un médico compatible. */
    public static final String ESTADO_ASIGNADO = "ASIGNADO A MÉDICO";

    /** Estado cuando el paciente está siendo atendido en consulta médica activa. */
    public static final String ESTADO_EN_CONSULTA = "EN CONSULTA MÉDICA";

    /** Estado cuando el paciente concluyó la consulta y espera inicio de tratamiento. */
    public static final String ESTADO_PENDIENTE_TRATAMIENTO = "CONSULTA FINALIZADA - REQUIERE TRATAMIENTO";

    /** Estado cuando el paciente recibe tratamiento activo por personal de enfermería. */
    public static final String ESTADO_EN_TRATAMIENTO = "EN TRATAMIENTO DE ENFERMERÍA";

    /** Estado final cuando el paciente ha concluido todo su proceso de atención. */
    public static final String ESTADO_ATENDIDO = "ATENCIÓN FINALIZADA";

    /** Nombre inmutable del paciente admitido. */
    private final String nombre;
    /** Especialidad médica requerida o asignada al paciente. */
    private String especialidad;
    /** Prescripción o tratamiento médico indicado al paciente. */
    private String tratamiento;
    /** Indica si el paciente se encuentra actualmente en consulta médica. */
    private boolean estaEnConsulta;
    /** Indica si el paciente se encuentra actualmente recibiendo tratamiento. */
    private boolean estaEnTratamiento;
    /** Indica si el paciente ya finalizó su consulta médica. */
    private boolean consultaFinalizada;
    /** Indica si el paciente requiere tratamiento de enfermería tras su consulta. */
    private boolean requiereTratamiento;
    /** Indica si el paciente ya finalizó su tratamiento de enfermería. */
    private boolean tratamientoFinalizado;
    /** Indica si el proceso completo de atención del paciente ha concluido. */
    private boolean atencionFinalizada;
    /** Cadena descriptiva que identifica el estado actual de atención del paciente. */
    private String estadoAtencion;

    /**
     * Constructor base para inicializar un paciente con su nombre y especialidad requerida.
     *
     * @param nombre Nombre del paciente (inmutable tras construcción).
     * @param especialidad Especialidad médica requerida o asignada.
     */
    public Paciente(String nombre, String especialidad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            this.nombre = "PACIENTE_SIN_NOMBRE";
        } else {
            this.nombre = nombre.trim();
        }
        setEspecialidad(especialidad);
        this.tratamiento = "Sin tratamiento asignado";
        this.estaEnConsulta = false;
        this.estaEnTratamiento = false;
        this.consultaFinalizada = false;
        this.requiereTratamiento = true;
        this.tratamientoFinalizado = false;
        this.atencionFinalizada = false;
        this.estadoAtencion = ESTADO_REGISTRADO;
    }

    /**
     * Obtiene el nombre del paciente.
     *
     * @return Nombre del paciente (inmutable).
     */
    public String getNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la especialidad médica asignada o requerida por el paciente.
     *
     * @return Especialidad en mayúsculas.
     */
    public synchronized String getEspecialidad() {
        return this.especialidad;
    }

    /**
     * Asigna o actualiza la especialidad médica requerida por el paciente.
     *
     * @param especialidad Nombre de la especialidad clínica requerida.
     */
    public synchronized void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            this.especialidad = "GENERAL";
        } else {
            this.especialidad = especialidad.trim().toUpperCase();
        }
    }

    /**
     * Obtiene la prescripción o tratamiento médico asignado actualmente al paciente.
     *
     * @return Cadena con la indicación del tratamiento.
     */
    public synchronized String getTratamiento() {
        return this.tratamiento;
    }

    /**
     * Asigna una prescripción o indicación de tratamiento al paciente.
     *
     * @param tratamiento Descripción del tratamiento administrado.
     */
    public synchronized void setTratamiento(String tratamiento) {
        if (tratamiento == null || tratamiento.trim().isEmpty()) {
            this.tratamiento = "Sin tratamiento asignado";
        } else {
            this.tratamiento = tratamiento.trim();
        }
    }

    /**
     * Indica si el paciente se encuentra actualmente en consulta médica activa.
     *
     * @return true si está en consulta, false en caso contrario.
     */
    public synchronized boolean isEstaEnConsulta() {
        return this.estaEnConsulta;
    }

    /**
     * Modifica el estado de consulta médica activa del paciente.
     * Garantiza exclusión mutua para que no esté en tratamiento al mismo tiempo.
     *
     * @param estaEnConsulta true para marcar en consulta, false para liberar.
     */
    public synchronized void setEstaEnConsulta(boolean estaEnConsulta) {
        this.estaEnConsulta = estaEnConsulta;
        if (estaEnConsulta) {
            this.estaEnTratamiento = false;
            this.estadoAtencion = ESTADO_EN_CONSULTA;
        }
    }

    /**
     * Indica si el paciente se encuentra bajo tratamiento o cuidado activo.
     *
     * @return true si está en tratamiento, false en caso contrario.
     */
    public synchronized boolean isEstaEnTratamiento() {
        return this.estaEnTratamiento;
    }

    /**
     * Modifica el estado de tratamiento activo del paciente.
     * Garantiza exclusión mutua para que no esté en consulta al mismo tiempo.
     *
     * @param estaEnTratamiento true si está en tratamiento, false en caso contrario.
     */
    public synchronized void setEstaEnTratamiento(boolean estaEnTratamiento) {
        this.estaEnTratamiento = estaEnTratamiento;
        if (estaEnTratamiento) {
            this.estaEnConsulta = false;
            this.estadoAtencion = ESTADO_EN_TRATAMIENTO;
        }
    }

    /**
     * Obtiene el estado descriptivo actual de atención del paciente.
     *
     * @return Cadena con el estado de atención actual.
     */
    public synchronized String getEstadoAtencion() {
        return this.estadoAtencion;
    }

    /**
     * Actualiza el estado descriptivo de atención del paciente.
     *
     * @param estadoAtencion Nuevo estado de atención.
     */
    public synchronized void setEstadoAtencion(String estadoAtencion) {
        if (estadoAtencion != null && !estadoAtencion.trim().isEmpty()) {
            this.estadoAtencion = estadoAtencion.trim();
        }
    }

    /**
     * Indica si el paciente ya concluyó su consulta médica.
     *
     * @return true si la consulta ha finalizado, false en caso contrario.
     */
    public synchronized boolean isConsultaFinalizada() {
        return this.consultaFinalizada;
    }

    /**
     * Indica si el paciente requiere tratamiento posterior a su consulta.
     *
     * @return true si requiere tratamiento, false en caso contrario.
     */
    public synchronized boolean isRequiereTratamiento() {
        return this.requiereTratamiento;
    }

    /**
     * Define si el paciente requiere tratamiento posterior a la consulta médica.
     *
     * @param requiereTratamiento true si requiere tratamiento, false en caso contrario.
     */
    public synchronized void setRequiereTratamiento(boolean requiereTratamiento) {
        this.requiereTratamiento = requiereTratamiento;
    }

    /**
     * Indica si el tratamiento de enfermería del paciente ya concluyó.
     *
     * @return true si el tratamiento ha finalizado, false en caso contrario.
     */
    public synchronized boolean isTratamientoFinalizado() {
        return this.tratamientoFinalizado;
    }

    /**
     * Indica si el paciente ya completó todo su proceso de atención hospitalaria.
     *
     * @return true si la atención integral finalizó, false si sigue en proceso.
     */
    public synchronized boolean isAtencionFinalizada() {
        return this.atencionFinalizada;
    }

    /**
     * Inicia de manera sincronizada la consulta médica del paciente, verificando que
     * no se encuentre simultáneamente en consulta ni en tratamiento.
     *
     * @return true si se pudo iniciar la consulta de forma segura, false en caso contrario.
     */
    public synchronized boolean iniciarConsultaConcurrente() {
        if (this.estaEnConsulta || this.estaEnTratamiento || this.consultaFinalizada) {
            return false;
        }
        this.estaEnConsulta = true;
        this.estaEnTratamiento = false;
        this.estadoAtencion = ESTADO_EN_CONSULTA;
        return true;
    }

    /**
     * Finaliza de manera sincronizada la consulta médica del paciente y define si pasa
     * a la fase de tratamiento de enfermería o si concluye su atención.
     *
     * @param necesitaTratamiento true si el médico determinó que requiere tratamiento.
     * @param indicacionMedica Prescripción o tratamiento indicado durante la consulta.
     */
    public synchronized void finalizarConsultaConcurrente(boolean necesitaTratamiento, String indicacionMedica) {
        this.estaEnConsulta = false;
        this.consultaFinalizada = true;
        this.requiereTratamiento = necesitaTratamiento;
        if (indicacionMedica != null && !indicacionMedica.trim().isEmpty()) {
            this.tratamiento = indicacionMedica.trim();
        }
        if (necesitaTratamiento) {
            this.estadoAtencion = ESTADO_PENDIENTE_TRATAMIENTO;
        } else {
            this.atencionFinalizada = true;
            this.estadoAtencion = ESTADO_ATENDIDO;
        }
    }

    /**
     * Inicia de manera sincronizada el tratamiento de enfermería del paciente.
     * Garantiza que el paciente haya finalizado su consulta previamente y que no
     * se encuentre simultáneamente en consulta ni en otro tratamiento.
     *
     * @return true si el tratamiento inició válidamente, false si no cumple las precondiciones.
     */
    public synchronized boolean iniciarTratamientoConcurrente() {
        if (!this.consultaFinalizada || !this.requiereTratamiento
                || this.estaEnConsulta || this.estaEnTratamiento || this.tratamientoFinalizado) {
            return false;
        }
        this.estaEnTratamiento = true;
        this.estaEnConsulta = false;
        this.estadoAtencion = ESTADO_EN_TRATAMIENTO;
        return true;
    }

    /**
     * Finaliza de manera sincronizada el tratamiento de enfermería y marca como
     * concluido el proceso de atención del paciente.
     */
    public synchronized void finalizarTratamientoConcurrente() {
        this.estaEnTratamiento = false;
        this.tratamientoFinalizado = true;
        this.atencionFinalizada = true;
        this.estadoAtencion = ESTADO_ATENDIDO;
    }

    /**
     * Reinicia los indicadores de seguimiento de simulación del paciente para permitir
     * una nueva ejecución limpia del simulador.
     */
    public synchronized void reiniciarEstadoAtencion() {
        this.estaEnConsulta = false;
        this.estaEnTratamiento = false;
        this.consultaFinalizada = false;
        this.requiereTratamiento = true;
        this.tratamientoFinalizado = false;
        this.atencionFinalizada = false;
        this.tratamiento = "Sin tratamiento asignado";
        this.estadoAtencion = ESTADO_REGISTRADO;
    }

    /**
     * Registra al paciente en el sistema hospitalario central.
     *
     * @param sistema Instancia central del hospital donde se registra el paciente.
     */
    public void registroEnSistema(Sistema sistema) {
        if (sistema != null) {
            sistema.registrarPaciente(this);
        } else {
            System.out.println("Error: Sistema no válido para registrar paciente.");
        }
    }

    /**
     * Solicita una consulta médica dentro del sistema hospitalario de forma polimórfica.
     *
     * @param sistema Instancia del sistema hospitalario donde se solicita la atención.
     */
    public abstract void solicitarConsulta(Sistema sistema);

    /**
     * Devuelve una descripción detallada de la condición clínica del paciente.
     *
     * @return Cadena que representa el tipo y condición específica del paciente.
     */
    public abstract String obtenerTipoCondicion();

    /**
     * Muestra en consola el estado actual, diagnóstico y tratamiento prescrito al paciente.
     */
    public synchronized void verTratamiento() {
        System.out.println("\n--- Estado y Tratamiento del Paciente ---");
        System.out.println("Paciente: " + this.nombre + " (" + obtenerTipoCondicion() + ")");
        System.out.println("Especialidad requerida: " + this.especialidad);
        System.out.println("Estado de atención: " + this.estadoAtencion);
        if (this.estaEnConsulta) {
            System.out.println("Estado: En consulta médica activa.");
        } else if (this.estaEnTratamiento) {
            System.out.println("Estado: En tratamiento.");
            System.out.println("Indicación / Medicamento: " + this.tratamiento);
        } else if (this.atencionFinalizada) {
            System.out.println("Estado: Atención finalizada (" + this.tratamiento + ").");
        } else {
            System.out.println("Estado: En espera de atención médica.");
        }
    }

    /**
     * Retorna una representación textual concisa del paciente.
     *
     * @return Cadena con el nombre, tipo de condición, especialidad y estado.
     */
    @Override
    public synchronized String toString() {
        return this.nombre + " [" + obtenerTipoCondicion() + " - " + this.especialidad
                + " | Estado: " + this.estadoAtencion + "]";
    }
}
