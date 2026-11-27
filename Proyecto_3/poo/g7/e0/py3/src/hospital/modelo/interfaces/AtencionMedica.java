package hospital.modelo.interfaces;

import hospital.modelo.pacientes.Paciente;

/**
 * Interfaz que define las operaciones fundamentales de atención médica
 * que debe brindar cualquier profesional clínico (Médicos y Enfermeros).
 * Forma parte del componente Modelo dentro de la arquitectura MVC.
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public interface AtencionMedica {

    /**
     * Proporciona atención o consulta inicial al paciente.
     *
     * @param paciente Paciente que recibe la atención.
     */
    void darConsulta(Paciente paciente);

    /**
     * Administra o prescribe el tratamiento correspondiente al paciente.
     *
     * @param paciente Paciente receptor del tratamiento.
     */
    void darTratamiento(Paciente paciente);

    /**
     * Administra o prescribe el tratamiento con una indicación médica específica.
     *
     * @param paciente Paciente receptor del tratamiento.
     * @param indicacion Indicación detallada o medicamento recetado.
     */
    void darTratamiento(Paciente paciente, String indicacion);
}
