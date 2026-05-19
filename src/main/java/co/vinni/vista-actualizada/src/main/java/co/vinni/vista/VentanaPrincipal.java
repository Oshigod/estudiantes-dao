package co.vinni.vista;

import co.vinni.entidades.Estudiante;
import co.vinni.gestion.GestorConexion;
import co.vinni.gestion.OperacionesEstudiante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private final OperacionesEstudiante daoEstudiante = new OperacionesEstudiante();

    private boolean conectado = false;

    // Componentes
    private JButton  btnConectar;
    private JLabel   lblEstado;
    private JButton  btnAbrirMaterias;
    private JButton  btnAbrirDatos;

    private JTextField txtNombre;
    private JTextField txtIdentificacion;
    private JTextField txtEmail;
    private JButton    btnGuardarEstudiante;

    // Ventanas secundarias (se crean una sola vez)
    private VentanaMateria ventanaMateria;
    private VentanaDatos   ventanaDatos;

    public VentanaPrincipal() {
        super("Sistema de Estudiantes y Materias - Patron DAO");
        construirVentana();
    }

    private void construirVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 10, 15));

        add(crearPanelNavegacion(),   BorderLayout.NORTH);
        add(crearPanelFormulario(),   BorderLayout.CENTER);
        add(crearPanelInferior(),     BorderLayout.SOUTH);

        bloquearFormularios();
    }

    // ── Barra de navegación (abre otras ventanas) ─────────────
    private JPanel crearPanelNavegacion() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        JLabel lblTitulo = new JLabel("Registrar Estudiante");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));

        btnAbrirMaterias = new JButton("Registrar Materia");
        btnAbrirDatos    = new JButton("Ver Datos");

        estilizarBotonNav(btnAbrirMaterias);
        estilizarBotonNav(btnAbrirDatos);

        btnAbrirMaterias.addActionListener(e -> abrirVentanaMateria());
        btnAbrirDatos   .addActionListener(e -> abrirVentanaDatos());

        panel.add(lblTitulo);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(btnAbrirMaterias);
        panel.add(btnAbrirDatos);
        return panel;
    }

    // ── Formulario Registrar Estudiante ───────────────────────
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos del Estudiante"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        txtNombre         = new JTextField(28);
        txtIdentificacion = new JTextField(28);
        txtEmail          = new JTextField(28);

        btnGuardarEstudiante = new JButton("Guardar Estudiante");
        btnGuardarEstudiante.setBackground(new Color(39, 174, 96));
        btnGuardarEstudiante.setForeground(Color.WHITE);
        btnGuardarEstudiante.setFocusPainted(false);
        btnGuardarEstudiante.setFont(new Font("Arial", Font.BOLD, 12));
        btnGuardarEstudiante.setPreferredSize(new Dimension(200, 32));

        agregarFila(panel, c, 0, "Nombre:",         txtNombre);
        agregarFila(panel, c, 1, "Identificacion:", txtIdentificacion);
        agregarFila(panel, c, 2, "Email:",           txtEmail);

        c.gridx = 1; c.gridy = 3; c.anchor = GridBagConstraints.EAST;
        panel.add(btnGuardarEstudiante, c);

        btnGuardarEstudiante.addActionListener(e -> accionGuardarEstudiante());
        return panel;
    }

    // ── Panel inferior: estado + boton Conectar ───────────────
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        panel.setBorder(new EmptyBorder(8, 0, 0, 0));

        lblEstado = new JLabel("No conectado");
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 12));
        lblEstado.setForeground(Color.GRAY);

        btnConectar = new JButton("Conectar");
        btnConectar.setBackground(new Color(52, 152, 219));
        btnConectar.setForeground(Color.WHITE);
        btnConectar.setFocusPainted(false);
        btnConectar.setFont(new Font("Arial", Font.BOLD, 12));
        btnConectar.setPreferredSize(new Dimension(110, 32));

        btnConectar.addActionListener(e -> accionConectar());

        panel.add(lblEstado,   BorderLayout.WEST);
        panel.add(btnConectar, BorderLayout.EAST);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    // ACCIONES
    // ══════════════════════════════════════════════════════════

    private void accionConectar() {
        lblEstado.setText("Conectando...");
        lblEstado.setForeground(Color.DARK_GRAY);
        btnConectar.setEnabled(false);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    GestorConexion.inicializarBaseDeDatos();
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }

            @Override
            protected void done() {
                try { conectado = get(); } catch (Exception ex) { conectado = false; }

                if (conectado) {
                    lblEstado.setText("Conectado");
                    lblEstado.setForeground(new Color(39, 174, 96));
                    btnConectar.setText("Conectado");
                    btnConectar.setBackground(new Color(39, 174, 96));
                    habilitarFormularios();
                    // Inicializar ventanas secundarias con la conexión activa
                    ventanaMateria = new VentanaMateria(daoEstudiante);
                    ventanaDatos   = new VentanaDatos(daoEstudiante);
                } else {
                    lblEstado.setText("No conectado");
                    lblEstado.setForeground(Color.RED);
                    btnConectar.setEnabled(true);
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "No se pudo conectar a la base de datos.\nRevisa GestorConexion.java",
                            "Error de conexion", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void accionGuardarEstudiante() {
        String nombre = txtNombre.getText().trim();
        String idTxt  = txtIdentificacion.getText().trim();
        String email  = txtEmail.getText().trim();

        if (nombre.isEmpty() || idTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre e Identificacion son obligatorios.",
                    "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Long id = Long.parseLong(idTxt);
            Estudiante e = Estudiante.builder()
                    .nombre(nombre)
                    .identificacion(id)
                    .email(email)
                    .build();
            daoEstudiante.crear(e);
            JOptionPane.showMessageDialog(this, "Estudiante guardado correctamente.");
            txtNombre.setText("");
            txtIdentificacion.setText("");
            txtEmail.setText("");
            // Refrescar las ventanas secundarias si están abiertas
            if (ventanaMateria != null) ventanaMateria.refrescarEstudiantes();
            if (ventanaDatos   != null) ventanaDatos.refrescar();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La identificacion debe ser un numero.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirVentanaMateria() {
        if (!conectado) {
            JOptionPane.showMessageDialog(this, "Primero debes conectarte a la base de datos.");
            return;
        }
        ventanaMateria.setVisible(true);
        ventanaMateria.toFront();
    }

    private void abrirVentanaDatos() {
        if (!conectado) {
            JOptionPane.showMessageDialog(this, "Primero debes conectarte a la base de datos.");
            return;
        }
        ventanaDatos.refrescar();
        ventanaDatos.setVisible(true);
        ventanaDatos.toFront();
    }

    // ══════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════

    private void agregarFila(JPanel panel, GridBagConstraints c, int fila, String label, JComponent campo) {
        c.gridx = 0; c.gridy = fila; c.weightx = 0; c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(campo, c);
    }

    private void estilizarBotonNav(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(240, 240, 240));
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void bloquearFormularios() {
        btnGuardarEstudiante.setEnabled(false);
        btnAbrirMaterias.setEnabled(false);
        btnAbrirDatos.setEnabled(false);
    }

    private void habilitarFormularios() {
        btnGuardarEstudiante.setEnabled(true);
        btnAbrirMaterias.setEnabled(true);
        btnAbrirDatos.setEnabled(true);
    }
}
