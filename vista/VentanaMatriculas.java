package vista;

import controlador.MatriculaControlador;
import controlador.EstudianteControlador;
import controlador.AsignaturaControlador;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Matricula;
import modelo.Estudiante;
import modelo.Asignatura;
import java.util.List;
import java.time.LocalDate;
import javax.swing.event.ListSelectionEvent;

public class VentanaMatriculas extends VentanaBase {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaMatriculas.class.getName());

    // Controladores
    private MatriculaControlador matriculaControlador;
    private EstudianteControlador estudianteControlador;
    private AsignaturaControlador asignaturaControlador;

    // Modelo de tabla
    private DefaultTableModel modeloTablaMatriculas;

    // Listas
    private List<Estudiante> listaEstudiantes;
    private List<Asignatura> listaAsignaturas;
    private List<Matricula> listaMatriculas;

    public VentanaMatriculas() {
        initComponents();
        inicializar();
    }

    private void inicializar() {
        setLocationRelativeTo(null);

        matriculaControlador = new MatriculaControlador();
        estudianteControlador = new EstudianteControlador();
        asignaturaControlador = new AsignaturaControlador();

        configurarTablaMatriculas();
        cargarComboEstudiantes();
        cargarComboAsignaturas();
        cargarComboPeriodos();
        cargarComboEstados();
        cargarTablaMatriculas();
        configurarListeners();

        // Fecha por defecto: hoy
        jTextField2.setText(LocalDate.now().toString());
    }

    private void configurarTablaMatriculas() {
        modeloTablaMatriculas = new DefaultTableModel(
            new Object[]{"Id", "Estudiante", "Asignatura", "Período", "Estado", "Fecha"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable1.setModel(modeloTablaMatriculas);
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(50);
    }

    private void cargarComboEstudiantes() {
        jComboBox1.removeAllItems();
        jComboBox1.addItem("-- Seleccione Estudiante --");
        listaEstudiantes = estudianteControlador.listar();
        for (Estudiante e : listaEstudiantes) {
            jComboBox1.addItem(e.getNombre());
        }
    }

    private void cargarComboAsignaturas() {
        jComboBox2.removeAllItems();
        jComboBox2.addItem("-- Seleccione Asignatura --");
        listaAsignaturas = asignaturaControlador.listar();
        for (Asignatura a : listaAsignaturas) {
            jComboBox2.addItem(a.getCodigo() + " - " + a.getNombre());
        }
    }

    private void cargarComboPeriodos() {
        jComboBox4.removeAllItems();
        jComboBox4.addItem("-- Seleccione Período --");
        jComboBox4.addItem("2024-I");
        jComboBox4.addItem("2024-II");
        jComboBox4.addItem("2025-I");
        jComboBox4.addItem("2025-II");
        jComboBox4.addItem("2026-I");
    }

    private void cargarComboEstados() {
        jComboBox3.removeAllItems();
        jComboBox3.addItem("-- Seleccione Estado --");
        jComboBox3.addItem("Activo");
        jComboBox3.addItem("Retirado");
        jComboBox3.addItem("Aprobado");
        jComboBox3.addItem("Reprobado");
    }

    private void cargarTablaMatriculas() {
        modeloTablaMatriculas.setRowCount(0);
        listaMatriculas = matriculaControlador.listar();
        for (Matricula m : listaMatriculas) {
            modeloTablaMatriculas.addRow(new Object[]{
                m.getId(), m.getEstudianteNombre(), m.getAsignaturaNombre(),
                m.getPeriodo(), m.getEstado(), m.getFecha()
            });
        }
    }

    private void configurarListeners() {
        jTable1.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosMatriculaSeleccionada();
            }
        });
    }

    private void cargarDatosMatriculaSeleccionada() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1 || listaMatriculas == null) return;

        Matricula m = listaMatriculas.get(fila);

        // Seleccionar estudiante
        for (int i = 0; i < listaEstudiantes.size(); i++) {
            if (listaEstudiantes.get(i).getId().equals(m.getEstudianteId())) {
                jComboBox1.setSelectedIndex(i + 1);
                break;
            }
        }
        // Seleccionar asignatura
        for (int i = 0; i < listaAsignaturas.size(); i++) {
            if (listaAsignaturas.get(i).getId().equals(m.getAsignaturaId())) {
                jComboBox2.setSelectedIndex(i + 1);
                break;
            }
        }
        // Seleccionar periodo
        for (int i = 0; i < jComboBox4.getItemCount(); i++) {
            if (jComboBox4.getItemAt(i).equals(m.getPeriodo())) {
                jComboBox4.setSelectedIndex(i);
                break;
            }
        }
        // Seleccionar estado
        for (int i = 0; i < jComboBox3.getItemCount(); i++) {
            if (jComboBox3.getItemAt(i).equals(m.getEstado())) {
                jComboBox3.setSelectedIndex(i);
                break;
            }
        }
        jTextField2.setText(m.getFecha());
    }

    // ========== MÉTODOS CRUD MATRÍCULAS ==========

    private boolean validarCamposMatricula() {
        if (jComboBox1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox2.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox4.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un período", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox3.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un estado", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jTextField2.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la fecha de matrícula", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField2.requestFocus();
            return false;
        }
        return true;
    }

    private void matricular() {
        if (!validarCamposMatricula()) return;
        try {
            int idxEstudiante = jComboBox1.getSelectedIndex() - 1;
            int idxAsignatura = jComboBox2.getSelectedIndex() - 1;

            Estudiante estudiante = listaEstudiantes.get(idxEstudiante);
            Asignatura asignatura = listaAsignaturas.get(idxAsignatura);
            String periodo = jComboBox4.getSelectedItem().toString();

            // Verificar matrícula duplicada en el mismo período
            for (Matricula m : listaMatriculas) {
                if (m.getEstudianteId().equals(estudiante.getId())
                        && m.getAsignaturaId().equals(asignatura.getId())
                        && m.getPeriodo().equals(periodo)) {
                    JOptionPane.showMessageDialog(this,
                        "El estudiante ya está matriculado en esta asignatura para el período " + periodo,
                        "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            Matricula m = new Matricula(
                estudiante.getId(),
                estudiante.getNombre(),
                asignatura.getId(),
                asignatura.getNombre(),
                periodo,
                jComboBox3.getSelectedItem().toString(),
                jTextField2.getText().trim()
            );
            matriculaControlador.guardar(m);
            JOptionPane.showMessageDialog(this, "Matrícula registrada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaMatriculas();
            limpiarCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al matricular: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarMatricula() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una matrícula de la tabla", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCamposMatricula()) return;
        try {
            int idxEstudiante = jComboBox1.getSelectedIndex() - 1;
            int idxAsignatura = jComboBox2.getSelectedIndex() - 1;

            Estudiante estudiante = listaEstudiantes.get(idxEstudiante);
            Asignatura asignatura = listaAsignaturas.get(idxAsignatura);

            Matricula m = listaMatriculas.get(fila);
            m.setEstudianteId(estudiante.getId());
            m.setEstudianteNombre(estudiante.getNombre());
            m.setAsignaturaId(asignatura.getId());
            m.setAsignaturaNombre(asignatura.getNombre());
            m.setPeriodo(jComboBox4.getSelectedItem().toString());
            m.setEstado(jComboBox3.getSelectedItem().toString());
            m.setFecha(jTextField2.getText().trim());

            matriculaControlador.actualizar(m);
            JOptionPane.showMessageDialog(this, "Matrícula actualizada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaMatriculas();
            limpiarCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarMatricula() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una matrícula de la tabla", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Matricula m = listaMatriculas.get(fila);
        int conf = JOptionPane.showConfirmDialog(this,
            "¿Eliminar la matrícula de " + m.getEstudianteNombre() + " en " + m.getAsignaturaNombre() + "?",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                matriculaControlador.eliminar(m.getId());
                JOptionPane.showMessageDialog(this, "Matrícula eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTablaMatriculas();
                limpiarCampos();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        jComboBox1.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jComboBox4.setSelectedIndex(0);
        jComboBox3.setSelectedIndex(0);
        jTextField2.setText(LocalDate.now().toString());
        jTable1.clearSelection();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jComboBox4 = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(240, 255, 255));

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel2.setText("Estudiante:");
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Estudiante --"}));

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel3.setText("Asignatura:");
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Asignatura --"}));

        jLabel4.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel4.setText("Período:");
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Período --"}));

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel6.setText("Estado:");
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Estado --"}));

        jLabel7.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel7.setText("Fecha:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(0, 0, Short.MAX_VALUE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addContainerGap())
        );

        jScrollPane1.setBackground(new java.awt.Color(240, 255, 240));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Estudiante", "Asignatura", "Período", "Estado", "Fecha"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane1.setViewportView(jTable1);

        jPanel3.setBackground(new java.awt.Color(240, 255, 255));

        jButton1.setText("Matricular");
        jButton1.addActionListener(evt -> matricular());
        jPanel3.add(jButton1);

        jButton2.setText("Actualizar");
        jButton2.addActionListener(evt -> actualizarMatricula());
        jPanel3.add(jButton2);

        jButton3.setText("Eliminar");
        jButton3.addActionListener(evt -> eliminarMatricula());
        jPanel3.add(jButton3);

        jButton4.setText("Limpiar");
        jButton4.addActionListener(evt -> limpiarCampos());
        jPanel3.add(jButton4);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("REGISTRO DE MATRÍCULAS");

        jLabel5.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("HISTORIAL ACADÉMICO");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 359, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 540, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 21, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaMatriculas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables
}
