package hospital.modelo.archivos;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.simulacion.EstadoSimulacionException;

/**
 * Clase del Modelo responsable de almacenar en memoria, de manera independiente
 * a la interfaz gráfica, todos los acontecimientos registrados durante la simulación
 * del sistema hospitalario y de generar el archivo de texto (.txt) de bitácora.
 * <p>
 * Cumple con los requisitos de manejo de archivos y excepciones:
 * </p>
 * <ul>
 *   <li>Almacena los acontecimientos en el mismo orden en que fueron incorporados.</li>
 *   <li>Registra la fecha y hora de inicio y finalización de la simulación.</li>
 *   <li>Incluye un resumen completo de los pacientes atendidos al finalizar.</li>
 *   <li>Genera el archivo .txt únicamente cuando la simulación ha finalizado satisfactoriamente.</li>
 *   <li>Utiliza un nombre de archivo único por simulación (fecha, hora y folio de simulación).</li>
 *   <li>Garantiza el cierre adecuado del archivo mediante bloque {@code finally}.</li>
 * </ul>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class Bitacora {

    /** Capacidad inicial del arreglo dinámico de acontecimientos. */
    private static final int CAPACIDAD_INICIAL_EVENTOS = 128;

    /** Contador estático para distinguir bitácoras de diferentes simulaciones ejecutadas. */
    private static int contadorSimulaciones = 0;

    /** Nombre del hospital asociado a la bitácora. */
    private String nombreHospital;
    /** Identificador correlativo de la simulación actual. */
    private int numeroSimulacion;
    /** Fecha y hora de inicio de la simulación. */
    private String fechaHoraInicio;
    /** Fecha y hora de finalización de la simulación. */
    private String fechaHoraFinalizacion;
    /** Marca de tiempo compacta para conformar un nombre de archivo único. */
    private String marcaTiempoArchivo;
    /** Arreglo dinámico que conserva los acontecimientos en estricto orden de llegada. */
    private String[] acontecimientos;
    /** Cantidad actual de acontecimientos almacenados. */
    private int totalAcontecimientos;
    /** Arreglo con las líneas del resumen final de pacientes atendidos. */
    private String[] resumenPacientes;
    /** Cantidad de líneas en el resumen de pacientes atendidos. */
    private int totalResumenPacientes;
    /** Indica si la simulación asociada a esta bitácora se encuentra en ejecución. */
    private boolean simulacionEnEjecucion;
    /** Indica si la simulación concluyó satisfactoriamente y la bitácora puede exportarse. */
    private boolean simulacionFinalizada;
    /** Ruta del último archivo de bitácora generado. */
    private String ultimaRutaGenerada;

    /**
     * Construye una nueva instancia de bitácora para el hospital especificado.
     *
     * @param nombreHospital Nombre institucional del hospital.
     */
    public Bitacora(String nombreHospital) {
        this.nombreHospital = (nombreHospital == null || nombreHospital.trim().isEmpty())
                ? "Hospital Central Universitario" : nombreHospital.trim();
        this.acontecimientos = new String[CAPACIDAD_INICIAL_EVENTOS];
        this.totalAcontecimientos = 0;
        this.resumenPacientes = new String[0];
        this.totalResumenPacientes = 0;
        this.fechaHoraInicio = "NO_INICIADA";
        this.fechaHoraFinalizacion = "NO_FINALIZADA";
        this.marcaTiempoArchivo = "00000000_000000";
        this.simulacionEnEjecucion = false;
        this.simulacionFinalizada = false;
        this.numeroSimulacion = 0;
        this.ultimaRutaGenerada = "";
    }

    /**
     * Inicia un nuevo registro de bitácora limpiando los acontecimientos previos
     * y capturando la fecha y hora exacta de inicio de la simulación.
     * Demuestra el uso de Fully Qualified Names para {@code java.text.SimpleDateFormat} y {@code java.util.Date}.
     */
    public synchronized void iniciarBitacora() {
        contadorSimulaciones++;
        this.numeroSimulacion = contadorSimulaciones;
        this.acontecimientos = new String[CAPACIDAD_INICIAL_EVENTOS];
        this.totalAcontecimientos = 0;
        this.resumenPacientes = new String[0];
        this.totalResumenPacientes = 0;

        java.util.Date ahora = new java.util.Date();
        java.text.SimpleDateFormat formatoLegible = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        java.text.SimpleDateFormat formatoArchivo = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss");

        this.fechaHoraInicio = formatoLegible.format(ahora);
        this.marcaTiempoArchivo = formatoArchivo.format(ahora);
        this.fechaHoraFinalizacion = "EN_EJECUCION";
        this.simulacionEnEjecucion = true;
        this.simulacionFinalizada = false;
    }

    /**
     * Incorpora un nuevo acontecimiento a la bitácora de forma sincronizada,
     * anteponiendo la marca de hora {@code [HH:mm:ss]} y conservando el orden exacto de llegada.
     *
     * @param descripcion Mensaje del acontecimiento clínico o del sistema.
     * @return La línea formateada con hora tal como fue almacenada en la bitácora.
     */
    public synchronized String registrarAcontecimiento(String descripcion) {
        String textoLimpio = (descripcion == null) ? "" : descripcion.trim();
        java.text.SimpleDateFormat formatoHora = new java.text.SimpleDateFormat("HH:mm:ss");
        String lineaFormateada = "[" + formatoHora.format(new java.util.Date()) + "] " + textoLimpio;

        if (this.totalAcontecimientos == this.acontecimientos.length) {
            String[] nuevoArreglo = new String[this.acontecimientos.length * 2];
            for (int i = 0; i < this.acontecimientos.length; i++) {
                nuevoArreglo[i] = this.acontecimientos[i];
            }
            this.acontecimientos = nuevoArreglo;
        }

        this.acontecimientos[this.totalAcontecimientos] = lineaFormateada;
        this.totalAcontecimientos++;
        return lineaFormateada;
    }

    /**
     * Registra la finalización satisfactoria de la simulación, captura la fecha y hora
     * de término y construye el resumen de todos los pacientes atendidos.
     *
     * @param pacientes Arreglo de pacientes del sistema hospitalario.
     * @param noPacientes Número total de pacientes registrados.
     */
    public synchronized void finalizarBitacora(Paciente[] pacientes, int noPacientes) {
        java.text.SimpleDateFormat formatoLegible = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        this.fechaHoraFinalizacion = formatoLegible.format(new java.util.Date());
        this.simulacionEnEjecucion = false;
        this.simulacionFinalizada = true;

        if (pacientes != null && noPacientes > 0) {
            this.resumenPacientes = new String[noPacientes];
            this.totalResumenPacientes = 0;
            for (int i = 0; i < noPacientes && i < pacientes.length; i++) {
                Paciente p = pacientes[i];
                if (p != null) {
                    String detalle = (i + 1) + ". Paciente: " + p.getNombre()
                            + " | Especialidad: " + p.getEspecialidad()
                            + " | Condición: " + p.obtenerTipoCondicion()
                            + " | Tratamiento aplicado: " + p.getTratamiento()
                            + " | Estado final: " + p.getEstadoAtencion();
                    this.resumenPacientes[this.totalResumenPacientes] = detalle;
                    this.totalResumenPacientes++;
                }
            }
        }
    }

    /**
     * Marca la bitácora como incompleta o abortada cuando la simulación se interrumpe
     * o algún paciente no pudo concluir su proceso de atención, impidiendo la generación
     * del archivo .txt.
     */
    public synchronized void cancelarBitacoraIncompleta() {
        this.fechaHoraFinalizacion = "NO_FINALIZADA_INCOMPLETA";
        this.simulacionEnEjecucion = false;
        this.simulacionFinalizada = false;
    }

    /**
     * Genera el archivo físico de texto ({@code .txt}) con la bitácora completa de la simulación.
     * Verifica que la simulación haya finalizado satisfactoriamente antes de permitir la escritura
     * y garantiza el cierre de los flujos en el bloque {@code finally}.
     *
     * @param directorioBase Ruta del directorio donde se guardará el archivo (o null para usar {@code test/bitacoras}).
     * @return Ruta absoluta del archivo {@code .txt} generado.
     * @throws EstadoSimulacionException Si se intenta generar la bitácora cuando la simulación no ha finalizado.
     * @throws IOException Si ocurre un error durante la creación, escritura o cierre del archivo.
     */
    public synchronized String generarArchivoBitacora(String directorioBase)
            throws EstadoSimulacionException, IOException {
        if (this.simulacionEnEjecucion || !this.simulacionFinalizada) {
            throw new EstadoSimulacionException(
                    "No se puede generar la bitácora cuando la simulación no ha finalizado satisfactoriamente.");
        }

        File carpetaDestino = resolverDirectorioDestino(directorioBase);
        if (!carpetaDestino.exists()) {
            boolean creada = carpetaDestino.mkdirs();
            if (!creada && !carpetaDestino.exists()) {
                throw new IOException("No fue posible crear el directorio de bitácoras: "
                        + carpetaDestino.getAbsolutePath());
            }
        }

        String nombreArchivo = "bitacora_simulacion_" + this.marcaTiempoArchivo
                + "_sim" + this.numeroSimulacion + ".txt";
        File archivoBitacora = new File(carpetaDestino, nombreArchivo);

        OutputStreamWriter escritorArchivo = null;
        BufferedWriter escritorBuffer = null;

        try {
            escritorArchivo = new OutputStreamWriter(new FileOutputStream(archivoBitacora, false), "UTF-8");
            escritorBuffer = new BufferedWriter(escritorArchivo);

            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.write("          BITÁCORA DE SIMULACIÓN DE SISTEMA HOSPITALARIO AUTÓNOMO         ");
            escritorBuffer.newLine();
            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.write("Hospital:                         " + this.nombreHospital);
            escritorBuffer.newLine();
            escritorBuffer.write("Número de simulación:             " + this.numeroSimulacion);
            escritorBuffer.newLine();
            escritorBuffer.write("Fecha y hora de inicio:           " + this.fechaHoraInicio);
            escritorBuffer.newLine();
            escritorBuffer.write("Fecha y hora de finalización:     " + this.fechaHoraFinalizacion);
            escritorBuffer.newLine();
            escritorBuffer.write("Total de acontecimientos:         " + this.totalAcontecimientos);
            escritorBuffer.newLine();
            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.newLine();

            escritorBuffer.write("--- REGISTRO CRONOLÓGICO DE ACONTECIMIENTOS ---");
            escritorBuffer.newLine();
            for (int i = 0; i < this.totalAcontecimientos; i++) {
                escritorBuffer.write(this.acontecimientos[i]);
                escritorBuffer.newLine();
            }

            escritorBuffer.newLine();
            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.write("--- RESUMEN DE PACIENTES ATENDIDOS AL FINALIZAR LA SIMULACIÓN ("
                    + this.totalResumenPacientes + ") ---");
            escritorBuffer.newLine();
            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();

            for (int i = 0; i < this.totalResumenPacientes; i++) {
                escritorBuffer.write(this.resumenPacientes[i]);
                escritorBuffer.newLine();
            }

            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.write("Estado final de la simulación: FINALIZADA SATISFACTORIAMENTE");
            escritorBuffer.newLine();
            escritorBuffer.write("==========================================================================");
            escritorBuffer.newLine();
            escritorBuffer.flush();

            this.ultimaRutaGenerada = archivoBitacora.getAbsolutePath();
            return this.ultimaRutaGenerada;
        } catch (IOException e) {
            throw new IOException("Error durante la creación y escritura del archivo de bitácora: "
                    + e.getMessage(), e);
        } finally {
            if (escritorBuffer != null) {
                try {
                    escritorBuffer.close();
                } catch (IOException cierreError) {
                    System.err.println("Error al cerrar BufferedWriter de la bitácora: "
                            + cierreError.getMessage());
                }
            }
            if (escritorArchivo != null) {
                try {
                    escritorArchivo.close();
                } catch (IOException cierreArchivoError) {
                    System.err.println("Error al cerrar OutputStreamWriter de la bitácora: "
                            + cierreArchivoError.getMessage());
                }
            }
        }
    }

    /**
     * Resuelve el directorio donde deben almacenarse las bitácoras generadas.
     * Si no se especifica una ruta personalizada, ubica la carpeta {@code test/bitacoras}.
     *
     * @param directorioBase Ruta opcional indicada por el llamador.
     * @return Objeto {@link File} que apunta al directorio destino.
     */
    private File resolverDirectorioDestino(String directorioBase) {
        if (directorioBase != null && !directorioBase.trim().isEmpty()) {
            return new File(directorioBase.trim());
        }
        File enRaizModulo = new File("test/bitacoras");
        if (enRaizModulo.exists() || new File("test").exists()) {
            return enRaizModulo;
        }
        File desdeSrc = new File("../test/bitacoras");
        if (desdeSrc.exists() || new File("../test").exists()) {
            return desdeSrc;
        }
        return enRaizModulo;
    }

    /**
     * Obtiene una copia del arreglo de acontecimientos registrados hasta el momento.
     *
     * @return Arreglo de cadenas con los acontecimientos en orden cronológico.
     */
    public synchronized String[] getAcontecimientos() {
        String[] copia = new String[this.totalAcontecimientos];
        for (int i = 0; i < this.totalAcontecimientos; i++) {
            copia[i] = this.acontecimientos[i];
        }
        return copia;
    }

    /**
     * Obtiene el número total de acontecimientos registrados en la bitácora.
     *
     * @return Cantidad de acontecimientos.
     */
    public synchronized int getTotalAcontecimientos() {
        return this.totalAcontecimientos;
    }

    /**
     * Obtiene la fecha y hora de inicio de la simulación registrada.
     *
     * @return Cadena con fecha y hora de inicio.
     */
    public synchronized String getFechaHoraInicio() {
        return this.fechaHoraInicio;
    }

    /**
     * Obtiene la fecha y hora de finalización de la simulación registrada.
     *
     * @return Cadena con fecha y hora de término.
     */
    public synchronized String getFechaHoraFinalizacion() {
        return this.fechaHoraFinalizacion;
    }

    /**
     * Indica si la simulación asociada ya finalizó satisfactoriamente.
     *
     * @return true si finalizó satisfactoriamente, false en caso contrario.
     */
    public synchronized boolean isSimulacionFinalizada() {
        return this.simulacionFinalizada;
    }

    /**
     * Obtiene la ruta absoluta del último archivo de bitácora generado.
     *
     * @return Ruta del archivo .txt generado.
     */
    public synchronized String getUltimaRutaGenerada() {
        return this.ultimaRutaGenerada;
    }
}
