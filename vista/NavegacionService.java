package vista;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class NavegacionService implements INavegacionListener {
    
    private final JFrame ventanaActual;
    
    public NavegacionService(JFrame ventanaActual) {
        this.ventanaActual = ventanaActual;
    }
    
    @Override
    public void irAInicio() {
        navegarA(new VentanaPrincipal());
    }
    
    @Override
    public void salir() {
        int respuesta = JOptionPane.showConfirmDialog(
            ventanaActual, 
            "¿Está seguro que desea salir del sistema?", 
            "Confirmar salida", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (respuesta == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    @Override
    public void abrirUsuarios() {
        navegarA(new VentanaGestionUsuarios());
    }
    
    @Override
    public void abrirAsignaturas() {
        navegarA(new VentanaGestionAsignaturas());
    }
    
    @Override
    public void abrirNotas() {
        navegarA(new VentanaGestionCalificaciones());
    }
    
    @Override
    public void abrirMatriculas() {
        navegarA(new VentanaMatriculas());
    }
    
    @Override
    public void abrirConsultasyReportes() {
        navegarA(new VentanaConsultasyReportes());
    }

    private void navegarA(JFrame nuevaVentana) {
        ventanaActual.dispose();
        nuevaVentana.setLocationRelativeTo(null);
        nuevaVentana.setVisible(true);
    }
}
