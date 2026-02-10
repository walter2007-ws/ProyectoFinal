package vista;

import controlador.AsignaturaControlador;
import controlador.DocenteControlador;
import controlador.MatriculaControlador;
import controlador.AsignacionDocenteControlador;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Asignatura;
import modelo.Docente;
import modelo.Matricula;
import modelo.AsignacionDocente;
import java.util.List;

public class VentanaConsultasyReportes extends VentanaBase {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaConsultasyReportes.class.getName());

    // Controladores
    private AsignaturaControlador asignaturaControlador;
    private DocenteControlador docenteControlador;
    private MatriculaControlador matriculaControlador;
    private AsignacionDocenteControlador asignacionControlador;

    // Modelos de tabla
    private DefaultTableModel modeloTablaEstudiantesAsignatura;
    private DefaultTableModel modeloTablaAsignaturasDocente;

    // Listas
    private List<Asignatura> listaAsignaturas;
    private List<Docente> listaDocentes;

    public VentanaConsultasyReportes() {
        initComponents();
        inicializar();
    }

    private void inicializar() {
        setLocationRelativeTo(null);

        asignaturaControlador = new AsignaturaControlador();
        docenteControlador = new DocenteControlador();
        matriculaControlador = new MatriculaControlador();
        asignacionControlador = new AsignacionDocenteControlador();

        configurarTablaEstudiantesAsignatura();
        configurarTablaAsignaturasDocente();
        cargarComboAsignaturas();
        cargarComboDocentes();
    }

    private void configurarTablaEstudiantesAsignatura() {
        modeloTablaEstudiantesAsignatura = new DefaultTableModel(
            new Object[]{"Id", "Cédula", "Nombre", "Carrera", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable1.setModel(modeloTablaEstudiantesAsignatura);
    }

    private void configurarTablaAsignaturasDocente() {
        modeloTablaAsignaturasDocente = new DefaultTableModel(
            new Object[]{"Id", "Código", "Nombre", "Créditos", "Departamento", "Carrera"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        jTable2.setModel(modeloTablaAsignaturasDocente);
    }

    private void cargarComboAsignaturas() {
        jComboBox1.removeAllItems();
        jComboBox1.addItem("-- Seleccione Asignatura --");
        listaAsignaturas = asignaturaControlador.listar();
        for (Asignatura a : listaAsignaturas) {
            jComboBox1.addItem(a.getCodigo() + " - " + a.getNombre());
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

    // ========== CONSULTA 1: Estudiantes por Asignatura ==========

    private void buscarEstudiantesPorAsignatura() {
        if (jComboBox1.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una asignatura", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int idx = jComboBox1.getSelectedIndex() - 1;
            Asignatura asignatura = listaAsignaturas.get(idx);

            List<Matricula> matriculas = matriculaControlador.listarPorAsignatura(asignatura.getId());

            modeloTablaEstudiantesAsignatura.setRowCount(0);

            if (matriculas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay estudiantes matriculados en " + asignatura.getNombre(),
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (Matricula m : matriculas) {
                modeloTablaEstudiantesAsignatura.addRow(new Object[]{
                    m.getId(),
                    m.getEstudianteId(),   // se muestra el Id; idealmente cédula si estuviera en el modelo
                    m.getEstudianteNombre(),
                    asignatura.getCarrera(),
                    m.getEstado()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ========== CONSULTA 2: Asignaturas por Docente ==========

    private void buscarAsignaturasPorDocente() {
        if (jComboBox2.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un docente", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int idx = jComboBox2.getSelectedIndex() - 1;
            Docente docente = listaDocentes.get(idx);

            List<AsignacionDocente> asignaciones = asignacionControlador.listarPorDocente(docente.getId());

            modeloTablaAsignaturasDocente.setRowCount(0);

            if (asignaciones.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay asignaturas asignadas al docente " + docente.getNombre(),
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Para cada asignación, buscar datos completos de la asignatura
            for (AsignacionDocente ad : asignaciones) {
                // Buscar en la lista de asignaturas
                Asignatura asignaturaDetalle = null;
                for (Asignatura a : listaAsignaturas) {
                    if (a.getId().equals(ad.getAsignaturaId())) {
                        asignaturaDetalle = a;
                        break;
                    }
                }
                if (asignaturaDetalle != null) {
                    modeloTablaAsignaturasDocente.addRow(new Object[]{
                        asignaturaDetalle.getId(),
                        asignaturaDetalle.getCodigo(),
                        asignaturaDetalle.getNombre(),
                        asignaturaDetalle.getCreditos(),
                        asignaturaDetalle.getDepartamento(),
                        asignaturaDetalle.getCarrera()
                    });
                } else {
                    // Si no se encontró detalle, mostrar lo que tenemos de la asignación
                    modeloTablaAsignaturasDocente.addRow(new Object[]{
                        ad.getAsignaturaId(), "-", ad.getAsignaturaNombre(), "-", "-", "-"
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton2 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel1.setText("Asignatura:");
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Asignatura --"}));

        jButton1.setText("Buscar");
        jButton1.addActionListener(evt -> buscarEstudiantesPorAsignatura());

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(57, 57, 57)
                .addComponent(jButton1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(jButton1)))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jScrollPane1.setBackground(new java.awt.Color(245, 245, 220));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Cédula", "Nombre", "Carrera", "Estado"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 775, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 284, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Listado de Estudiantes por Asignatura", jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel2.setText("Docente:");
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione Docente --"}));

        jButton2.setText("Buscar");
        jButton2.addActionListener(evt -> buscarAsignaturasPorDocente());

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(57, 57, 57)
                .addComponent(jButton2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(13, 13, 13)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(jButton2)))
                .addContainerGap(35, Short.MAX_VALUE))
        );

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"Id", "Código", "Nombre", "Créditos", "Departamento", "Carrera"}
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane2.setViewportView(jTable2);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 775, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 284, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Listado de Asignaturas por Docente", jPanel2);

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("CONSULTAS Y REPORTES");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaConsultasyReportes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    // End of variables declaration//GEN-END:variables
}
