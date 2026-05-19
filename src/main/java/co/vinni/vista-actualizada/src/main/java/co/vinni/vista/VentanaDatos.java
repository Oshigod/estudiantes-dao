package co.vinni.vista;

import co.vinni.entidades.Estudiante;
import co.vinni.entidades.Materia;
import co.vinni.gestion.OperacionesEstudiante;
import co.vinni.gestion.OperacionesMateria;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaDatos extends JFrame {

    private final OperacionesEstudiante daoEstudiante;
    private final OperacionesMateria    daoMateria = new OperacionesMateria();

    private JTable            tablaEstudiantes;
    private JTable            tablaMaterias;
    private DefaultTableModel modeloEstudiantes;
    private DefaultTableModel modeloMaterias;
    private JButton           btnRefrescar;

    public VentanaDatos(OperacionesEstudiante daoEstudiante) {
        super("Ver Datos");
        this.daoEstudiante = daoEstudiante;
        construirVentana();
    }

    private void construirVentana() {
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // ── Tabla estudiantes ─────────────────────────────────
        modeloEstudiantes = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Identificacion", "Email"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEstudiantes = new JTable(modeloEstudiantes);
        tablaEstudiantes.setRowHeight(24);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEstudiantes.getSelectionModel().addListSelectionListener(
                e -> cargarMateriasDeEstudiante()
        );

        // ── Tabla materias ────────────────────────────────────
        modeloMaterias = new DefaultTableModel(
                new String[]{"ID", "Materia", "Codigo", "Creditos"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaMaterias = new JTable(modeloMaterias);
        tablaMaterias.setRowHeight(24);

        // ── Paneles con etiquetas ─────────────────────────────
        JPanel panelEstudiantes = new JPanel(new BorderLayout(0, 5));
        JLabel lblE = new JLabel("Estudiantes");
        lblE.setFont(new Font("Arial", Font.BOLD, 12));
        panelEstudiantes.add(lblE, BorderLayout.NORTH);
        panelEstudiantes.add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);

        JPanel panelMaterias = new JPanel(new BorderLayout(0, 5));
        JLabel lblM = new JLabel("Materias del estudiante seleccionado");
        lblM.setFont(new Font("Arial", Font.BOLD, 12));
        panelMaterias.add(lblM, BorderLayout.NORTH);
        panelMaterias.add(new JScrollPane(tablaMaterias), BorderLayout.CENTER);

        // ── Split entre las dos tablas ────────────────────────
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                panelEstudiantes, panelMaterias);
        split.setDividerLocation(220);
        split.setResizeWeight(0.5);

        // ── Boton refrescar abajo a la derecha ────────────────
        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.setFocusPainted(false);
        btnRefrescar.addActionListener(e -> refrescar());

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(new EmptyBorder(8, 0, 0, 0));
        panelInferior.add(btnRefrescar, BorderLayout.EAST);

        add(split,          BorderLayout.CENTER);
        add(panelInferior,  BorderLayout.SOUTH);
    }

    /** Carga todos los estudiantes en la tabla */
    public void refrescar() {
        modeloEstudiantes.setRowCount(0);
        modeloMaterias.setRowCount(0);

        List<Estudiante> lista = daoEstudiante.obtenerTodos();
        for (Estudiante e : lista) {
            modeloEstudiantes.addRow(new Object[]{
                    e.getId(), e.getNombre(), e.getIdentificacion(), e.getEmail()
            });
        }
    }

    /** Al seleccionar una fila en estudiantes, muestra sus materias */
    private void cargarMateriasDeEstudiante() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila < 0) return;

        Long estudianteId = (Long) modeloEstudiantes.getValueAt(fila, 0);
        modeloMaterias.setRowCount(0);

        List<Materia> materias = daoMateria.obtenerPorEstudiante(estudianteId);
        for (Materia m : materias) {
            modeloMaterias.addRow(new Object[]{
                    m.getId(), m.getNombre(), m.getCodigo(), m.getCreditos()
            });
        }
    }
}
