package edu.gt.rodrigocardenas.umg;

import edu.gt.rodrigocardenas.umg.gui.frames.MainFrame;
import edu.gt.rodrigocardenas.umg.api.ProductApi;

import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase principal para el sistema de gestión de productos consumiendo API
 * @author Rodrigo Gerardo Cárdenas Monroy
 */
public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Configurar Look and Feel del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            logger.log(Level.WARNING, "No se pudo establecer el Look and Feel del sistema", e);
        }
        
        if (!verificarConexionAPI()) {
            JOptionPane.showMessageDialog(null, 
                "No se puede conectar al API de productos.\n" +
                "Verifique que el servicio esté ejecutándose en http://localhost:8081 y que el endpoint /api/products responda.",
                "Error de Conexión al API", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new MainFrame();
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Error al iniciar la aplicación", e);
                    JOptionPane.showMessageDialog(null, 
                        "Error al iniciar la aplicación: " + e.getMessage(),
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
    
    private static boolean verificarConexionAPI() {
        try {
            ProductApi api = new ProductApi();
            api.getAll(); // llamada simple; lanzará excepción si no hay API
            return true;
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Error al verificar conexión al API", ex);
            return false;
        }
    }

}
