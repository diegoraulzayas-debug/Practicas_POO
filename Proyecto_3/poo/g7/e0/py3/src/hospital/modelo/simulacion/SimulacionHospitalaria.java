package hospital.modelo.simulacion;

import java.io.IOException;
import hospital.modelo.archivos.Bitacora;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.personal.Enfermero;
import hospital.modelo.personal.JefeEnfermeria;
import hospital.modelo.personal.Medico;
import hospital.modelo.sistema.EspecialidadIncompatibleException;
import hospital.modelo.sistema.LimitePacientesExcedidoException;
import hospital.modelo.sistema.Sistema;

/**
 * Motor de simulación concurrente del sistema hospitalario autónomo (Componente Modelo en MVC).
 * <p>
 * Coordina la ejecución de consultas médicas y tratamientos de enfermería mediante hilos
 * ({@link Thread} y {@link Runnable}), aplicando mecanismos de sincronización ({@code synchronized},
 * {@code wait()}, {@code notifyAll()} y {@code join()}) para garantizar que:
 * </p>
 * <ul>
 *   <li>Diferentes médicos realicen consultas de manera concurrente (máximo 1 consulta activa por médico, hasta 10 pacientes asignados).</li>
 *   <li>Los enfermeros realicen tratamientos de manera concurrente respetando la especialidad y el límite de hasta 3 pacientes simultáneos.</li>
 *   <li>Un paciente finalice su consulta antes de comenzar su tratamiento y jamás esté simultáneamente en consulta y tratamiento.</li>
 *   <li>El Jefe de Enfermería realice las actividades de supervisión y coordinación establecidas en la segunda etapa.</li>
 *   <li>La simulación finalice únicamente cuando todos los pacientes hayan concluido su atención y no existan actividades pendientes.</li>
 *   <li>La ejecución de la simulación ocurra en hilos separados sin bloquear la interfaz gráfica.</li>
 * </ul>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class SimulacionHospitalaria {

    /** Duración base en milisegundos para simular una consulta médica. */
    private static final int TIEMPO_BASE_CONSULTA_MS = 450;

    /** Duración base en milisegundos para simular un tratamiento de enfermería. */
    private static final int TIEMPO_BASE_TRATAMIENTO_MS = 550;

    /** Referencia al sistema hospitalario central (Modelo). */
    private final Sistema sistema;
    /** Referencia al gestor de la bitácora de acontecimientos (Modelo). */
    private final Bitacora bitacora;
    /** Objeto monitor para sincronizar la asignación y liberación de enfermeros en tratamientos concurrentes. */
    private final Object monitorEnfermeria;
    /** Objeto monitor para sincronizar el registro de hilos de tratamiento y el conteo de pacientes atendidos. */
    private final Object monitorProgreso;

    /** Observador (Controlador) que recibe las notificaciones de avance sin acoplar el Modelo a Swing. */
    private ObservadorSimulacion observador;
    /** Bandera que indica si hay una simulación actualmente en ejecución. */
    private boolean enEjecucion;
    /** Bandera que indica si la simulación concluyó satisfactoriamente. */
    private boolean finalizadaSatisfactoriamente;
    /** Contador sincronizado de pacientes que han concluido todo su proceso de atención. */
    private int pacientesAtendidosCompletos;
    /** Contador sincronizado de actividades de consulta o tratamiento activas. */
    private int actividadesPendientes;
    /** Arreglo dinámico que almacena las referencias a todos los hilos de tratamiento lanzados. */
    private Thread[] hilosTratamiento;
    /** Contador de hilos de tratamiento registrados en la simulación actual. */
    private int totalHilosTratamiento;
    /** Referencia al hilo coordinador principal de la simulación. */
    private Thread hiloCoordinador;
    /** Bandera que registra si ocurrió una interrupción, excepción o paciente sin atender. */
    private boolean errorDuranteSimulacion;
    /** Mensaje descriptivo de la causa por la que la simulación no concluyó satisfactoriamente. */
    private String mensajeErrorSimulacion;

    /**
     * Construye el gestor de simulación hospitalaria asociando el sistema y la bitácora.
     *
     * @param sistema Instancia del sistema hospitalario con médicos, enfermeros y pacientes.
     * @param bitacora Instancia de la bitácora donde se almacenan los acontecimientos.
     */
    public SimulacionHospitalaria(Sistema sistema, Bitacora bitacora) {
        this.sistema = (sistema != null) ? sistema : new Sistema();
        this.bitacora = (bitacora != null) ? bitacora : new Bitacora(this.sistema.getNombreHospital());
        this.monitorEnfermeria = new Object();
        this.monitorProgreso = new Object();
        this.enEjecucion = false;
        this.finalizadaSatisfactoriamente = false;
        this.pacientesAtendidosCompletos = 0;
        this.actividadesPendientes = 0;
        this.hilosTratamiento = new Thread[32];
        this.totalHilosTratamiento = 0;
        this.errorDuranteSimulacion = false;
        this.mensajeErrorSimulacion = null;
    }

    /**
     * Registra el observador (Controlador) que recibirá los eventos generados por la simulación.
     *
     * @param observador Implementación de {@link ObservadorSimulacion}.
     */
    public synchronized void setObservador(ObservadorSimulacion observador) {
        this.observador = observador;
    }

    /**
     * Indica si la simulación se encuentra actualmente en ejecución.
     *
     * @return true si hay una simulación activa, false en caso contrario.
     */
    public synchronized boolean isEnEjecucion() {
        return this.enEjecucion;
    }

    /**
     * Indica si la simulación ha finalizado satisfactoriamente.
     *
     * @return true si concluyó satisfactoriamente, false en caso contrario.
     */
    public synchronized boolean isFinalizadaSatisfactoriamente() {
        return this.finalizadaSatisfactoriamente;
    }

    /**
     * Obtiene el número de pacientes que han concluido todo su proceso de atención.
     *
     * @return Cantidad de pacientes completamente atendidos.
     */
    public int getPacientesAtendidosCompletos() {
        synchronized (this.monitorProgreso) {
            return this.pacientesAtendidosCompletos;
        }
    }

    /**
     * Obtiene la instancia del sistema hospitalario gestionado.
     *
     * @return Instancia de {@link Sistema}.
     */
    public Sistema getSistema() {
        return this.sistema;
    }

    /**
     * Obtiene la instancia de la bitácora asociada a la simulación.
     *
     * @return Instancia de {@link Bitacora}.
     */
    public Bitacora getBitacora() {
        return this.bitacora;
    }

    /**
     * Inicia la simulación concurrente del sistema hospitalario en un hilo coordinador independiente
     * para no bloquear la interfaz gráfica de usuario.
     *
     * @throws EstadoSimulacionException Si se intenta iniciar una simulación cuando ya existe una en ejecución.
     */
    public synchronized void iniciarSimulacion() throws EstadoSimulacionException {
        if (this.enEjecucion) {
            throw new EstadoSimulacionException(
                    "No es posible iniciar la simulación: ya existe una simulación en ejecución.");
        }

        this.enEjecucion = true;
        this.finalizadaSatisfactoriamente = false;
        synchronized (this.monitorProgreso) {
            this.pacientesAtendidosCompletos = 0;
            this.actividadesPendientes = 0;
            this.hilosTratamiento = new Thread[32];
            this.totalHilosTratamiento = 0;
            this.errorDuranteSimulacion = false;
            this.mensajeErrorSimulacion = null;
        }

        this.hiloCoordinador = new Thread(new TareaCoordinadoraSimulacion(), "Hilo-Coordinador-Hospital");
        this.hiloCoordinador.start();
    }

    /**
     * Espera a que el hilo coordinador de la simulación concluya su ejecución.
     * Útil para pruebas automatizadas o sincronización externa.
     *
     * @throws InterruptedException Si el hilo que espera es interrumpido.
     */
    public void esperarFinalizacion() throws InterruptedException {
        Thread coordinadorActual;
        synchronized (this) {
            coordinadorActual = this.hiloCoordinador;
        }
        if (coordinadorActual != null) {
            coordinadorActual.join();
        }
    }

    /**
     * Solicita la generación del archivo de texto ({@code .txt}) de la bitácora de la simulación.
     *
     * @param directorioDestino Directorio opcional donde guardar el archivo (o null para usar {@code test/bitacoras}).
     * @return Ruta absoluta del archivo de bitácora generado.
     * @throws EstadoSimulacionException Si la simulación aún se encuentra en ejecución o no ha finalizado satisfactoriamente.
     * @throws IOException Si ocurre un error de entrada/salida durante la creación o escritura del archivo.
     */
    public synchronized String generarBitacora(String directorioDestino)
            throws EstadoSimulacionException, IOException {
        if (this.enEjecucion || !this.finalizadaSatisfactoriamente) {
            throw new EstadoSimulacionException(
                    "No es posible generar la bitácora porque la simulación aún no ha finalizado.");
        }
        return this.bitacora.generarArchivoBitacora(directorioDestino);
    }

    /**
     * Registra un acontecimiento en la bitácora del Modelo y lo notifica al Controlador.
     *
     * @param mensaje Descripción del acontecimiento.
     */
    private void registrarYNotificarEvento(String mensaje) {
        String linea = this.bitacora.registrarAcontecimiento(mensaje);
        ObservadorSimulacion obs;
        synchronized (this) {
            obs = this.observador;
        }
        if (obs != null) {
            obs.alRegistrarAcontecimiento(linea);
        }
    }

    /**
     * Notifica al Controlador una actualización en el estado o progreso de pacientes atendidos.
     *
     * @param estadoTexto Texto descriptivo del estado actual.
     */
    private void notificarProgreso(String estadoTexto) {
        int atendidos;
        synchronized (this.monitorProgreso) {
            atendidos = this.pacientesAtendidosCompletos;
        }
        int total = this.sistema.getNoPacientes();
        ObservadorSimulacion obs;
        synchronized (this) {
            obs = this.observador;
        }
        if (obs != null) {
            obs.alActualizarProgreso(atendidos, total, estadoTexto);
        }
    }

    /**
     * Notifica un mensaje de error o excepción controlada al observador.
     *
     * @param mensajeError Descripción de la excepción ocurrida.
     */
    private void notificarError(String mensajeError) {
        ObservadorSimulacion obs;
        synchronized (this) {
            obs = this.observador;
        }
        if (obs != null) {
            obs.alOcurrirError(mensajeError);
        }
    }

    /**
     * Registra de manera sincronizada que ocurrió un error, interrupción o falta de personal
     * que impide que la simulación concluya satisfactoriamente.
     *
     * @param detalle Descripción de la causa del fallo.
     */
    private void registrarErrorSimulacion(String detalle) {
        synchronized (this.monitorProgreso) {
            this.errorDuranteSimulacion = true;
            if (this.mensajeErrorSimulacion == null && detalle != null) {
                this.mensajeErrorSimulacion = detalle;
            }
            this.monitorProgreso.notifyAll();
        }
    }

    /**
     * Indica si se ha registrado algún error o interrupción durante la simulación.
     *
     * @return true si ocurrió un error o interrupción, false en caso contrario.
     */
    private boolean esSimulacionConError() {
        synchronized (this.monitorProgreso) {
            return this.errorDuranteSimulacion;
        }
    }

    /**
     * Verifica rigurosamente que todos los pacientes registrados en el sistema hayan concluido
     * su proceso completo de atención (consulta y, en su caso, tratamiento) y que ninguno
     * permanezca en consulta, tratamiento o espera.
     *
     * @param totalPacientes Total de pacientes registrados al iniciar la simulación.
     * @return true únicamente si todos los pacientes finalizaron su atención, false en caso contrario.
     */
    private boolean verificarTodosPacientesAtendidos(int totalPacientes) {
        if (getPacientesAtendidosCompletos() < totalPacientes) {
            return false;
        }
        Paciente[] pacientes = this.sistema.getPacientes();
        for (int i = 0; i < totalPacientes; i++) {
            Paciente p = pacientes[i];
            if (p == null) {
                return false;
            }
            if (!p.isConsultaFinalizada() || !p.isAtencionFinalizada()
                    || p.isEstaEnConsulta() || p.isEstaEnTratamiento()) {
                return false;
            }
            if (p.isRequiereTratamiento() && !p.isTratamientoFinalizado()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Incrementa de manera sincronizada el contador de actividades concurrentes pendientes.
     */
    private void incrementarActividadesPendientes() {
        synchronized (this.monitorProgreso) {
            this.actividadesPendientes++;
        }
    }

    /**
     * Decrementa de manera sincronizada el contador de actividades concurrentes pendientes.
     */
    private void decrementarActividadesPendientes() {
        synchronized (this.monitorProgreso) {
            if (this.actividadesPendientes > 0) {
                this.actividadesPendientes--;
            }
            this.monitorProgreso.notifyAll();
        }
    }

    /**
     * Registra de manera sincronizada que un paciente ha concluido satisfactoriamente
     * todo su proceso de atención hospitalaria.
     *
     * @param paciente Paciente cuya atención finalizó.
     */
    private void marcarPacienteConcluido(Paciente paciente) {
        synchronized (this.monitorProgreso) {
            this.pacientesAtendidosCompletos++;
            this.monitorProgreso.notifyAll();
        }
        registrarYNotificarEvento(paciente.getNombre() + " finaliza su atención.");
        notificarProgreso("Estado: Simulación en ejecución");
    }

    /**
     * Registra y lanza un nuevo hilo de tratamiento de enfermería para un paciente
     * que ya finalizó su consulta médica y requiere tratamiento.
     *
     * @param paciente Paciente listo para recibir tratamiento de enfermería.
     * @param indiceOrden Índice para escalonar ligeramente la duración simulada.
     */
    private void lanzarHiloTratamiento(Paciente paciente, int indiceOrden) {
        incrementarActividadesPendientes();
        Thread hiloTratamiento = new Thread(
                new TareaTratamientoEnfermero(paciente, indiceOrden),
                "Hilo-Tratamiento-" + paciente.getNombre()
        );
        synchronized (this.monitorProgreso) {
            if (this.totalHilosTratamiento == this.hilosTratamiento.length) {
                Thread[] nuevo = new Thread[this.hilosTratamiento.length * 2];
                for (int i = 0; i < this.hilosTratamiento.length; i++) {
                    nuevo[i] = this.hilosTratamiento[i];
                }
                this.hilosTratamiento = nuevo;
            }
            this.hilosTratamiento[this.totalHilosTratamiento] = hiloTratamiento;
            this.totalHilosTratamiento++;
        }
        hiloTratamiento.start();
    }

    /**
     * Selecciona y reserva de forma sincronizada un enfermero compatible con la especialidad
     * del paciente que no haya superado el límite de 3 pacientes simultáneos.
     * Si todos los enfermeros compatibles están atendiendo a 3 pacientes en ese instante,
     * el hilo espera de forma sincronizada hasta que se libere un lugar.
     *
     * @param paciente Paciente que requiere tratamiento.
     * @return Instancia de {@link Enfermero} asignada al tratamiento del paciente.
     * @throws InterruptedException Si el hilo es interrumpido mientras espera disponibilidad.
     * @throws EspecialidadIncompatibleException Si no existe ningún enfermero compatible en el hospital.
     */
    private Enfermero adquirirEnfermeroDisponible(Paciente paciente)
            throws InterruptedException, EspecialidadIncompatibleException {
        synchronized (this.monitorEnfermeria) {
            while (true) {
                Enfermero candidato = null;
                boolean existeCompatible = false;
                int totalEnfermeros = this.sistema.getNoEnfermeros();
                Enfermero[] enfermeros = this.sistema.getEnfermeros();

                for (int i = 0; i < totalEnfermeros; i++) {
                    Enfermero enf = enfermeros[i];
                    if (enf != null && enf.puedeAtender(paciente)) {
                        existeCompatible = true;
                        break;
                    }
                }

                if (!existeCompatible) {
                    throw new EspecialidadIncompatibleException(
                            "No existe personal de enfermería compatible en el hospital para la especialidad ["
                            + paciente.getEspecialidad() + "] del paciente " + paciente.getNombre() + ".");
                }

                // Primero buscamos un enfermero cuya especialidad coincida exactamente y tenga cupo simultáneo (< 3)
                for (int i = 0; i < totalEnfermeros; i++) {
                    Enfermero enf = enfermeros[i];
                    if (enf != null
                            && enf.getEspecialidad().equalsIgnoreCase(paciente.getEspecialidad())
                            && enf.getPacientesEnTratamientoSimultaneo() < Enfermero.MAX_PACIENTES
                            && enf.getNoPacientes() < Enfermero.MAX_PACIENTES) {
                        if (candidato == null
                                || enf.getPacientesEnTratamientoSimultaneo() < candidato.getPacientesEnTratamientoSimultaneo()) {
                            candidato = enf;
                        }
                    }
                }

                // Si no hay especialista con coincidencia exacta disponible, evaluamos polimórficamente (ej. JefeEnfermeria)
                if (candidato == null) {
                    for (int i = 0; i < totalEnfermeros; i++) {
                        Enfermero enf = enfermeros[i];
                        if (enf != null
                                && enf.puedeAtender(paciente)
                                && enf.getPacientesEnTratamientoSimultaneo() < Enfermero.MAX_PACIENTES
                                && enf.getNoPacientes() < Enfermero.MAX_PACIENTES) {
                            candidato = enf;
                            break;
                        }
                    }
                }

                if (candidato != null) {
                    try {
                        candidato.iniciarTratamientoSimultaneo(paciente);
                        return candidato;
                    } catch (EspecialidadIncompatibleException e) {
                        registrarYNotificarEvento("Aviso de especialidad en enfermería: " + e.getMessage());
                    } catch (LimitePacientesExcedidoException e) {
                        // Si alcanzó el límite estricto de 3 simultáneos, espera liberación o prueba otro enfermero
                    }
                }

                this.monitorEnfermeria.wait(100);
            }
        }
    }

    /**
     * Libera de forma sincronizada el turno de atención simultánea de un enfermero
     * y notifica a los hilos de tratamiento en espera.
     *
     * @param enfermero Enfermero que concluyó el tratamiento.
     * @param paciente Paciente atendido.
     */
    private void liberarEnfermero(Enfermero enfermero, Paciente paciente) {
        synchronized (this.monitorEnfermeria) {
            if (enfermero != null) {
                enfermero.finalizarTratamientoSimultaneo(paciente);
            }
            this.monitorEnfermeria.notifyAll();
        }
    }

    /**
     * Formatea el nombre legible del área médica para los mensajes de la bitácora.
     *
     * @param especialidad Clave de especialidad en mayúsculas.
     * @return Nombre legible del área clínica.
     */
    private String formatearAreaEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.equalsIgnoreCase("GENERAL")) {
            return "Medicina General";
        }
        if (especialidad.equalsIgnoreCase("CARDIOLOGIA")) {
            return "Cardiología";
        }
        if (especialidad.equalsIgnoreCase("PEDIATRIA")) {
            return "Pediatría";
        }
        return especialidad;
    }

    /**
     * Tarea ejecutada por el hilo coordinador principal de la simulación.
     * Realiza la asignación de pacientes, inicia los hilos concurrentes de los médicos,
     * espera la finalización de todas las consultas y tratamientos, ejecuta la supervisión
     * del Jefe de Enfermería y cierra formalmente la bitácora.
     */
    private class TareaCoordinadoraSimulacion implements Runnable {

        /**
         * Construye la tarea coordinadora de la simulación.
         */
        public TareaCoordinadoraSimulacion() {
        }

        @Override
        public void run() {
            try {
                sistema.prepararNuevaSimulacion();
                bitacora.iniciarBitacora();

                notificarProgreso("Estado: Simulación en ejecución");
                registrarYNotificarEvento("Iniciando simulación hospitalaria...");
                registrarYNotificarEvento(sistema.getNoMedicos() + " médicos registrados.");
                registrarYNotificarEvento(sistema.getNoEnfermeros() + " enfermeros registrados.");
                registrarYNotificarEvento(sistema.getNoPacientes() + " pacientes registrados.");

                // Asignación inicial de pacientes a médicos según especialidad y límite de 10 pacientes
                int totalPacientes = sistema.getNoPacientes();
                Paciente[] pacientes = sistema.getPacientes();
                for (int i = 0; i < totalPacientes; i++) {
                    Paciente pac = pacientes[i];
                    if (pac != null) {
                        Medico medicoAsignado = sistema.asignarPacienteAutomatico(pac);
                        if (medicoAsignado != null) {
                            registrarYNotificarEvento("Paciente " + pac.getNombre()
                                    + " asignado a " + formatearAreaEspecialidad(pac.getEspecialidad())
                                    + " (Médico " + medicoAsignado.getNombre() + ").");
                        } else {
                            String msgSinMedico = "No se encontró médico disponible para "
                                    + pac.getNombre() + " [" + pac.getEspecialidad() + "].";
                            registrarYNotificarEvento(msgSinMedico);
                            registrarErrorSimulacion(msgSinMedico);
                        }
                    }
                }

                // Actividad de coordinación inicial del Jefe de Enfermería (requisito Etapa 2 y Etapa 3)
                JefeEnfermeria jefe = sistema.obtenerJefeEnfermeria();
                if (jefe != null) {
                    registrarYNotificarEvento("Jefe de Enfermería " + jefe.getNombre()
                            + " inicia supervisión de guardia en Piso " + jefe.getPisoAsignado()
                            + " (Turno " + jefe.getTurnoSupervision() + ").");
                }

                // Crear e iniciar un hilo concurrente por cada médico con pacientes asignados
                int totalMedicos = sistema.getNoMedicos();
                Medico[] medicos = sistema.getMedicos();
                Thread[] hilosMedicos = new Thread[totalMedicos];
                int medicosActivos = 0;

                for (int i = 0; i < totalMedicos; i++) {
                    Medico med = medicos[i];
                    if (med != null && med.getNoPacientes() > 0) {
                        incrementarActividadesPendientes();
                        Thread hiloMed = new Thread(
                                new TareaConsultaMedico(med, i),
                                "Hilo-Medico-" + med.getNombre()
                        );
                        hilosMedicos[medicosActivos] = hiloMed;
                        medicosActivos++;
                        hiloMed.start();
                    }
                }

                // Esperar a que todos los hilos de consulta médica finalicen
                for (int i = 0; i < medicosActivos; i++) {
                    if (hilosMedicos[i] != null) {
                        hilosMedicos[i].join();
                    }
                }

                // Esperar a que todos los hilos de tratamiento de enfermería lanzados finalicen
                int indiceHiloRevisado = 0;
                while (true) {
                    Thread hiloPendiente = null;
                    synchronized (monitorProgreso) {
                        if (indiceHiloRevisado < totalHilosTratamiento) {
                            hiloPendiente = hilosTratamiento[indiceHiloRevisado];
                            indiceHiloRevisado++;
                        } else if (actividadesPendientes == 0) {
                            break;
                        }
                    }
                    if (hiloPendiente != null) {
                        hiloPendiente.join();
                    } else {
                        synchronized (monitorProgreso) {
                            if (indiceHiloRevisado >= totalHilosTratamiento && actividadesPendientes == 0) {
                                break;
                            }
                            monitorProgreso.wait(100);
                        }
                    }
                }

                // Verificar rigurosamente que TODOS los pacientes hayan concluido su atención sin errores ni interrupciones
                int totalAtendidos = getPacientesAtendidosCompletos();
                boolean todosConcluyeron = !esSimulacionConError()
                        && verificarTodosPacientesAtendidos(totalPacientes);

                if (!todosConcluyeron) {
                    bitacora.cancelarBitacoraIncompleta();
                    synchronized (SimulacionHospitalaria.this) {
                        enEjecucion = false;
                        finalizadaSatisfactoriamente = false;
                    }
                    String detalleFallo;
                    synchronized (monitorProgreso) {
                        detalleFallo = (mensajeErrorSimulacion != null)
                                ? mensajeErrorSimulacion
                                : "No todos los pacientes concluyeron su proceso de atención ("
                                  + totalAtendidos + "/" + totalPacientes + " atendidos).";
                    }
                    registrarYNotificarEvento("Simulación incompleta (" + totalAtendidos + "/"
                            + totalPacientes + " pacientes atendidos): " + detalleFallo);
                    notificarError("La simulación no finalizó satisfactoriamente: " + detalleFallo);
                    return;
                }

                // Supervisión final de cierre de guardia por el Jefe de Enfermería
                if (jefe != null) {
                    String resumenJefatura = jefe.coordinarYSupervisarTurno(
                            sistema.getEnfermeros(),
                            sistema.getNoEnfermeros()
                    );
                    registrarYNotificarEvento(resumenJefatura);
                }

                registrarYNotificarEvento("Todos los pacientes han sido atendidos.");
                registrarYNotificarEvento("Simulación finalizada.");

                bitacora.finalizarBitacora(sistema.getPacientes(), sistema.getNoPacientes());

                synchronized (SimulacionHospitalaria.this) {
                    enEjecucion = false;
                    finalizadaSatisfactoriamente = true;
                }

                notificarProgreso("Estado: Simulación finalizada");

                ObservadorSimulacion obs;
                synchronized (SimulacionHospitalaria.this) {
                    obs = observador;
                }
                if (obs != null) {
                    obs.alFinalizarSimulacion(totalAtendidos, totalPacientes);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                bitacora.cancelarBitacoraIncompleta();
                synchronized (SimulacionHospitalaria.this) {
                    enEjecucion = false;
                    finalizadaSatisfactoriamente = false;
                }
                registrarErrorSimulacion("Simulación interrumpida durante la coordinación de hilos.");
                registrarYNotificarEvento("Simulación interrumpida durante la coordinación de hilos: "
                        + e.getMessage());
                notificarError("Interrupción detectada en la simulación: " + e.getMessage());
            } finally {
                synchronized (SimulacionHospitalaria.this) {
                    enEjecucion = false;
                }
            }
        }
    }

    /**
     * Tarea concurrente que representa las consultas realizadas por un {@link Medico}.
     * Cada médico procesa su lista de hasta 10 pacientes asignados atendiendo
     * estrictamente a un solo paciente a la vez, mientras otros médicos atienden
     * a sus propios pacientes en paralelo.
     */
    private class TareaConsultaMedico implements Runnable {

        /** Médico que ejecuta las consultas en este hilo. */
        private final Medico medico;
        /** Índice del médico para variar ligeramente los tiempos de espera. */
        private final int indiceMedico;

        /**
         * Construye la tarea de consulta para un médico específico.
         *
         * @param medico Instancia del médico.
         * @param indiceMedico Índice del médico registrado.
         */
        public TareaConsultaMedico(Medico medico, int indiceMedico) {
            this.medico = medico;
            this.indiceMedico = indiceMedico;
        }

        @Override
        public void run() {
            try {
                Paciente[] asignados = this.medico.getPacientesAsignados();
                for (int i = 0; i < asignados.length; i++) {
                    Paciente paciente = asignados[i];
                    if (paciente == null) {
                        continue;
                    }

                    // Garantiza que el médico solo atienda una consulta a la vez
                    synchronized (this.medico) {
                        boolean inicioValido = paciente.iniciarConsultaConcurrente();
                        if (!inicioValido) {
                            continue;
                        }

                        this.medico.darConsulta(paciente);
                        registrarYNotificarEvento("Médico " + this.medico.getNombre()
                                + " inicia consulta de " + paciente.getNombre() + ".");

                        try {
                            int duracion = TIEMPO_BASE_CONSULTA_MS + ((this.indiceMedico + i) % 3) * 120;
                            Thread.sleep(duracion);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            this.medico.setPacienteEnConsulta(null);
                            paciente.setEstaEnConsulta(false);
                            String msgInt = "Interrupción en consulta del Médico "
                                    + this.medico.getNombre() + " con " + paciente.getNombre() + ".";
                            registrarErrorSimulacion(msgInt);
                            registrarYNotificarEvento(msgInt);
                            return;
                        }

                        String indicacion = "Tratamiento clínico de "
                                + formatearAreaEspecialidad(paciente.getEspecialidad())
                                + " prescrito por Médico " + this.medico.getNombre();
                        this.medico.setPacienteEnConsulta(null);
                        paciente.finalizarConsultaConcurrente(true, indicacion);

                        registrarYNotificarEvento("Médico " + this.medico.getNombre()
                                + " finaliza consulta de " + paciente.getNombre() + ".");

                        if (paciente.isRequiereTratamiento()) {
                            registrarYNotificarEvento(paciente.getNombre() + " requiere tratamiento.");
                            lanzarHiloTratamiento(paciente, i + this.indiceMedico);
                        } else {
                            marcarPacienteConcluido(paciente);
                        }
                    }
                }
            } catch (Exception e) {
                String msgErr = "Error inesperado en consulta del Médico "
                        + this.medico.getNombre() + ": " + e.getMessage();
                registrarErrorSimulacion(msgErr);
                registrarYNotificarEvento(msgErr);
            } finally {
                decrementarActividadesPendientes();
            }
        }
    }

    /**
     * Tarea concurrente que representa la aplicación de un tratamiento por un {@link Enfermero}.
     * Garantiza que el paciente haya finalizado primero su consulta médica, que nunca se
     * encuentre en consulta y tratamiento simultáneamente, y que cada enfermero atienda
     * hasta 3 pacientes de manera simultánea respetando su especialidad.
     */
    private class TareaTratamientoEnfermero implements Runnable {

        /** Paciente que recibe el tratamiento de enfermería. */
        private final Paciente paciente;
        /** Índice auxiliar para escalonar la duración simulada del tratamiento. */
        private final int indiceOrden;

        /**
         * Construye la tarea de tratamiento para el paciente indicado.
         *
         * @param paciente Paciente que concluyó su consulta y requiere tratamiento.
         * @param indiceOrden Índice de orden de llegada a tratamiento.
         */
        public TareaTratamientoEnfermero(Paciente paciente, int indiceOrden) {
            this.paciente = paciente;
            this.indiceOrden = indiceOrden;
        }

        @Override
        public void run() {
            Enfermero enfermeroAsignado = null;
            try {
                // Adquiere un enfermero compatible con cupo simultáneo disponible (máximo 3 por enfermero)
                enfermeroAsignado = adquirirEnfermeroDisponible(this.paciente);

                // Garantiza que el paciente haya terminado su consulta y no esté en consulta y tratamiento a la vez
                boolean inicioTratamiento = this.paciente.iniciarTratamientoConcurrente();
                if (!inicioTratamiento) {
                    String msgInvalido = "Se impidió tratamiento simultáneo inválido para "
                            + this.paciente.getNombre() + ".";
                    registrarErrorSimulacion(msgInvalido);
                    registrarYNotificarEvento(msgInvalido);
                    return;
                }

                enfermeroAsignado.darTratamiento(this.paciente);
                registrarYNotificarEvento("Enfermero " + enfermeroAsignado.getNombre()
                        + " inicia tratamiento de " + this.paciente.getNombre() + ".");

                int duracion = TIEMPO_BASE_TRATAMIENTO_MS + (this.indiceOrden % 3) * 140;
                Thread.sleep(duracion);

                this.paciente.finalizarTratamientoConcurrente();
                registrarYNotificarEvento("Enfermero " + enfermeroAsignado.getNombre()
                        + " finaliza tratamiento de " + this.paciente.getNombre() + ".");

                marcarPacienteConcluido(this.paciente);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                this.paciente.setEstaEnTratamiento(false);
                String msgInt = "Interrupción durante el tratamiento de "
                        + this.paciente.getNombre() + ".";
                registrarErrorSimulacion(msgInt);
                registrarYNotificarEvento(msgInt);
            } catch (EspecialidadIncompatibleException e) {
                registrarErrorSimulacion(e.getMessage());
                registrarYNotificarEvento(e.getMessage());
            } catch (Exception e) {
                String msgErr = "Error inesperado durante el tratamiento de "
                        + this.paciente.getNombre() + ": " + e.getMessage();
                registrarErrorSimulacion(msgErr);
                registrarYNotificarEvento(msgErr);
            } finally {
                liberarEnfermero(enfermeroAsignado, this.paciente);
                decrementarActividadesPendientes();
            }
        }
    }
}
