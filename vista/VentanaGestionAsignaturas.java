package vista;

import controlador.AsignaturaControlador;
import controlador.DocenteControlador;
import controlador.AsignacionDocenteControlador;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Asignatura;
import modelo.Docente;
import modelo.AsignacionDocente;
import java.util.List;
import javax.swing.event.ListSelectionEvent;

public class VentanaGestionAsignaturas extends VentanaBase {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaGestionAsignaturas.class.getName());

    // Controladores
    private AsignaturaControlador asignaturaControlador;
    private DocenteControlador docenteControlador;
    private AsignacionDocenteControlador asignacionControlador;

    // Modelos de tabla
    private DefaultTableModel modeloTablaAsignaturas;
    private DefaultTableModel modeloTablaAsignaciones;

    // Listas
    private List<Asignatura> listaAsignaturas;
    private List<Docente> listaDocentes;
    private List<AsignacionDocente> listaAsignaciones;

    public VentanaGestionAsignaturas() {
        initComponents();
        inicializar();
    }

    private void inicializar() {
        setLocationRelativeTo(null);

        asignaturaControlador = new AsignaturaControlador();
        docenteControlador = new DocenteControlador();
        asignacionControlador = new AsignacionDocenteControlador();

        configurarTablaAsignaturas();
        configurarTablaAsignaciones();
        cargarCombosDepartamento();
        cargarCombosCarrera();
        cargarTablaAsignaturas();
        cargarTablaAsignaciones();
        cargarComboDocentes();
        cargarComboAsignaturas();
        configurarListeners();
    }

    private void configurarTablaAsignaturas() {
        modeloTablaAsignaturas = new DefaultTableModel(
            new Object[]{"Id", "Código", "Nombre", "# Créditos", "Departamento", "Carrera"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable1.setModel(modeloTablaAsignaturas);
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(50);
    }

    private void configurarTablaAsignaciones() {
        modeloTablaAsignaciones = new DefaultTableModel(
            new Object[]{"Id", "Docente", "Asignatura"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable2.setModel(modeloTablaAsignaciones);
    }

    private void cargarCombosDepartamento() {
        jComboBox4.removeAllItems();
        jComboBox4.addItem("-- Seleccione Departamento --");
        jComboBox4.addItem("Ciencias Exactas");
        jComboBox4.addItem("Ciencias Sociales");
        jComboBox4.addItem("Ingeniería");
        jComboBox4.addItem("Humanidades");
        jComboBox4.addItem("Ciencias de la Salud");
        jComboBox4.addItem("Administración");
    }

    private void cargarCombosCarrera() {
        jComboBox1.removeAllItems();
        jComboBox1.addItem("-- Seleccione Carrera --");
        jComboBox1.addItem("Ingeniería en Sistemas");
        jComboBox1.addItem("Ingeniería Civil");
        jComboBox1.addItem("Medicina");
        jComboBox1.addItem("Derecho");
        jComboBox1.addItem("Administración de Empresas");
        jComboBox1.addItem("Contabilidad");
        jComboBox1.addItem("Psicología");
    }

    private void cargarTablaAsignaturas() {
        modeloTablaAsignaturas.setRowCount(0);
        listaAsignaturas = asignaturaControlador.listar();
        for (Asignatura a : listaAsignaturas) {
            modeloTablaAsignaturas.addRow(new Object[]{
                a.getId(), a.getCodigo(), a.getNombre(),
                a.getCreditos(), a.getDepartamento(), a.getCarrera()
            });
        }
    }

    private void cargarTablaAsignaciones() {
        modeloTablaAsignaciones.setRowCount(0);
        listaAsignaciones = asignacionControlador.listar();
        for (AsignacionDocente ad : listaAsignaciones) {
            modeloTablaAsignaciones.addRow(new Object[]{
                ad.getId(), ad.getDocenteNombre(), ad.getAsignaturaNombre()
            });
        }
    }

    private void cargarComboDocentes() {
        jComboBox2.removeAllItems();
        jComboBox2.addItem("-- Seleccione Docente --");
        listaDocentes = docenteControlador.listar();
        for (Docente d : listaDocentes) {
            jComboBox2.addItem(d.getNombre());
        }
    }

    private void cargarComboAsignaturas() {
        jComboBox3.removeAllItems();
        jComboBox3.addItem("-- Seleccione Asignatura --");
        if (listaAsignaturas == null) listaAsignaturas = asignaturaControlador.listar();
        for (Asignatura a : listaAsignaturas) {
            jComboBox3.addItem(a.getCodigo() + " - " + a.getNombre());
        }
    }

    private void configurarListeners() {
        jTable1.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosAsignaturaSeleccionada();
            }
        });
    }

    // ========== MÉTODOS PARA ASIGNATURAS ==========

    private void cargarDatosAsignaturaSeleccionada() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) return;

        Asignatura a = listaAsignaturas.get(fila);
        jTextField4.setText(a.getId());
        jTextField2.setText(a.getNombre());
        jTextField3.setText(a.getCodigo());
        jSpinner1.setValue(a.getCreditos());

        // Seleccionar departamento en combo
        for (int i = 0; i < jComboBox4.getItemCount(); i++) {
            if (jComboBox4.getItemAt(i).equals(a.getDepartamento())) {
                jComboBox4.setSelectedIndex(i);
                break;
            }
        }
        // Seleccionar carrera en combo
        for (int i = 0; i < jComboBox1.getItemCount(); i++) {
            if (jComboBox1.getItemAt(i).equals(a.getCarrera())) {
                jComboBox1.setSelectedIndex(i);
                break;
            }
        }
    }

    private boolean validarCamposAsignatura() {
        if (jTextField3.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El código es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField3.requestFocus();
            return false;
        }
        if (jTextField2.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            jTextField2.requestFocus();
            return false;
        }
        if (jComboBox4.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un departamento", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (jComboBox1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una carrera", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int creditos = (Integer) jSpinner1.getValue();
        if (creditos <= 0) {
            JOptionPane.showMessageDialog(this, "Los créditos deben ser mayores a 0", "Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void guardarAsignatura() {
        if (!validarCamposAsignatura()) return;
        try {
            Asignatura a = new Asignatura(
                jTextField3.getText().trim(),
                jTextField2.getText().trim(),
                (Integer) jSpinner1.getValue(),
                jComboBox4.getSelectedItem().toString(),
                jComboBox1.getSelectedItem().toString()
            );
            asignaturaControlador.guardar(a);
            JOptionPane.showMessageDialog(this, "Asignatura guardada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaAsignaturas();
            cargarComboAsignaturas();
            limpiarCamposAsignatura();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarAsignatura() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCamposAsignatura()) return;
        try {
            Asignatura a = listaAsignaturas.get(fila);
            a.setCodigo(jTextField3.getText().trim());
            a.setNombre(jTextField2.getText().trim());
            a.setCreditos((Integer) jSpinner1.getValue());
            a.setDepartamento(jComboBox4.getSelectedItem().toString());
            a.setCarrera(jComboBox1.getSelectedItem().toString());

            asignaturaControlador.actualizar(a);
            JOptionPane.showMessageDialog(this, "Asignatura actualizada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaAsignaturas();
            cargarComboAsignaturas();
            limpiarCamposAsignatura();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarAsignatura() {
        int fila = jTable1.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Asignatura a = listaAsignaturas.get(fila);
        int conf = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar la asignatura " + a.getNombre() + "?",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                asignaturaControlador.eliminar(a.getId());
                JOptionPane.showMessageDialog(this, "Asignatura eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTablaAsignaturas();
                cargarComboAsignaturas();
                limpiarCamposAsignatura();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCamposAsignatura() {
        jTextField4.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jSpinner1.setValue(1);
        jComboBox4.setSelectedIndex(0);
        jComboBox1.setSelectedIndex(0);
        jTable1.clearSelection();
        jTextField3.requestFocus();
    }

    // ========== MÉTODOS PARA ASIGNACIONES DOCENTE ==========

    private void asignarDocente() {
        if (jComboBox2.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un docente", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (jComboBox3.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int idxDocente = jComboBox2.getSelectedIndex() - 1;
            int idxAsignatura = jComboBox3.getSelectedIndex() - 1;

            Docente docente = listaDocentes.get(idxDocente);
            Asignatura asignatura = listaAsignaturas.get(idxAsignatura);

            // Verificar duplicado
            for (AsignacionDocente ad : listaAsignaciones) {
                if (ad.getDocenteId().equals(docente.getId()) && ad.getAsignaturaId().equals(asignatura.getId())) {
                    JOptionPane.showMessageDialog(this, "Este docente ya está asignado a esta asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            AsignacionDocente ad = new AsignacionDocente(
                docente.getId(), docente.getNombre(),
                asignatura.getId(), asignatura.getNombre()
            );
            asignacionControlador.guardar(ad);
            JOptionPane.showMessageDialog(this, "Docente asignado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaAsignaciones();
            jComboBox2.setSelectedIndex(0);
            jComboBox3.setSelectedIndex(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al asignar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarAsignacion() {
        int fila = jTable2.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una asignación", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        AsignacionDocente ad = listaAsignaciones.get(fila);
        int conf = JOptionPane.showConfirmDialog(this,
            "¿Eliminar la asignación de " + ad.getDocenteNombre() + " en " + ad.getAsignaturaNombre() + "?",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                asignacionControlador.eliminar(ad.getId());
                JOptionPane.showMessageDialog(this, "Asignación eliminada exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTablaAsignaciones();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jSpinner1 = new javax.swing.JSpinner();
        jComboBox4 = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel6.setText("Id:");

        jTextField4.setEditable(false);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel1.setText("Departamento:");

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel2.setText("Carrera:");

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel3.setText("Código:");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Carrera --"}));

        jLabel4.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel4.setText("Nombre:");

        jLabel7.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel7.setText("Número de Créditos:");

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Departamento --"}));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 145, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox4, 0, 231, Short.MAX_VALUE)
                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jTextField2)
                    .addComponent(jTextField3)
                    .addComponent(jTextField4)
                    .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jButton1.setText("Guardar");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { guardarAsignatura(); }
        });
        jPanel2.add(jButton1);

        jButton2.setText("Actualizar");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { actualizarAsignatura(); }
        });
        jPanel2.add(jButton2);

        jButton3.setText("Eliminar");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { eliminarAsignatura(); }
        });
        jPanel2.add(jButton3);

        jButton4.setText("Limpiar");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { limpiarCamposAsignatura(); }
        });
        jPanel2.add(jButton4);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Código", "Nombre", "# Créditos", "Departamento", "Carrera"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 618, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 11, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        jTabbedPane1.addTab("Registrar Asignaturas", jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Docente", "Asignatura"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane2.setViewportView(jTable2);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel8.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel8.setText("Docente:");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Docente --"}));

        jLabel9.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel9.setText("Asignatura:");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Asignatura --"}));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox2, 0, 264, Short.MAX_VALUE)
                    .addComponent(jComboBox3, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(102, 102, 102))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));

        jButton5.setText("Asignar");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { asignarDocente(); }
        });
        jPanel6.add(jButton5);

        jButton6.setText("Eliminar");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) { eliminarAsignacion(); }
        });
        jPanel6.add(jButton6);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 392, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 606, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(92, Short.MAX_VALUE))
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Asignación de Docentes", jPanel4);

        jLabel5.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("GESTIÓN Y REGISTRO DE ASIGNATURAS");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaGestionAsignaturas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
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
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    // End of variables declaration//GEN-END:variables
}
