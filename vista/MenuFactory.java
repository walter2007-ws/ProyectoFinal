package vista;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;
import java.awt.event.KeyEvent;
import java.awt.event.InputEvent;

public class MenuFactory {
   
    private static final Color COLOR_FONDO = new Color(204, 255, 204); 
    private static final Color COLOR_TEXTO = new Color(40, 40, 40);
    private static final Font FUENTE_MENU = new Font("Arial", Font.BOLD, 13);
    
    private final INavegacionListener navegacionListener;
    
    public MenuFactory(INavegacionListener listener) {
        this.navegacionListener = listener;
    }
    
    public JMenuBar crearMenuPrincipal() {
        JMenuBar menuBar = new JMenuBar();
        configurarEstilo(menuBar);
        
        menuBar.add(crearMenuSistema());
        menuBar.add(crearMenuGestion());
        menuBar.add(crearMenuMatriculas());
        menuBar.add(crearMenuReportes());
        
        return menuBar;
    }
    
    private JMenu crearMenuSistema() {
        JMenu menu = crearMenu("Sistema");
        
        JMenuItem itemInicio = crearMenuItem("Inicio", KeyEvent.VK_I);
        itemInicio.addActionListener(e -> navegacionListener.irAInicio());
        
        JMenuItem itemSalir = crearMenuItem("Salir", KeyEvent.VK_F4, InputEvent.ALT_DOWN_MASK);
        itemSalir.addActionListener(e -> navegacionListener.salir());
        
        menu.add(itemInicio);
        menu.add(itemSalir);
        
        return menu;
    }
    
    private JMenu crearMenuGestion() {
        JMenu menu = crearMenu("Gestión");
        
        JMenuItem itemUsuarios = crearMenuItem("Usuarios", KeyEvent.VK_U);
        itemUsuarios.addActionListener(e -> navegacionListener.abrirUsuarios());
        
        JMenuItem itemAsignaturas = crearMenuItem("Asignaturas", KeyEvent.VK_A);
        itemAsignaturas.addActionListener(e -> navegacionListener.abrirAsignaturas());
        
        JMenuItem itemNotas = crearMenuItem("Notas", KeyEvent.VK_N);
        itemNotas.addActionListener(e -> navegacionListener.abrirNotas());
        
        menu.add(itemUsuarios);
        menu.add(itemAsignaturas);
        menu.add(itemNotas);
        
        return menu;
    }
    
    private JMenu crearMenuMatriculas() {
        JMenu menu = crearMenu("Matrículas");
        
        JMenuItem itemMatriculas = crearMenuItem("Registrar Matrícula", KeyEvent.VK_M);
        itemMatriculas.addActionListener(e -> navegacionListener.abrirMatriculas());
        
        menu.add(itemMatriculas);
        
        return menu;
    }
    
    private JMenu crearMenuReportes() {
        JMenu menu = crearMenu("Reportes");
        
        JMenuItem itemConsultasyReportes = crearMenuItem("Consultas y Reportes", KeyEvent.VK_C);
        itemConsultasyReportes.addActionListener(e -> navegacionListener.abrirConsultasyReportes());
        
        menu.add(itemConsultasyReportes);

        return menu;
    }

    private JMenu crearMenu(String texto) {
        JMenu menu = new JMenu(texto);
        menu.setFont(FUENTE_MENU);
        menu.setOpaque(true);
        menu.setBackground(COLOR_FONDO);
        menu.setForeground(COLOR_TEXTO);
        return menu;
    }
    
    private JMenuItem crearMenuItem(String texto, int keyCode) {
        return crearMenuItem(texto, keyCode, InputEvent.SHIFT_DOWN_MASK);
    }
    
    private JMenuItem crearMenuItem(String texto, int keyCode, int modifier) {
        JMenuItem item = new JMenuItem(texto);
        item.setFont(FUENTE_MENU);
        item.setAccelerator(KeyStroke.getKeyStroke(keyCode, modifier));
        return item;
    }
    
    private void configurarEstilo(JMenuBar menuBar) {
        menuBar.setBackground(COLOR_FONDO);
        menuBar.setOpaque(true);
    }
}
