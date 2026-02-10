package vista;

import controlador.CalificacionControlador;
import controlador.EstudianteControlador;
import controlador.AsignaturaControlador;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Calificacion;
import modelo.Estudiante;
import modelo.Asignatura;
import java.util.List;
import java.time.LocalDate;
import javax.swing.event.ListSelectionEvent;

public class VentanaGestionCalificaciones extends VentanaBase {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaGestionCalificaciones.class.getName());

    // Controladores
    private CalificacionControlador calificacionControlador;
    private EstudianteControlador estudianteControlador;
    private AsignaturaControlador asignaturaControlador;

    // Modelos de tabla
    private DefaultTableModel modeloTablaCalificaciones;

    // Listas
    private List<Estudiante> listaEstudiantes;
    private List<Asignatura> listaAsignaturas;
    private List<Calificacion> listaCalificacionesActuales;

    // Estudiante seleccionado actualmente
    private Estudiante estudianteActual;

    public VentanaGestionCalificaciones() {
        initComponents();
        inicializar();
    }

    private void inicializar() {
        setLocationRelativeTo(null);

        calificacionControlador = new CalificacionControlador();
        estudianteControlador = new EstudianteControlador();
        asignaturaControlador = new AsignaturaControlador();

        configurarTablaCalificaciones();
        cargarComboEstudiantes();
        cargarComboAsignaturas();
        cargarComboPeriodos();
        configurarListeners();

        // Fecha por defecto: hoy
        jTextField4.setText(LocalDate.now().toString());
    }

    private void configurarTablaCalificaciones() {
        modeloTablaCalificaciones = new DefaultTableModel(
            new Object[]{"Id", "Asignatura", "Período", "Nota", "Fecha"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable1.setModel(modeloTablaCalificaciones);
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
        jComboBox3.removeAllItems();
        jComboBox3.addItem("-- Seleccione Asignatura --");
        listaAsignaturas = asignaturaControlador.listar();
        for (Asignatura a : listaAsignaturas) {
            jComboBox3.addItem(a.getCodigo() + " - " + a.getNombre());
        }
    }

    private void cargarComboPeriodos() {
        jComboBox2.removeAllItems();
        jComboBox2.addItem("-- Seleccione Período --");
        jComboBox2.addItem("2024-I");
        jComboBox2.addItem("2024-II");
        jComboBox2.addItem("2025-I");
        jComboBox2.addItem("2025-II");
        jComboBox2.addItem("2026-I");
    }

    private void configurarListeners() {
        jComboBox1.addActionListener(e -> {
            int idx = jComboBox1.getSelectedIndex();
            if (idx > 0) {
                estudianteActual = listaEstudiantes.get(idx - 1);
                jTextField1.setText(estudianteActual.getCedula());
                jTextField2.setText(estudianteActual.getCarrera());
                cargarCalificacionesEstudiante(estudianteActual.getId());
            } else {
                estudianteActual = null;
                jTextField1.setText("");
                jTextField2.setText("");
                modeloTablaCalificaciones.setRowCount(0);
                actualizarEstadisticas(null);
            }
        });

        jTable1.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosCalificacionSeleccionada();
            }
        });
    }

    private void cargarCalificacionesEstudiante(String estudianteId) {
        modeloTablaCalificaciones.setRowCount(0);
        listaCalificacionesActuales = calificacionControlador.listarPorEstudiante(estudianteId);
        for (Calificacion c : listaCalificacionesActuales) {
            modeloTablaCalificaciones.addRow(new Object[]{
                c.getId(), c.getAsignaturaNombre(), c.getPeriodo(),
                String.format("%.2f", c.getNota()), c.getFecha()
            });
        }
        actualizarEstadisticas(estudianteId);
    }

    private void actualizarEstadisticas(String estudianteId) {
        if (estudianteId == null || listaCalificacionesActuales == null || listaCalificacionesActuales.isEmpty()) {
            jLabel13.setText("0.00");
            jLabel15.setText("0");
            return;
        }
        double promedio = calificacionControlador.calcularPromedio(estudianteId);
        jLabel13.setText(String.format("%.2f", promedio));
        jLabel15.setText(String.valueOf(listaCalificacionesActuales.size()));
    }

    private void cargarDatosCalificacionSeleccionada() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1 || listaCalificacionesActuales == null) return;

        Calificacion c = listaCalificacionesActuales.get(fila);

        for (int i = 0; i < listaAsignaturas.size(); i++) {
            if (listaAsignaturas.get(i).getId().equals(c.getAsignaturaId())) {
                jComboBox3.setSelectedIndex(i + 1);
                break;
            }
        }
        for (int i = 0; i < jComboBox2.getItemCount(); i++) {
            if (jComboBox2.getItemAt(i).equals(c.getPeriodo())) {
                jComboBox2.setSelectedIndex(i);
                break;
            }
        }
        jTextField3.setText(String.valueOf(c.getNota()));
        jTextField4.setText(c.getFecha());
    }

    // ========== MÉTODOS CRUD CALIFICACIONES ==========

    private boolean validarCamposCalificacion() {
        if (estudianteActual == null || jComboBox1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox3.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox2.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un período", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jTextField3.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la nota", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField3.requestFocus();
            return false;
        }
        try {
            double nota = Double.parseDouble(jTextField3.getText().trim());
            if (nota < 0 || nota > 20) {
                JOptionPane.showMessageDialog(this, "La nota debe estar entre 0 y 10", "Validación", JOptionPane.WARNING_MESSAGE);
                jTextField3.requestFocus();
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La nota debe ser un número válido", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField3.requestFocus();
            return false;
        }
        if (jTextField4.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la fecha", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField4.requestFocus();
            return false;
        }
        return true;
    }

    private void agregarCalificacion() {
        if (!validarCamposCalificacion()) return;
        try {
            int idxAsignatura = jComboBox3.getSelectedIndex() - 1;
            Asignatura asignatura = listaAsignaturas.get(idxAsignatura);
            double nota = Double.parseDouble(jTextField3.getText().trim());

            Calificacion c = new Calificacion(
                estudianteActual.getId(),
                estudianteActual.getNombre(),
                estudianteActual.getCedula(),
                estudianteActual.getCarrera(),
                asignatura.getId(),
                asignatura.getNombre(),
                jComboBox2.getSelectedItem().toString(),
                nota,
                jTextField4.getText().trim()
            );
            calificacionControlador.guardar(c);
            JOptionPane.showMessageDialog(this, "Calificación agregada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarCalificacionesEstudiante(estudianteActual.getId());
            limpiarCamposCalificacion();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al agregar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificarCalificacion() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una calificación de la tabla", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCamposCalificacion()) return;
        try {
            int idxAsignatura = jComboBox3.getSelectedIndex() - 1;
            Asignatura asignatura = listaAsignaturas.get(idxAsignatura);
            double nota = Double.parseDouble(jTextField3.getText().trim());

            Calificacion c = listaCalificacionesActuales.get(fila);
            c.setAsignaturaId(asignatura.getId());
            c.setAsignaturaNombre(asignatura.getNombre());
            c.setPeriodo(jComboBox2.getSelectedItem().toString());
            c.setNota(nota);
            c.setFecha(jTextField4.getText().trim());

            calificacionControlador.actualizar(c);
            JOptionPane.showMessageDialog(this, "Calificación modificada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarCalificacionesEstudiante(estudianteActual.getId());
            limpiarCamposCalificacion();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al modificar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCalificacion() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una calificación de la tabla", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Calificacion c = listaCalificacionesActuales.get(fila);
        int conf = JOptionPane.showConfirmDialog(this,
            "¿Eliminar la calificación de " + c.getAsignaturaNombre() + " (" + c.getNota() + ")?",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                calificacionControlador.eliminar(c.getId());
                JOptionPane.showMessageDialog(this, "Calificación eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarCalificacionesEstudiante(estudianteActual.getId());
                limpiarCamposCalificacion();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCamposCalificacion() {
        jComboBox3.setSelectedIndex(0);
        jComboBox2.setSelectedIndex(0);
        jTextField3.setText("");
        jTextField4.setText(LocalDate.now().toString());
        jTable1.clearSelection();
        jTextField3.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(245, 245, 220));

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("GESTIÓN DE CALIFICACIONES");

        jPanel1.setBackground(new java.awt.Color(240, 255, 255));

        jLabel2.setText("Estudiante: ");
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Estudiante --"}));
        jLabel3.setText("Cédula:");
        jTextField1.setEditable(false);
        jLabel4.setText("Carrera:");
        jTextField2.setEditable(false);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField2)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 106, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jPanel2.setBackground(new java.awt.Color(240, 255, 255));

        jLabel7.setText("Asignatura:");
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Asignatura --"}));
        jLabel8.setText("Período:");
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Período --"}));
        jLabel9.setText("Nota: ");
        jLabel10.setText("Fecha:");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jTextField4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                                .addComponent(jTextField3, javax.swing.GroupLayout.Alignment.LEADING)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(6, 6, 6))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        jPanel3.setBackground(new java.awt.Color(240, 255, 255));

        jButton1.setText("Agregar");
        jButton1.addActionListener(evt -> agregarCalificacion());
        jPanel3.add(jButton1);

        jButton2.setText("Modificar");
        jButton2.addActionListener(evt -> modificarCalificacion());
        jPanel3.add(jButton2);

        jButton3.setText("Eliminar");
        jButton3.addActionListener(evt -> eliminarCalificacion());
        jPanel3.add(jButton3);

        jButton4.setText("Limpiar");
        jButton4.addActionListener(evt -> limpiarCamposCalificacion());
        jPanel3.add(jButton4);

        jLabel11.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("NOTAS REGISTRADAS");

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("DATOS DEL ESTUDIANTE");

        jLabel5.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("REGISTRO DE NOTAS");

        jPanel4.setBackground(new java.awt.Color(240, 255, 255));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Asignatura", "Período", "Nota", "Fecha"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel12.setText("Promedio General:");
        jLabel13.setText("0.00");
        jLabel14.setText("Total Notas:");
        jLabel15.setText("0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 637, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(87, 87, 87)
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14)
                    .addComponent(jLabel15))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 381, Short.MAX_VALUE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(62, 62, 62)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(278, 278, 278)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaGestionCalificaciones().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration//GEN-END:variables
}
