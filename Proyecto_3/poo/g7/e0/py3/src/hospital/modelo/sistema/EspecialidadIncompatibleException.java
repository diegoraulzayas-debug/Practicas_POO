package hospital.modelo.sistema;

/**
 * Excepción propia del sistema hospitalario que se lanza cuando se intenta asignar
 * o atender a un paciente con un médico o enfermero cuya especialidad clínica
 * no corresponde con la especialidad requerida por el paciente.
 * <p>
 * Justificación: Permite controlar mediante el mecanismo formal de excepciones de Java
 * la regla de negocio fundamental del hospital sobre compatibilidad de especialidades,
 * evitando asignaciones clínicas inválidas sin finalizar inesperadamente el programa.
 * </p>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class EspecialidadIncompatibleException extends Exception {

    /** Identificador de versión para serialización de la excepción. */
    private static final long serialVersionUID = 1L;

    /** Nombre del paciente involucrado en la incompatibilidad. */
    private final String nombrePaciente;

    /** Especialidad requerida por el paciente. */
    private final String especialidadRequerida;

    /** Nombre del profesional médico o de enfermería. */
    private final String nombreProfesional;

    /** Especialidad del profesional que intentó recibir la asignación. */
    private final String especialidadProfesional;

    /**
     * Construye una excepción de incompatibilidad de especialidad con un mensaje descriptivo.
     *
     * @param mensaje Descripción detallada del error de compatibilidad clínica.
     */
    public EspecialidadIncompatibleException(String mensaje) {
        super(mensaje);
        this.nombrePaciente = "NO_ESPECIFICADO";
        this.especialidadRequerida = "NO_ESPECIFICADA";
        this.nombreProfesional = "NO_ESPECIFICADO";
        this.especialidadProfesional = "NO_ESPECIFICADA";
    }

    /**
     * Construye una excepción detallando el paciente, el profesional y las especialidades en conflicto.
     *
     * @param nombrePaciente Nombre del paciente que requiere atención.
     * @param especialidadRequerida Especialidad clínica que necesita el paciente.
     * @param nombreProfesional Nombre del médico o enfermero incompatible.
     * @param especialidadProfesional Especialidad registrada del médico o enfermero.
     */
    public EspecialidadIncompatibleException(String nombrePaciente, String especialidadRequerida,
            String nombreProfesional, String especialidadProfesional) {
        super("Incompatibilidad de especialidad: El paciente " + nombrePaciente
                + " requiere [" + especialidadRequerida + "], pero " + nombreProfesional
                + " pertenece al área de [" + especialidadProfesional + "].");
        this.nombrePaciente = nombrePaciente;
        this.especialidadRequerida = especialidadRequerida;
        this.nombreProfesional = nombreProfesional;
        this.especialidadProfesional = especialidadProfesional;
    }

    /**
     * Obtiene el nombre del paciente involucrado.
     *
     * @return Nombre del paciente.
     */
    public String getNombrePaciente() {
        return this.nombrePaciente;
    }

    /**
     * Obtiene la especialidad clínica requerida por el paciente.
     *
     * @return Especialidad requerida.
     */
    public String getEspecialidadRequerida() {
        return this.especialidadRequerida;
    }

    /**
     * Obtiene el nombre del profesional médico o enfermero involucrado.
     *
     * @return Nombre del profesional.
     */
    public String getNombreProfesional() {
        return this.nombreProfesional;
    }

    /**
     * Obtiene la especialidad del profesional involucrado.
     *
     * @return Especialidad del médico o enfermero.
     */
    public String getEspecialidadProfesional() {
        return this.especialidadProfesional;
    }
}
