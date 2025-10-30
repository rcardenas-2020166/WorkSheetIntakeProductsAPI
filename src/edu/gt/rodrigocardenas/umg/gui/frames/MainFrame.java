package edu.gt.rodrigocardenas.umg.gui.frames;

import edu.gt.rodrigocardenas.umg.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Frame principal que maneja la navegación entre Productos y Proveedores
 * @author Rodrigo Gerardo Cárdenas Monroy
 */
public class MainFrame extends JFrame {

    private JPanel mainPanel;
    private JPanel headerPanel;
    private JPanel contentPanel;
    
    // Navegación eliminada
    
    // Frames de contenido
    private ProductFrame productFrame;
    private Container currentContent;

    /**
     * Constructor principal
     */
    public MainFrame() {
        initComponents();
        setupInterface();
    }

    /**
     * Inicializa los componentes básicos
     */
    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle(UIConstants.APP_TITLE);
        setSize(UIConstants.FRAME_WIDTH, UIConstants.FRAME_HEIGHT);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(UIConstants.MIN_FRAME_WIDTH, UIConstants.MIN_FRAME_HEIGHT));
    }

    /**
     * Configura la interfaz
     */
    private void setupInterface() {
        createComponents();
        layoutComponents();
        setupEventHandlers();
        
        // Mostrar productos por defecto
        mostrarProductos();
        
        // Hacer el frame visible
        setVisible(true);
    }
    
    /**
     * Crea todos los componentes de la interfaz
     */
    private void createComponents() {
        // Panel principal
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(5, UIConstants.PADDING, 
                                          UIConstants.PADDING, UIConstants.PADDING));
        
        // Panel del encabezado
        headerPanel = createHeaderPanel();
        
        // Panel de contenido
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(UIConstants.BACKGROUND_COLOR);
    }
    
    /**
     * Crea el panel del encabezado
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(UIConstants.PRIMARY_COLOR);
        panel.setBorder(new EmptyBorder(UIConstants.PADDING, UIConstants.PADDING, 
                                      UIConstants.PADDING, UIConstants.PADDING));
        
        JLabel titleLabel = new JLabel("Sistema de Gestión de Productos - Consumo de API");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        
        panel.add(titleLabel);
        return panel;
    }
    
    /**
     * Organiza los componentes en el layout
     */
    private void layoutComponents() {
        // Agregar componentes al panel principal
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Agregar el panel principal al frame
        setContentPane(mainPanel);
    }
    
    /**
     * Configura los manejadores de eventos
     */
    private void setupEventHandlers() {
        // No hay eventos de navbar
    }
    
    /**
     * Muestra el frame de productos
     */
    private void mostrarProductos() {
        if (productFrame == null) {
            productFrame = new ProductFrame();
            productFrame.setVisible(false); // No mostrar como frame independiente
        }
        
        contentPanel.removeAll();
        currentContent = productFrame.mainPanel;
        contentPanel.add(currentContent, BorderLayout.CENTER);
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
}
