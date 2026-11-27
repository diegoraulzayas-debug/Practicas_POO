package hospital.modelo.simulacion;

/**
 * Interfaz del Modelo que define el contrato de notificación de eventos de la simulación
 * hacia el Controlador dentro del patrón de diseño Modelo-Vista-Controlador (MVC).
 * <p>
 * Garantiza que el Modelo ({@link SimulacionHospitalaria}) no dependa en absoluto
 * de componentes de Java Swing ni de la Vista.
 * </p>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public interface ObservadorSimulacion {

    /**
     * Se invoca cuando se registra un nuevo acontecimiento durante la simulación.
     *
     * @param acontecimientoFormateado Línea del acontecimiento con marca de tiempo.
     */
    void alRegistrarAcontecimiento(String acontecimientoFormateado);

    /**
     * Se invoca cuando cambia el progreso de pacientes completamente atendidos.
     *
     * @param pacientesAtendidos Número de pacientes que ya concluyeron su atención.
     * @param totalPacientes Total de pacientes contemplados en la simulación.
     * @param estadoTexto Descripción actual del estado de la simulación.
     */
    void alActualizarProgreso(int pacientesAtendidos, int totalPacientes, String estadoTexto);

    /**
     * Se invoca cuando la simulación concurrente ha concluido satisfactoriamente
     * la atención de todos los pacientes y no quedan actividades pendientes.
     *
     * @param pacientesAtendidos Total de pacientes atendidos.
     * @param totalPacientes Total de pacientes registrados.
     */
    void alFinalizarSimulacion(int pacientesAtendidos, int totalPacientes);

    /**
     * Se invoca cuando ocurre una excepción o interrupción controlada durante la simulación.
     *
     * @param mensajeError Descripción clara de la situación que originó la excepción.
     */
    void alOcurrirError(String mensajeError);
}
