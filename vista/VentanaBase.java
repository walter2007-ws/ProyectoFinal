package vista;

import java.awt.Color;
import javax.swing.JFrame;

public class VentanaBase extends JFrame {
    
    protected MenuFactory menuFactory;
    protected NavegacionService navegacionService;
    
    public VentanaBase() {
        inicializarMenu();
        getContentPane().setBackground(new Color(240,255,255));
    }

    private void inicializarMenu() {

        navegacionService = new NavegacionService(this);

        menuFactory = new MenuFactory(navegacionService);

        setJMenuBar(menuFactory.crearMenuPrincipal());
    }

    protected void configuracionAdicional() {
    }
}