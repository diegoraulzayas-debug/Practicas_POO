package hospital.modelo.sistema;

/**
 * Excepción propia del sistema hospitalario que se lanza cuando se intenta superar
 * el límite máximo de pacientes permitidos para un médico (máximo 10 pacientes asignados
 * o 1 en consulta activa) o para un enfermero (máximo 3 pacientes simultáneos).
 * <p>
 * Justificación: Garantiza que las restricciones de cupo establecidas desde la primera
 * y segunda etapa se cumplan de forma estricta bajo entornos secuenciales y concurrentes,
 * impidiendo saturar la capacidad clínica del personal.
 * </p>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class LimitePacientesExcedidoException extends Exception {

    /** Identificador de versión para serialización de la excepción. */
    private static final long serialVersionUID = 1L;

    /** Nombre del profesional cuyo límite fue alcanzado. */
    private final String nombreProfesional;

    /** Límite máximo de pacientes permitido para dicho profesional. */
    private final int limiteMaximo;

    /**
     * Construye una excepción de límite de pacientes excedido con un mensaje descriptivo.
     *
     * @param mensaje Mensaje que describe la condición de exceso de cupo.
     */
    public LimitePacientesExcedidoException(String mensaje) {
        super(mensaje);
        this.nombreProfesional = "NO_ESPECIFICADO";
        this.limiteMaximo = 0;
    }

    /**
     * Construye una excepción indicando el profesional, el paciente rechazado y el cupo máximo.
     *
     * @param nombreProfesional Nombre del médico o enfermero que alcanzó su límite.
     * @param nombrePaciente Nombre del paciente que no pudo ser asignado.
     * @param limiteMaximo Capacidad máxima permitida para el profesional.
     */
    public LimitePacientesExcedidoException(String nombreProfesional, String nombrePaciente, int limiteMaximo) {
        super("Límite de pacientes superado: " + nombreProfesional
                + " ya alcanzó su capacidad máxima permitida (" + limiteMaximo
                + " pacientes) y no puede admitir a " + nombrePaciente + ".");
        this.nombreProfesional = nombreProfesional;
        this.limiteMaximo = limiteMaximo;
    }

    /**
     * Obtiene el nombre del profesional que alcanzó el límite de pacientes.
     *
     * @return Nombre del médico o enfermero.
     */
    public String getNombreProfesional() {
        return this.nombreProfesional;
    }

    /**
     * Obtiene el límite máximo de pacientes permitido para el profesional.
     *
     * @return Cupo máximo de pacientes.
     */
    public int getLimiteMaximo() {
        return this.limiteMaximo;
    }
}
