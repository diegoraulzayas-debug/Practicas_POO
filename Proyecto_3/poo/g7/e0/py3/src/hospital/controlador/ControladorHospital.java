package hospital.controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import hospital.modelo.simulacion.EstadoSimulacionException;
import hospital.modelo.simulacion.ObservadorSimulacion;
import hospital.modelo.simulacion.SimulacionHospitalaria;
import hospital.vista.VentanaHospital;

/**
 * Componente Controlador dentro del patrón de diseño Modelo-Vista-Controlador (MVC).
 * <p>
 * Es responsable de atender las acciones realizadas por el usuario en la Vista
 * ({@link VentanaHospital}), coordinar las operaciones del Modelo
 * ({@link SimulacionHospitalaria}) y actualizar de forma segura los elementos
 * gráficos de la Vista en el hilo de despacho de eventos de Swing.
 * </p>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class ControladorHospital implements ObservadorSimulacion {

    /** Referencia al motor de simulación concurrente del hospital (Modelo). */
    private final SimulacionHospitalaria modeloSimulacion;
    /** Referencia a la ventana principal de la interfaz gráfica (Vista). */
    private final VentanaHospital vista;

    /**
     * Construye el controlador del sistema hospitalario vinculando el Modelo con la Vista
     * y registrando los escuchadores de eventos de los botones.
     *
     * @param modeloSimulacion Instancia de {@link SimulacionHospitalaria} (Modelo).
     * @param vista Instancia de {@link VentanaHospital} (Vista).
     */
    public ControladorHospital(SimulacionHospitalaria modeloSimulacion, VentanaHospital vista) {
        this.modeloSimulacion = modeloSimulacion;
        this.vista = vista;

        if (this.modeloSimulacion != null) {
            this.modeloSimulacion.setObservador(this);
        }

        if (this.vista != null) {
            // Estado inicial requerido por el PDF:
            // Botón "Iniciar simulación" habilitado y botón "Generar bitácora" deshabilitado.
            this.vista.configurarEstadoBotones(true, false);

            this.vista.setAccionIniciarSimulacion(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    manejarInicioSimulacion();
                }
            });

            this.vista.setAccionGenerarBitacora(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    manejarGeneracionBitacora();
                }
            });
        }
    }

    /**
     * Atiende la acción del botón "Iniciar simulación".
     * Deshabilita ambos botones durante la ejecución, limpia el área de texto
     * e invoca el inicio de la simulación concurrente en el Modelo manejando
     * cualquier {@link EstadoSimulacionException}.
     */
    public void manejarInicioSimulacion() {
        if (this.modeloSimulacion == null || this.vista == null) {
            return;
        }

        try {
            // Restricción GUI: Durante la ejecución de la simulación, ambos botones deberán permanecer deshabilitados.
            this.vista.limpiarAreaAcontecimientos();
            this.vista.configurarEstadoBotones(false, false);
            this.vista.actualizarEstadoYProgreso(
                    "Estado: Simulación en ejecución",
                    0,
                    this.modeloSimulacion.getSistema().getNoPacientes()
            );

            this.modeloSimulacion.iniciarSimulacion();
        } catch (EstadoSimulacionException e) {
            this.vista.mostrarError(e.getMessage(), "Simulación en Ejecución");
        } catch (Exception e) {
            this.vista.mostrarError(
                    "Error inesperado al iniciar la simulación: " + e.getMessage(),
                    "Error de Simulación"
            );
            this.vista.configurarEstadoBotones(true, false);
        } finally {
            // Bloque finally que deja constancia en consola de la atención de la solicitud de inicio
            System.out.println("[ControladorHospital] Solicitud de inicio de simulación procesada.");
        }
    }

    /**
     * Atiende la acción del botón "Generar bitácora".
     * Solicita al Modelo la creación y escritura del archivo {@code .txt} de la bitácora,
     * notificando al usuario el resultado de la operación o mostrando el mensaje de error
     * correspondiente en caso de excepción.
     */
    public void manejarGeneracionBitacora() {
        if (this.modeloSimulacion == null || this.vista == null) {
            return;
        }

        String rutaGenerada = null;
        try {
            rutaGenerada = this.modeloSimulacion.generarBitacora(null);
            this.vista.agregarAcontecimiento("[SISTEMA] Bitácora generada exitosamente en: " + rutaGenerada);
            this.vista.mostrarNotificacion(
                    "La bitácora de la simulación se generó satisfactoriamente.\nArchivo: " + rutaGenerada,
                    "Bitácora Generada"
            );
        } catch (EstadoSimulacionException e) {
            this.vista.mostrarError(e.getMessage(), "Simulación No Finalizada");
        } catch (IOException e) {
            this.vista.mostrarError(
                    "Error al crear o escribir el archivo de bitácora:\n" + e.getMessage(),
                    "Error de Archivo"
            );
        } finally {
            System.out.println("[ControladorHospital] Operación de generación de bitácora finalizada. Ruta: "
                    + (rutaGenerada != null ? rutaGenerada : "NO_GENERADA"));
        }
    }

    /**
     * Recibe del Modelo un nuevo acontecimiento de la simulación y actualiza el área
     * de texto de la Vista de manera segura en el hilo de eventos de Swing.
     * Demuestra el uso explícito de Fully Qualified Name para {@code javax.swing.SwingUtilities}.
     *
     * @param acontecimientoFormateado Línea del acontecimiento con hora.
     */
    @Override
    public void alRegistrarAcontecimiento(final String acontecimientoFormateado) {
        if (this.vista == null) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.agregarAcontecimiento(acontecimientoFormateado);
            }
        });
    }

    /**
     * Recibe del Modelo una actualización en el conteo de pacientes atendidos y actualiza
     * los indicadores de estado de la Vista.
     *
     * @param pacientesAtendidos Cantidad de pacientes que ya finalizaron su atención.
     * @param totalPacientes Total de pacientes en la simulación.
     * @param estadoTexto Texto descriptivo del estado actual.
     */
    @Override
    public void alActualizarProgreso(final int pacientesAtendidos, final int totalPacientes,
            final String estadoTexto) {
        if (this.vista == null) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarEstadoYProgreso(estadoTexto, pacientesAtendidos, totalPacientes);
            }
        });
    }

    /**
     * Recibe del Modelo la notificación de finalización satisfactoria de la simulación
     * y habilita el botón "Generar bitácora" en la Vista.
     *
     * @param pacientesAtendidos Total de pacientes atendidos al concluir.
     * @param totalPacientes Total de pacientes registrados.
     */
    @Override
    public void alFinalizarSimulacion(final int pacientesAtendidos, final int totalPacientes) {
        if (this.vista == null) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarEstadoYProgreso("Estado: Simulación finalizada",
                        pacientesAtendidos, totalPacientes);
                // Restricción GUI: Una vez finalizada satisfactoriamente la simulación, se habilita Generar bitácora.
                vista.configurarEstadoBotones(false, true);
            }
        });
    }

    /**
     * Recibe del Modelo una notificación de error o interrupción de hilo y la presenta en la Vista.
     *
     * @param mensajeError Descripción del error ocurrido.
     */
    @Override
    public void alOcurrirError(final String mensajeError) {
        if (this.vista == null) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                vista.actualizarEstadoYProgreso("Estado: Error en simulación",
                        modeloSimulacion.getPacientesAtendidosCompletos(),
                        modeloSimulacion.getSistema().getNoPacientes());
                vista.configurarEstadoBotones(true, false);
                vista.mostrarError(mensajeError, "Error durante la Simulación");
            }
        });
    }

    /**
     * Obtiene la instancia del modelo de simulación gestionado por este controlador.
     *
     * @return Instancia de {@link SimulacionHospitalaria}.
     */
    public SimulacionHospitalaria getModeloSimulacion() {
        return this.modeloSimulacion;
    }

    /**
     * Obtiene la instancia de la vista gestionada por este controlador.
     *
     * @return Instancia de {@link VentanaHospital}.
     */
    public VentanaHospital getVista() {
        return this.vista;
    }
}
