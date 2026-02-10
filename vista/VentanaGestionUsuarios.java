package vista;

import controlador.EstudianteControlador;
import controlador.DocenteControlador;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Estudiante;
import modelo.Docente;
import java.util.List;
import javax.swing.event.ListSelectionEvent;

public class VentanaGestionUsuarios extends VentanaBase {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaGestionUsuarios.class.getName());
    
    // Controladores
    private EstudianteControlador estudianteControlador;
    private DocenteControlador docenteControlador;
    
    // Modelos de tabla
    private DefaultTableModel modeloTablaEstudiantes;
    private DefaultTableModel modeloTablaDocentes;
    
    // Listas
    private List<Estudiante> listaEstudiantes;
    private List<Docente> listaDocentes;
    
    public VentanaGestionUsuarios() {
        initComponents();
        inicializar();
    }
    
    private void inicializar() {
        setLocationRelativeTo(null);
        
        // Inicializar controladores
        estudianteControlador = new EstudianteControlador();
        docenteControlador = new DocenteControlador();
        
        // Configurar tablas
        configurarTablaEstudiantes();
        configurarTablaDocentes();
        
        // Cargar datos
        cargarTablaEstudiantes();
        cargarTablaDocentes();
        
        // Configurar listeners
        configurarListeners();
    }
    
    private void configurarTablaEstudiantes() {
        modeloTablaEstudiantes = new DefaultTableModel(
            new Object[]{"Id", "Cédula", "Nombres", "Correo", "Carrera"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblestudiante.setModel(modeloTablaEstudiantes);
        tblestudiante.getColumnModel().getColumn(0).setPreferredWidth(50);
    }
    
    private void configurarTablaDocentes() {
        modeloTablaDocentes = new DefaultTableModel(
            new Object[]{"Id", "Cédula", "Nombres", "Correo", "Título"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tbldocente.setModel(modeloTablaDocentes);
        tbldocente.getColumnModel().getColumn(0).setPreferredWidth(50);
    }
    
    private void configurarListeners() {
        // Listener para tabla de estudiantes
        tblestudiante.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosEstudianteSeleccionado();
            }
        });
        
        // Listener para tabla de docentes
        tbldocente.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                cargarDatosDocenteSeleccionado();
            }
        });
    }
    
    // ========== MÉTODOS PARA ESTUDIANTES ==========
    
    private void cargarTablaEstudiantes() {
        modeloTablaEstudiantes.setRowCount(0);
        listaEstudiantes = estudianteControlador.listar();
        
        for (Estudiante e : listaEstudiantes) {
            modeloTablaEstudiantes.addRow(new Object[]{
                e.getId(),
                e.getCedula(),
                e.getNombre(),
                e.getCorreo(),
                e.getCarrera()
            });
        }
    }
    
    private void cargarDatosEstudianteSeleccionado() {
        int fila = tblestudiante.getSelectedRow();
        if (fila == -1) return;
        
        Estudiante e = listaEstudiantes.get(fila);
        txtide.setText(e.getId());
        txtcedulae.setText(e.getCedula());
        txtnombrese.setText(e.getNombre());
        txtcorreoe.setText(e.getCorreo());
        txtcarrera.setText(e.getCarrera());
    }
    
    private boolean validarCamposEstudiante() {
        if (txtcedulae.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cédula es obligatoria", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcedulae.requestFocus();
            return false;
        }
        
        if (txtnombrese.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtnombrese.requestFocus();
            return false;
        }
        
        if (txtcorreoe.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El correo es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcorreoe.requestFocus();
            return false;
        }
        
        if (!txtcorreoe.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "El correo debe contener @", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcorreoe.requestFocus();
            return false;
        }
        
        if (txtcarrera.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La carrera es obligatoria", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcarrera.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void guardarEstudiante() {
        if (!validarCamposEstudiante()) return;
        
        try {
            Estudiante e = new Estudiante(
                txtcedulae.getText().trim(),
                txtnombrese.getText().trim(),
                txtcorreoe.getText().trim(),
                txtcarrera.getText().trim()
            );
            
            estudianteControlador.guardar(e);
            JOptionPane.showMessageDialog(this, "Estudiante guardado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaEstudiantes();
            limpiarCamposEstudiantes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void actualizarEstudiante() {
        int fila = tblestudiante.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un estudiante", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!validarCamposEstudiante()) return;
        
        try {
            Estudiante e = listaEstudiantes.get(fila);
            e.setCedula(txtcedulae.getText().trim());
            e.setNombre(txtnombrese.getText().trim());
            e.setCorreo(txtcorreoe.getText().trim());
            e.setCarrera(txtcarrera.getText().trim());
            
            estudianteControlador.actualizar(e);
            JOptionPane.showMessageDialog(this, "Estudiante actualizado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaEstudiantes();
            limpiarCamposEstudiantes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarEstudiante() {
        int fila = tblestudiante.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un estudiante", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Estudiante e = listaEstudiantes.get(fila);
        
        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de eliminar al estudiante " + e.getNombre() + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                estudianteControlador.eliminar(e.getId());
                JOptionPane.showMessageDialog(this, "Estudiante eliminado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTablaEstudiantes();
                limpiarCamposEstudiantes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void limpiarCamposEstudiantes() {
        txtide.setText("");
        txtcedulae.setText("");
        txtnombrese.setText("");
        txtcorreoe.setText("");
        txtcarrera.setText("");
        txtcedulae.requestFocus();
        tblestudiante.clearSelection();
    }
    
    // ========== MÉTODOS PARA DOCENTES ==========
    
    private void cargarTablaDocentes() {
        modeloTablaDocentes.setRowCount(0);
        listaDocentes = docenteControlador.listar();
        
        for (Docente d : listaDocentes) {
            modeloTablaDocentes.addRow(new Object[]{
                d.getId(),
                d.getCedula(),
                d.getNombre(),
                d.getCorreo(),
                d.getTitulo()
            });
        }
    }
    
    private void cargarDatosDocenteSeleccionado() {
        int fila = tbldocente.getSelectedRow();
        if (fila == -1) return;
        
        Docente d = listaDocentes.get(fila);
        jTextField1.setText(d.getId());
        txtcedulad.setText(d.getCedula());
        txtnombresd.setText(d.getNombre());
        txtcorreod.setText(d.getCorreo());
        txttitulo.setText(d.getTitulo());
    }
    
    private boolean validarCamposDocente() {
        if (txtcedulad.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cédula es obligatoria", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcedulad.requestFocus();
            return false;
        }
        
        if (txtnombresd.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtnombresd.requestFocus();
            return false;
        }
        
        if (txtcorreod.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El correo es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcorreod.requestFocus();
            return false;
        }
        
        if (!txtcorreod.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "El correo debe contener @", "Validación", JOptionPane.WARNING_MESSAGE);
            txtcorreod.requestFocus();
            return false;
        }
        
        if (txttitulo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El título es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txttitulo.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void guardarDocente() {
        if (!validarCamposDocente()) return;
        
        try {
            Docente d = new Docente(
                txtcedulad.getText().trim(),
                txtnombresd.getText().trim(),
                txtcorreod.getText().trim(),
                txttitulo.getText().trim()
            );
            
            docenteControlador.guardar(d);
            JOptionPane.showMessageDialog(this, "Docente guardado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaDocentes();
            limpiarCamposDocentes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void actualizarDocente() {
        int fila = tbldocente.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un docente", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!validarCamposDocente()) return;
        
        try {
            Docente d = listaDocentes.get(fila);
            d.setCedula(txtcedulad.getText().trim());
            d.setNombre(txtnombresd.getText().trim());
            d.setCorreo(txtcorreod.getText().trim());
            d.setTitulo(txttitulo.getText().trim());
            
            docenteControlador.actualizar(d);
            JOptionPane.showMessageDialog(this, "Docente actualizado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarTablaDocentes();
            limpiarCamposDocentes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void eliminarDocente() {
        int fila = tbldocente.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un docente", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Docente d = listaDocentes.get(fila);
        
        int confirmacion = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de eliminar al docente " + d.getNombre() + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                docenteControlador.eliminar(d);
                JOptionPane.showMessageDialog(this, "Docente eliminado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTablaDocentes();
                limpiarCamposDocentes();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void limpiarCamposDocentes() {
        jTextField1.setText("");
        txtcedulad.setText("");
        txtnombresd.setText("");
        txtcorreod.setText("");
        txttitulo.setText("");
        txtcedulad.requestFocus();
        tbldocente.clearSelection();
    }
    
    // ========== CÓDIGO GENERADO POR NETBEANS (KEEP AS IS) ==========
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel5 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        txtide = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        txtcedulae = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtnombrese = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtcorreoe = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtcarrera = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblestudiante = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        btnguardare = new javax.swing.JButton();
        btnactualizare = new javax.swing.JButton();
        btneliminare = new javax.swing.JButton();
        btnlimpiare = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtcedulad = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtnombresd = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtcorreod = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txttitulo = new javax.swing.JTextField();
        jScrollPane = new javax.swing.JScrollPane();
        tbldocente = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnguardard = new javax.swing.JButton();
        btnactualizard = new javax.swing.JButton();
        btneliminard = new javax.swing.JButton();
        btnlimpiard = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setBackground(new java.awt.Color(127, 255, 212));

        jTabbedPane2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        jLabel8.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel8.setText("Id:");

        txtide.setEditable(false);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel1.setText("Cédula:");

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel2.setText("Nombres:");

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel3.setText("Correo:");

        jLabel4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel4.setText("Carrera:");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtide)
                    .addComponent(txtcedulae)
                    .addComponent(txtnombrese)
                    .addComponent(txtcorreoe)
                    .addComponent(txtcarrera))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtide, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtcedulae, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtnombrese, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtcorreoe, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtcarrera, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblestudiante.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Id", "Cédula", "Nombres", "Correo", "Carrera"
            }
        ));
        jScrollPane2.setViewportView(tblestudiante);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        btnguardare.setText("Guardar");
        btnguardare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardareActionPerformed(evt);
            }
        });
        jPanel4.add(btnguardare);

        btnactualizare.setText("Actualizar");
        btnactualizare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnactualizareActionPerformed(evt);
            }
        });
        jPanel4.add(btnactualizare);

        btneliminare.setText("Eliminar");
        btneliminare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminareActionPerformed(evt);
            }
        });
        jPanel4.add(btneliminare);

        btnlimpiare.setText("Limpiar");
        btnlimpiare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnlimpiareActionPerformed(evt);
            }
        });
        jPanel4.add(btnlimpiare);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, 339, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 675, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 281, Short.MAX_VALUE)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jTabbedPane2.addTab("Registro Estudiantes", jPanel5);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel6.setText("Id:");

        jTextField1.setEditable(false);

        jLabel5.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel5.setText("Cédula:");

        jLabel9.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel9.setText("Nombres:");

        jLabel10.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel10.setText("Correo:");

        jLabel11.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel11.setText("Título:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 72, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField1)
                    .addComponent(txtcedulad)
                    .addComponent(txtnombresd)
                    .addComponent(txtcorreod)
                    .addComponent(txttitulo))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtcedulad, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtnombresd, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtcorreod, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txttitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tbldocente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Id", "Cédula", "Nombres", "Correo", "Título"
            }
        ));
        jScrollPane.setViewportView(tbldocente);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        btnguardard.setText("Guardar");
        btnguardard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardardActionPerformed(evt);
            }
        });
        jPanel2.add(btnguardard);

        btnactualizard.setText("Actualizar");
        btnactualizard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnactualizardActionPerformed(evt);
            }
        });
        jPanel2.add(btnactualizard);

        btneliminard.setText("Eliminar");
        btneliminard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminardActionPerformed(evt);
            }
        });
        jPanel2.add(btneliminard);

        btnlimpiard.setText("Limpiar");
        btnlimpiard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnlimpiardActionPerformed(evt);
            }
        });
        jPanel2.add(btnlimpiard);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 339, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 80, Short.MAX_VALUE)
                .addComponent(jScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 675, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane, javax.swing.GroupLayout.DEFAULT_SIZE, 281, Short.MAX_VALUE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jTabbedPane2.addTab("Registro Docentes", jPanel7);

        jLabel7.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("REGISTRO DE USUARIOS");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane2)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane2)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // ========== EVENT HANDLERS ==========
    
    private void btnguardareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardareActionPerformed
        guardarEstudiante();
    }//GEN-LAST:event_btnguardareActionPerformed

    private void btnactualizareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnactualizareActionPerformed
        actualizarEstudiante();
    }//GEN-LAST:event_btnactualizareActionPerformed

    private void btneliminareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminareActionPerformed
        eliminarEstudiante();
    }//GEN-LAST:event_btneliminareActionPerformed

    private void btnlimpiareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlimpiareActionPerformed
        limpiarCamposEstudiantes();
    }//GEN-LAST:event_btnlimpiareActionPerformed

    private void btnguardardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardardActionPerformed
        guardarDocente();
    }//GEN-LAST:event_btnguardardActionPerformed

    private void btnactualizardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnactualizardActionPerformed
        actualizarDocente();
    }//GEN-LAST:event_btnactualizardActionPerformed

    private void btneliminardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminardActionPerformed
        eliminarDocente();
    }//GEN-LAST:event_btneliminardActionPerformed

    private void btnlimpiardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnlimpiardActionPerformed
        limpiarCamposDocentes();
    }//GEN-LAST:event_btnlimpiardActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new VentanaGestionUsuarios().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnactualizard;
    private javax.swing.JButton btnactualizare;
    private javax.swing.JButton btneliminard;
    private javax.swing.JButton btneliminare;
    private javax.swing.JButton btnguardard;
    private javax.swing.JButton btnguardare;
    private javax.swing.JButton btnlimpiard;
    private javax.swing.JButton btnlimpiare;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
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
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTable tbldocente;
    private javax.swing.JTable tblestudiante;
    private javax.swing.JTextField txtcarrera;
    private javax.swing.JTextField txtcedulad;
    private javax.swing.JTextField txtcedulae;
    private javax.swing.JTextField txtcorreod;
    private javax.swing.JTextField txtcorreoe;
    private javax.swing.JTextField txtide;
    private javax.swing.JTextField txtnombresd;
    private javax.swing.JTextField txtnombrese;
    private javax.swing.JTextField txttitulo;
    // End of variables declaration//GEN-END:variables
}
