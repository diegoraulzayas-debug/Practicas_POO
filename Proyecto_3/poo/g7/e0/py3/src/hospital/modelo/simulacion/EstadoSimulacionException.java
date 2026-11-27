package hospital.modelo.simulacion;

/**
 * Excepción propia del sistema hospitalario que controla operaciones inválidas
 * respecto al ciclo de vida y estado de ejecución de la simulación concurrente.
 * <p>
 * Justificación: Permite detectar y controlar situaciones como intentar iniciar
 * una simulación cuando ya existe una en ejecución, o intentar generar el archivo
 * de bitácora cuando la simulación aún no ha finalizado satisfactoriamente.
 * </p>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class EstadoSimulacionException extends Exception {

    /** Identificador de versión para serialización de la excepción. */
    private static final long serialVersionUID = 1L;

    /**
     * Construye una nueva excepción de estado de simulación con el mensaje especificado.
     *
     * @param mensaje Descripción clara de la operación inválida respecto al estado actual.
     */
    public EstadoSimulacionException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye una nueva excepción de estado de simulación encadenando la causa original.
     *
     * @param mensaje Descripción de la situación que originó la excepción.
     * @param causa Excepción subyacente que provocó el error.
     */
    public EstadoSimulacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
