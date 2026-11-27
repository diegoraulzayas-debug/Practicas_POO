package hospital.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Componente Vista dentro del patrón de diseño Modelo-Vista-Controlador (MVC).
 * Implementa la interfaz gráfica de usuario mediante Java Swing conforme a la Figura 1
 * y el Cuadro 1 de la especificación de la Etapa 3.
 * <p>
 * Restricciones cumplidas:
 * </p>
 * <ul>
 *   <li>No implementa reglas de negocio del sistema hospitalario.</li>
 *   <li>Al iniciar la aplicación, el botón "Iniciar simulación" está habilitado y el botón "Generar bitácora" está deshabilitado.</li>
 *   <li>Durante la ejecución de la simulación, ambos botones permanecen deshabilitados.</li>
 *   <li>El área de texto no permite la modificación de los acontecimientos por parte del usuario ({@code setEditable(false)}).</li>
 *   <li>Al finalizar satisfactoriamente la simulación, se habilita el botón "Generar bitácora".</li>
 * </ul>
 *
 * @author Julius Carlos, Diego Zayas, Emanuel Porto, Yahir Romero, Axel Sulvaran
 * @version 3.0
 */
public class VentanaHospital extends JFrame {

    /** Identificador de versión para serialización del JFrame. */
    private static final long serialVersionUID = 1L;

    /** Botón para comenzar el proceso concurrente de atención de pacientes. */
    private final JButton btnIniciarSimulacion;
    /** Botón para generar el archivo de texto (.txt) de la bitácora al concluir la simulación. */
    private final JButton btnGenerarBitacora;
    /** Área de texto de solo lectura para visualizar los acontecimientos en tiempo real. */
    private final JTextArea areaAcontecimientos;
    /** Contenedor con barras de desplazamiento para el área de texto. */
    private final JScrollPane scrollAcontecimientos;
    /** Etiqueta inferior izquierda que muestra el estado actual de la simulación. */
    private final JLabel lblEstadoSimulacion;
    /** Etiqueta inferior derecha que muestra el conteo de pacientes atendidos. */
    private final JLabel lblContadorPacientes;
    /** Barra de progreso visual del avance de pacientes atendidos. */
    private final JProgressBar barraProgreso;

    /**
     * Construye la ventana principal del simulador de sistema hospitalario e inicializa
     * sus componentes gráficos y estados iniciales.
     *
     * @param totalPacientesInicial Cantidad inicial de pacientes registrados en el sistema.
     */
    public VentanaHospital(int totalPacientesInicial) {
        super("Simulador de Sistema Hospitalario");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 560);
        setMinimumSize(new Dimension(640, 460));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. Panel superior (Encabezado y botones de control como en la Figura 1)
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 8));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
        panelSuperior.setBackground(new Color(235, 236, 240));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1, 2, 4));
        panelTitulos.setOpaque(false);

        JLabel lblTituloPrincipal = new JLabel("Sistema Hospitalario", SwingConstants.CENTER);
        lblTituloPrincipal.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTituloPrincipal.setForeground(new Color(30, 35, 45));

        JLabel lblSubtitulo = new JLabel("Simulación de atención de pacientes", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(95, 100, 110));

        panelTitulos.add(lblTituloPrincipal);
        panelTitulos.add(lblSubtitulo);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 6));
        panelBotones.setOpaque(false);

        this.btnIniciarSimulacion = new JButton("Iniciar simulación");
        this.btnIniciarSimulacion.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.btnIniciarSimulacion.setFocusPainted(false);
        this.btnIniciarSimulacion.setPreferredSize(new Dimension(175, 38));

        this.btnGenerarBitacora = new JButton("Generar bitácora");
        this.btnGenerarBitacora.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.btnGenerarBitacora.setFocusPainted(false);
        this.btnGenerarBitacora.setPreferredSize(new Dimension(175, 38));

        // Restricción inicial: Iniciar simulación habilitado y Generar bitácora deshabilitado
        this.btnIniciarSimulacion.setEnabled(true);
        this.btnGenerarBitacora.setEnabled(false);

        panelBotones.add(this.btnIniciarSimulacion);
        panelBotones.add(this.btnGenerarBitacora);

        panelSuperior.add(panelTitulos, BorderLayout.NORTH);
        panelSuperior.add(panelBotones, BorderLayout.CENTER);

        // 2. Panel central (Área de texto no editable dentro de un JScrollPane)
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        panelCentral.setBackground(new Color(235, 236, 240));

        this.areaAcontecimientos = new JTextArea();
        this.areaAcontecimientos.setEditable(false);
        this.areaAcontecimientos.setLineWrap(true);
        this.areaAcontecimientos.setWrapStyleWord(true);
        this.areaAcontecimientos.setFont(new Font("Monospaced", Font.PLAIN, 13));
        this.areaAcontecimientos.setBackground(Color.WHITE);
        this.areaAcontecimientos.setForeground(new Color(35, 35, 35));
        this.areaAcontecimientos.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        this.scrollAcontecimientos = new JScrollPane(this.areaAcontecimientos);
        this.scrollAcontecimientos.setBorder(BorderFactory.createLineBorder(new Color(200, 205, 212), 1));
        panelCentral.add(this.scrollAcontecimientos, BorderLayout.CENTER);

        // 3. Panel inferior (Barra de estado e indicador de pacientes como en la Figura 1)
        JPanel panelInferior = new JPanel(new BorderLayout(15, 0));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(8, 20, 14, 20));
        panelInferior.setBackground(new Color(235, 236, 240));

        this.lblEstadoSimulacion = new JLabel("Estado: Listo para iniciar");
        this.lblEstadoSimulacion.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.lblEstadoSimulacion.setForeground(new Color(40, 45, 55));

        this.barraProgreso = new JProgressBar(0, Math.max(1, totalPacientesInicial));
        this.barraProgreso.setValue(0);
        this.barraProgreso.setStringPainted(true);
        this.barraProgreso.setPreferredSize(new Dimension(180, 20));

        this.lblContadorPacientes = new JLabel("0/" + totalPacientesInicial + " pacientes", SwingConstants.RIGHT);
        this.lblContadorPacientes.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.lblContadorPacientes.setForeground(new Color(46, 139, 87));

        panelInferior.add(this.lblEstadoSimulacion, BorderLayout.WEST);
        panelInferior.add(this.barraProgreso, BorderLayout.CENTER);
        panelInferior.add(this.lblContadorPacientes, BorderLayout.EAST);

        getContentPane().setBackground(new Color(235, 236, 240));
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    /**
     * Registra el escuchador de eventos para el botón "Iniciar simulación".
     *
     * @param listener Implementación de {@link ActionListener} provista por el Controlador.
     */
    public void setAccionIniciarSimulacion(ActionListener listener) {
        this.btnIniciarSimulacion.addActionListener(listener);
    }

    /**
     * Registra el escuchador de eventos para el botón "Generar bitácora".
     *
     * @param listener Implementación de {@link ActionListener} provista por el Controlador.
     */
    public void setAccionGenerarBitacora(ActionListener listener) {
        this.btnGenerarBitacora.addActionListener(listener);
    }

    /**
     * Configura el estado de habilitación de los dos botones principales de la interfaz.
     *
     * @param habilitarIniciar true para habilitar el botón "Iniciar simulación".
     * @param habilitarBitacora true para habilitar el botón "Generar bitácora".
     */
    public void configurarEstadoBotones(boolean habilitarIniciar, boolean habilitarBitacora) {
        this.btnIniciarSimulacion.setEnabled(habilitarIniciar);
        this.btnGenerarBitacora.setEnabled(habilitarBitacora);
    }

    /**
     * Agrega una nueva línea de acontecimiento al área de texto y desplaza
     * automáticamente la vista hacia el último evento registrado.
     *
     * @param lineaAcontecimiento Cadena formateada del acontecimiento.
     */
    public void agregarAcontecimiento(String lineaAcontecimiento) {
        if (lineaAcontecimiento != null) {
            this.areaAcontecimientos.append(lineaAcontecimiento + "\n");
            this.areaAcontecimientos.setCaretPosition(this.areaAcontecimientos.getDocument().getLength());
        }
    }

    /**
     * Limpia por completo el contenido visual del área de texto de acontecimientos.
     */
    public void limpiarAreaAcontecimientos() {
        this.areaAcontecimientos.setText("");
    }

    /**
     * Actualiza la etiqueta del estado de la simulación, la barra de progreso y
     * el contador de pacientes atendidos.
     *
     * @param estadoTexto Descripción del estado actual (ej. "Estado: Simulación finalizada").
     * @param pacientesAtendidos Número de pacientes cuya atención ya concluyó.
     * @param totalPacientes Total de pacientes contemplados en la simulación.
     */
    public void actualizarEstadoYProgreso(String estadoTexto, int pacientesAtendidos, int totalPacientes) {
        if (estadoTexto != null) {
            this.lblEstadoSimulacion.setText(estadoTexto);
        }
        int maximo = Math.max(1, totalPacientes);
        this.barraProgreso.setMaximum(maximo);
        this.barraProgreso.setValue(Math.min(pacientesAtendidos, maximo));
        this.lblContadorPacientes.setText(pacientesAtendidos + "/" + totalPacientes + " pacientes");
    }

    /**
     * Muestra un cuadro de diálogo informativo al usuario mediante {@link JOptionPane}.
     *
     * @param mensaje Contenido de la notificación.
     * @param titulo Título de la ventana emergente.
     */
    public void mostrarNotificacion(String mensaje, String titulo) {
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
        } else {
            System.out.println("[NOTIFICACIÓN GUI - " + titulo + "]: " + mensaje);
        }
    }

    /**
     * Muestra un cuadro de diálogo de error al usuario mediante {@link JOptionPane}.
     *
     * @param mensajeError Descripción del error o excepción ocurrida.
     * @param titulo Título de la ventana emergente de error.
     */
    public void mostrarError(String mensajeError, String titulo) {
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(this, mensajeError, titulo, JOptionPane.ERROR_MESSAGE);
        } else {
            System.err.println("[ERROR GUI - " + titulo + "]: " + mensajeError);
        }
    }

    /**
     * Obtiene la referencia al botón "Iniciar simulación".
     *
     * @return Instancia del {@link JButton} de inicio de simulación.
     */
    public JButton getBtnIniciarSimulacion() {
        return this.btnIniciarSimulacion;
    }

    /**
     * Obtiene la referencia al botón "Generar bitácora".
     *
     * @return Instancia del {@link JButton} de generación de bitácora.
     */
    public JButton getBtnGenerarBitacora() {
        return this.btnGenerarBitacora;
    }

    /**
     * Obtiene la referencia al área de texto donde se muestran los acontecimientos.
     *
     * @return Instancia del {@link JTextArea}.
     */
    public JTextArea getAreaAcontecimientos() {
        return this.areaAcontecimientos;
    }

    /**
     * Obtiene el texto actual de la etiqueta de estado de la simulación.
     *
     * @return Cadena con el estado actual mostrado en la ventana.
     */
    public String getTextoEstadoSimulacion() {
        return this.lblEstadoSimulacion.getText();
    }
}
