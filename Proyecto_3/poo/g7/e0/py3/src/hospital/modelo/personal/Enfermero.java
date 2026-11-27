package hospital.modelo.personal;

import hospital.modelo.interfaces.AtencionMedica;
import hospital.modelo.pacientes.Paciente;
import hospital.modelo.sistema.EspecialidadIncompatibleException;
import hospital.modelo.sistema.LimitePacientesExcedidoException;
import hospital.modelo.sistema.Sistema;

/**
 * Clase abstracta base que representa a un Enfermero/a del sistema hospitalario.
 * Conserva el encapsulamiento estricto, el límite de hasta 3 pacientes simultáneos
 * respetando la especialidad correspondiente y el algoritmo Merge Sort descendente O(n log n)
 * de la Etapa 2, incorporando sincronización para tratamientos concurrentes y manejo de
 * excepciones propias del hospital en la Etapa 3.
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public abstract class Enfermero implements AtencionMedica {

    /** Nombre inmutable del profesional de enfermería. */
    private final String nombre;
    /** Cédula profesional oficial inmutable. */
    private final String cedula;
    /** Especialidad clínica inmutable del enfermero. */
    private final String especialidad;
    /** Número actual de pacientes asignados al cuidado del enfermero. */
    private int noPacientes;
    /** Arreglo de pacientes asignados al enfermero (máximo 3). */
    private Paciente[] pacientesAsignados;
    /** Contador de pacientes que el enfermero está atendiendo simultáneamente en tratamiento activo. */
    private int pacientesEnTratamientoSimultaneo;

    /** Capacidad máxima de pacientes que un enfermero puede atender de manera simultánea. */
    public static final int MAX_PACIENTES = 3;

    /**
     * Construye un enfermero con nombre, cédula profesional y especialidad.
     *
     * @param nombre Nombre del profesional de enfermería.
     * @param cedula Cédula profesional.
     * @param especialidad Especialidad clínica del enfermero.
     */
    public Enfermero(String nombre, String cedula, String especialidad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            this.nombre = "ENFERMERO_DESCONOCIDO";
        } else {
            this.nombre = nombre.trim();
        }

        if (cedula == null || cedula.trim().isEmpty()) {
            this.cedula = "SIN_CEDULA";
        } else {
            this.cedula = cedula.trim();
        }

        if (especialidad == null || especialidad.trim().isEmpty()) {
            this.especialidad = "GENERAL";
        } else {
            this.especialidad = especialidad.trim().toUpperCase();
        }

        this.noPacientes = 0;
        this.pacientesAsignados = new Paciente[MAX_PACIENTES];
        this.pacientesEnTratamientoSimultaneo = 0;
    }

    /**
     * Obtiene el nombre del enfermero.
     *
     * @return Nombre del enfermero (inmutable).
     */
    public String getNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la cédula profesional del enfermero.
     *
     * @return Cédula profesional (inmutable).
     */
    public String getCedula() {
        return this.cedula;
    }

    /**
     * Obtiene la especialidad del enfermero.
     *
     * @return Especialidad en mayúsculas (inmutable).
     */
    public String getEspecialidad() {
        return this.especialidad;
    }

    /**
     * Obtiene el número actual de pacientes asignados.
     *
     * @return Número de pacientes asignados (máximo 3).
     */
    public synchronized int getNoPacientes() {
        return this.noPacientes;
    }

    /**
     * Obtiene el número de pacientes que el enfermero atiende simultáneamente en este instante.
     *
     * @return Cantidad de tratamientos concurrentes activos (entre 0 y 3).
     */
    public synchronized int getPacientesEnTratamientoSimultaneo() {
        return this.pacientesEnTratamientoSimultaneo;
    }

    /**
     * Retorna una copia segura del arreglo de pacientes asignados.
     *
     * @return Arreglo nuevo con los pacientes asignados actuales.
     */
    public synchronized Paciente[] getPacientesAsignados() {
        Paciente[] copia = new Paciente[this.noPacientes];
        for (int i = 0; i < this.noPacientes; i++) {
            copia[i] = this.pacientesAsignados[i];
        }
        return copia;
    }

    /**
     * Registra formalmente al enfermero en el sistema hospitalario central.
     *
     * @param sistema Instancia central del hospital.
     */
    public void registroEnSistema(Sistema sistema) {
        if (sistema != null) {
            sistema.registrarEnfermero(this);
        } else {
            System.out.println("Error: Sistema no válido para registrar al enfermero.");
        }
    }

    /**
     * Evalúa polimórficamente si el enfermero puede atender y cuidar al paciente dado.
     *
     * @param paciente Paciente a evaluar.
     * @return true si cumple con el perfil clínico correspondiente, false de lo contrario.
     */
    public abstract boolean puedeAtender(Paciente paciente);

    /**
     * Valida y registra la asignación de un paciente al enfermero lanzando las excepciones
     * propias del sistema hospitalario si la especialidad no corresponde o si se supera el límite de 3 pacientes.
     *
     * @param paciente Paciente a asignar al enfermero.
     * @throws EspecialidadIncompatibleException Si la especialidad del enfermero no corresponde con la del paciente.
     * @throws LimitePacientesExcedidoException Si el enfermero ya tiene 3 pacientes asignados.
     */
    public synchronized void registrarAsignacion(Paciente paciente)
            throws EspecialidadIncompatibleException, LimitePacientesExcedidoException {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente a asignar al enfermero no puede ser nulo.");
        }

        if (!puedeAtender(paciente)) {
            throw new EspecialidadIncompatibleException(
                    paciente.getNombre(),
                    paciente.getEspecialidad(),
                    "Enfermero " + this.nombre,
                    this.especialidad
            );
        }

        for (int i = 0; i < this.noPacientes; i++) {
            if (this.pacientesAsignados[i] == paciente) {
                return;
            }
        }

        if (this.noPacientes >= MAX_PACIENTES) {
            throw new LimitePacientesExcedidoException(
                    "Enfermero " + this.nombre,
                    paciente.getNombre(),
                    MAX_PACIENTES
            );
        }

        this.pacientesAsignados[this.noPacientes] = paciente;
        this.noPacientes++;
    }

    /**
     * Admite y asigna un paciente al cuidado del enfermero si no supera la capacidad máxima de 3,
     * manejando internamente las excepciones propias del sistema.
     *
     * @param paciente Paciente a admitir.
     * @return true si fue admitido exitosamente, false si no es compatible o ya tiene 3 pacientes.
     */
    public synchronized boolean admitirPaciente(Paciente paciente) {
        if (paciente == null) {
            return false;
        }

        for (int i = 0; i < this.noPacientes; i++) {
            if (this.pacientesAsignados[i] == paciente) {
                System.out.println("Aviso: El paciente " + paciente.getNombre()
                        + " ya está asignado a este enfermero.");
                return false;
            }
        }

        try {
            registrarAsignacion(paciente);
            System.out.println("Paciente " + paciente.getNombre() + " asignado al enfermero "
                    + this.nombre + " (" + this.noPacientes + "/" + MAX_PACIENTES + ").");
            return true;
        } catch (EspecialidadIncompatibleException | LimitePacientesExcedidoException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    /**
     * Reserva un lugar de atención simultánea con el enfermero para realizar un tratamiento concurrente,
     * verificando compatibilidad de especialidad y que no supere el máximo de 3 pacientes simultáneos.
     *
     * @param paciente Paciente que recibirá el tratamiento.
     * @throws EspecialidadIncompatibleException Si el enfermero no corresponde con la especialidad del paciente.
     * @throws LimitePacientesExcedidoException Si el enfermero ya atiende a 3 pacientes simultáneamente o su cupo está lleno.
     */
    public synchronized void iniciarTratamientoSimultaneo(Paciente paciente)
            throws EspecialidadIncompatibleException, LimitePacientesExcedidoException {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente para tratamiento no puede ser nulo.");
        }
        if (!puedeAtender(paciente)) {
            throw new EspecialidadIncompatibleException(
                    paciente.getNombre(),
                    paciente.getEspecialidad(),
                    "Enfermero " + this.nombre,
                    this.especialidad
            );
        }
        if (this.pacientesEnTratamientoSimultaneo >= MAX_PACIENTES) {
            throw new LimitePacientesExcedidoException(
                    "Enfermero " + this.nombre,
                    paciente.getNombre(),
                    MAX_PACIENTES
            );
        }
        boolean yaRegistrado = false;
        for (int i = 0; i < this.noPacientes; i++) {
            if (this.pacientesAsignados[i] == paciente) {
                yaRegistrado = true;
                break;
            }
        }
        if (!yaRegistrado) {
            if (this.noPacientes >= MAX_PACIENTES) {
                throw new LimitePacientesExcedidoException(
                        "Enfermero " + this.nombre,
                        paciente.getNombre(),
                        MAX_PACIENTES
                );
            }
            this.pacientesAsignados[this.noPacientes] = paciente;
            this.noPacientes++;
        }
        this.pacientesEnTratamientoSimultaneo++;
    }

    /**
     * Libera un turno de atención simultánea cuando el enfermero concluye el tratamiento de un paciente,
     * retirándolo de su lista de pacientes activos para permitir nuevas asignaciones sin superar
     * el límite de 3 pacientes simultáneos.
     *
     * @param paciente Paciente cuyo tratamiento ha finalizado.
     */
    public synchronized void finalizarTratamientoSimultaneo(Paciente paciente) {
        if (this.pacientesEnTratamientoSimultaneo > 0) {
            this.pacientesEnTratamientoSimultaneo--;
        }
        if (paciente != null) {
            for (int i = 0; i < this.noPacientes; i++) {
                if (this.pacientesAsignados[i] == paciente) {
                    for (int j = i; j < this.noPacientes - 1; j++) {
                        this.pacientesAsignados[j] = this.pacientesAsignados[j + 1];
                    }
                    this.pacientesAsignados[this.noPacientes - 1] = null;
                    this.noPacientes--;
                    break;
                }
            }
        }
    }

    /**
     * Limpia las asignaciones y contadores del enfermero para preparar una nueva simulación.
     */
    public synchronized void reiniciarAsignaciones() {
        for (int i = 0; i < this.noPacientes; i++) {
            this.pacientesAsignados[i] = null;
        }
        this.noPacientes = 0;
        this.pacientesEnTratamientoSimultaneo = 0;
    }

    /**
     * Realiza la valoración inicial de enfermería, toma de signos vitales y control clínico.
     *
     * @param paciente Paciente valorado.
     */
    @Override
    public synchronized void darConsulta(Paciente paciente) {
        if (paciente == null) {
            return;
        }
        paciente.setEstaEnConsulta(true);
        paciente.setEstaEnTratamiento(false);
        System.out.println("El personal de enfermería " + this.nombre
                + " toma signos vitales y evalúa a: " + paciente.getNombre());
    }

    /**
     * Administra el tratamiento prescrito previamente al paciente.
     *
     * @param paciente Paciente receptor del tratamiento.
     */
    @Override
    public synchronized void darTratamiento(Paciente paciente) {
        if (paciente == null) {
            return;
        }
        paciente.setEstaEnTratamiento(true);
        paciente.setEstaEnConsulta(false);
        System.out.println("El enfermero " + this.nombre + " administró el tratamiento a "
                + paciente.getNombre() + ": " + paciente.getTratamiento());
    }

    /**
     * Administra cuidados específicos o un medicamento con indicación detallada al paciente.
     *
     * @param paciente Paciente receptor del cuidado.
     * @param indicacion Indicación o medicamento administrado.
     */
    @Override
    public synchronized void darTratamiento(Paciente paciente, String indicacion) {
        if (paciente == null) {
            return;
        }
        paciente.setEstaEnTratamiento(true);
        paciente.setEstaEnConsulta(false);
        paciente.setTratamiento(indicacion);
        System.out.println("El enfermero " + this.nombre + " administró cuidados/tratamiento a "
                + paciente.getNombre() + ": " + indicacion);
    }

    /**
     * Muestra en consola la lista de pacientes asignados al enfermero, ordenados alfabéticamente
     * de forma descendente (Z-A) utilizando Merge Sort nativo.
     */
    public synchronized void verListaPacientes() {
        System.out.println("\n--- Lista de Pacientes: Enfermero " + this.nombre + " (" + getCargo() + ") ---");
        System.out.println("Cédula: " + this.cedula + " | Especialidad: " + this.especialidad
                + " | Total: " + this.noPacientes + "/" + MAX_PACIENTES);

        if (this.noPacientes == 0) {
            System.out.println("No tiene pacientes a su cuidado actualmente.");
            return;
        }

        Paciente[] copia = new Paciente[this.noPacientes];
        for (int i = 0; i < this.noPacientes; i++) {
            copia[i] = this.pacientesAsignados[i];
        }

        mergeSortDescendente(copia, 0, this.noPacientes - 1);

        for (int i = 0; i < this.noPacientes; i++) {
            Paciente p = copia[i];
            String estado = p.getEstadoAtencion();
            if (p.isEstaEnConsulta()) {
                estado = "En valoración";
            } else if (p.isEstaEnTratamiento()) {
                estado = "En tratamiento (" + p.getTratamiento() + ")";
            }
            System.out.println((i + 1) + ". " + p.getNombre()
                    + " | Especialidad: " + p.getEspecialidad() + " | Estado: " + estado);
        }
    }

    /**
     * Ordena recursivamente los pacientes mediante el algoritmo Merge Sort descendente.
     *
     * @param arreglo Arreglo de pacientes.
     * @param izquierda Índice inicial del rango.
     * @param derecha Índice final del rango.
     */
    private void mergeSortDescendente(Paciente[] arreglo, int izquierda, int derecha) {
        if (izquierda < derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            mergeSortDescendente(arreglo, izquierda, medio);
            mergeSortDescendente(arreglo, medio + 1, derecha);
            mezclarDescendente(arreglo, izquierda, medio, derecha);
        }
    }

    /**
     * Mezcla dos subarreglos ordenados en orden alfabético inverso (Z-A).
     *
     * @param arreglo Arreglo a mezclar.
     * @param izquierda Límite izquierdo.
     * @param medio Índice central de división.
     * @param derecha Límite derecho.
     */
    private void mezclarDescendente(Paciente[] arreglo, int izquierda, int medio, int derecha) {
        int n1 = medio - izquierda + 1;
        int n2 = derecha - medio;

        Paciente[] L = new Paciente[n1];
        Paciente[] R = new Paciente[n2];

        for (int i = 0; i < n1; i++) {
            L[i] = arreglo[izquierda + i];
        }
        for (int j = 0; j < n2; j++) {
            R[j] = arreglo[medio + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = izquierda;
        while (i < n1 && j < n2) {
            if (L[i].getNombre().compareToIgnoreCase(R[j].getNombre()) >= 0) {
                arreglo[k] = L[i];
                i++;
            } else {
                arreglo[k] = R[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            arreglo[k] = L[i];
            i++;
            k++;
        }

        while (j < n2) {
            arreglo[k] = R[j];
            j++;
            k++;
        }
    }

    /**
     * Retorna la denominación específica del cargo de enfermería.
     *
     * @return Nombre del cargo desempeñado.
     */
    public abstract String getCargo();

    /**
     * Retorna una representación textual concisa del enfermero.
     *
     * @return Cadena formateada con cargo, nombre, cédula y especialidad.
     */
    @Override
    public String toString() {
        return getCargo() + ": " + this.nombre
                + " (Cédula: " + this.cedula + ", " + this.especialidad + ")";
    }
}
