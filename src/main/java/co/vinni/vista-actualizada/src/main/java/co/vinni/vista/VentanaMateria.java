package co.vinni.vista;

import co.vinni.entidades.Estudiante;
import co.vinni.entidades.Materia;
import co.vinni.gestion.OperacionesEstudiante;
import co.vinni.gestion.OperacionesMateria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class VentanaMateria extends JFrame {

    private final OperacionesEstudiante daoEstudiante;
    private final OperacionesMateria    daoMateria = new OperacionesMateria();

    private JComboBox<Estudiante> cmbEstudiante;
    private JTextField txtNombre;
    private JTextField txtCodigo;
    private JTextField txtCreditos;
    private JButton    btnGuardar;

    public VentanaMateria(OperacionesEstudiante daoEstudiante) {
        super("Registrar Materia");
        this.daoEstudiante = daoEstudiante;
        construirVentana();
        refrescarEstudiantes();
    }

    private void construirVentana() {
        setSize(500, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        // Al cerrar solo se oculta, no se destruye
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new BorderLayout());
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos de la Materia"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        cmbEstudiante = new JComboBox<>();
        txtNombre     = new JTextField(22);
        txtCodigo     = new JTextField(22);
        txtCreditos   = new JTextField(22);

        btnGuardar = new JButton("Guardar Materia");
        btnGuardar.setBackground(new Color(39, 174, 96));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 12));

        agregarFila(panel, c, 0, "Estudiante:", cmbEstudiante);
        agregarFila(panel, c, 1, "Materia:",    txtNombre);
        agregarFila(panel, c, 2, "Codigo:",     txtCodigo);
        agregarFila(panel, c, 3, "Creditos:",   txtCreditos);

        c.gridx = 1; c.gridy = 4; c.anchor = GridBagConstraints.EAST;
        panel.add(btnGuardar, c);

        btnGuardar.addActionListener(e -> accionGuardar());
        add(panel, BorderLayout.CENTER);
    }

    private void accionGuardar() {
        Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
        if (est == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un estudiante.");
            return;
        }

        String nombre  = txtNombre.getText().trim();
        String codigo  = txtCodigo.getText().trim();
        String credTxt = txtCreditos.getText().trim();

        if (nombre.isEmpty() || codigo.isEmpty() || credTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.",
                    "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int creditos = Integer.parseInt(credTxt);
            Materia m = Materia.builder()
                    .nombre(nombre)
                    .codigo(codigo)
                    .creditos(creditos)
                    .estudianteId(est.getId())
                    .build();
            daoMateria.crear(m);
            JOptionPane.showMessageDialog(this, "Materia guardada correctamente.");
            txtNombre.setText("");
            txtCodigo.setText("");
            txtCreditos.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Los creditos deben ser un numero.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Recarga el combo de estudiantes (se llama al guardar un nuevo estudiante) */
    public void refrescarEstudiantes() {
        cmbEstudiante.removeAllItems();
        List<Estudiante> lista = daoEstudiante.obtenerTodos();
        for (Estudiante e : lista) {
            cmbEstudiante.addItem(e);
        }
    }

    private void agregarFila(JPanel panel, GridBagConstraints c, int fila, String label, JComponent campo) {
        c.gridx = 0; c.gridy = fila; c.weightx = 0; c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(campo, c);
    }
}
