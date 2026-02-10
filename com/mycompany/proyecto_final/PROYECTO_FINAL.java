package com.mycompany.proyecto_final;

import java.awt.Color;
import javax.swing.UIManager;
import vista.VentanaPrincipal;

/**
 *
 * @author User
 */
public class PROYECTO_FINAL {

    public static void main(String[] args) {

    try {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    } catch (Exception ex) {
        ex.printStackTrace();
    }
    
    java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
        
    }
    
}
