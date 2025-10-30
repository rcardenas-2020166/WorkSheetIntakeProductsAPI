package edu.gt.rodrigocardenas.umg.gui.frames;

import edu.gt.rodrigocardenas.umg.models.Product;
import edu.gt.rodrigocardenas.umg.utils.ProductManager;
import edu.gt.rodrigocardenas.umg.utils.ProductTableModel;
import edu.gt.rodrigocardenas.umg.utils.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Frame para la gestión de productos con Oracle Database
 * @author Rodrigo Gerardo Cárdenas Monroy
 */
public class ProductFrame extends JFrame {

    // Componentes principales
    public JPanel mainPanel;
    private JPanel contentPanel;
    private JPanel formPanel;
    private JPanel tablePanel;
    private JPanel searchPanel;
    private JPanel buttonPanel;
    
    // Campos del formulario
    private JTextField nombreField;
    private JTextField precioField;
    private JComboBox<String> estadoComboBox;
    private JTextField searchField;
    
    // Labels de error
    private JLabel nombreErrorLabel;
    private JLabel precioErrorLabel;
    
    // Botones
    private JButton agregarButton;
    private JButton actualizarButton;
    private JButton limpiarButton;
    private JButton buscarButton;
    private JButton refrescarButton;
    
    // Tabla
    private JTable productosTable;
    private ProductTableModel tableModel;
    private JScrollPane tableScrollPane;
    
    // Estado de la aplicación
    private boolean modoEdicion = false;
    private Product productoSeleccionado = null;

    /**
     * Constructor principal
     */
    public ProductFrame() {
        initComponents();
        setupInterface();
    }

    /**
     * Inicializa los componentes básicos
     */
    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión de Productos - Consumo API");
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
        setupTable();
        
        // Cargar datos iniciales
        refrescarTabla();
        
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
        mainPanel.setBorder(new EmptyBorder(0, UIConstants.PADDING, 
                                          UIConstants.PADDING, UIConstants.PADDING));
        
        // No necesitamos header aquí, MainFrame ya tiene uno
        
        // Panel de contenido
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(UIConstants.PADDING, 5));
        contentPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        
        // Panel del formulario
        formPanel = createFormPanel();
        
        // Panel de búsqueda
        searchPanel = createSearchPanel();
        
        // Panel de la tabla
        tablePanel = createTablePanel();
        
        // Panel de botones
        buttonPanel = createButtonPanel();
    }
    
    
    /**
     * Crea el panel del formulario
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(UIConstants.PADDING, UIConstants.PADDING, 
                          UIConstants.PADDING, UIConstants.PADDING)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Título del formulario
        JLabel formTitle = new JLabel("Información del Producto");
        formTitle.setFont(UIConstants.SUBTITLE_FONT);
        formTitle.setForeground(UIConstants.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(formTitle, gbc);
        
        // Campo Nombre (etiqueta arriba)
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        JLabel nombreLabel = new JLabel("Nombre");
        nombreLabel.setFont(UIConstants.BODY_FONT);
        panel.add(nombreLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        nombreField = createStyledTextField(null);
        panel.add(nombreField, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.0;
        nombreErrorLabel = createErrorLabel();
        panel.add(nombreErrorLabel, gbc);
        
        // Campo Precio (etiqueta arriba)
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        JLabel precioLabel = new JLabel("Precio");
        precioLabel.setFont(UIConstants.BODY_FONT);
        panel.add(precioLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        precioField = createStyledTextField(null);
        panel.add(precioField, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 1; gbc.weightx = 0.0;
        precioErrorLabel = createErrorLabel();
        panel.add(precioErrorLabel, gbc);

        // Campo Estado (etiqueta arriba)
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        JLabel estadoLabel = new JLabel("Estado");
        estadoLabel.setFont(UIConstants.BODY_FONT);
        panel.add(estadoLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        estadoComboBox = new JComboBox<>(new String[]{"Activo", "Inactivo"});
        estadoComboBox.setFont(UIConstants.BODY_FONT);
        estadoComboBox.setPreferredSize(new Dimension(UIConstants.FIELD_WIDTH, UIConstants.FIELD_HEIGHT));
        panel.add(estadoComboBox, gbc);
        
        return panel;
    }
    
    /**
     * Crea el panel de búsqueda
     */
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(UIConstants.PADDING, UIConstants.PADDING));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(UIConstants.SMALL_PADDING, UIConstants.PADDING, 
                          UIConstants.SMALL_PADDING, UIConstants.PADDING)
        ));
        
        // Panel superior para el label
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        labelPanel.setBackground(Color.WHITE);
        JLabel searchLabel = new JLabel("Buscar productos:");
        searchLabel.setFont(UIConstants.BODY_FONT);
        labelPanel.add(searchLabel);
        
        // Panel para input y botón alineados horizontalmente
        JPanel inputButtonPanel = new JPanel(new BorderLayout(UIConstants.PADDING, 0));
        inputButtonPanel.setBackground(Color.WHITE);
        
        searchField = createStyledTextField("Buscar por nombre o descripción");
        searchField.setPreferredSize(new Dimension(300, UIConstants.FIELD_HEIGHT));
        searchField.setMinimumSize(new Dimension(200, 40));
        searchField.setMaximumSize(new Dimension(Integer.MAX_VALUE, UIConstants.FIELD_HEIGHT));
        inputButtonPanel.add(searchField, BorderLayout.CENTER);
        
        buscarButton = createStyledButton("Buscar", UIConstants.PRIMARY_COLOR);
        inputButtonPanel.add(buscarButton, BorderLayout.EAST);
        
        panel.add(labelPanel, BorderLayout.NORTH);
        panel.add(inputButtonPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Crea el panel de la tabla
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(UIConstants.PADDING, UIConstants.PADDING, 
                          UIConstants.PADDING, UIConstants.PADDING)
        ));
        
        JLabel tableTitle = new JLabel("Lista de Productos");
        tableTitle.setFont(UIConstants.HEADER_FONT);
        tableTitle.setForeground(UIConstants.PRIMARY_COLOR);
        panel.add(tableTitle, BorderLayout.NORTH);
        
        // Crear tabla
        tableModel = new ProductTableModel();
        productosTable = new JTable(tableModel);
        productosTable.setFont(UIConstants.BODY_FONT);
        productosTable.setRowHeight(35);
        productosTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Configurar renderer para la columna de acciones
        productosTable.getColumnModel().getColumn(4).setCellRenderer(new ActionButtonRenderer());
        
        // Renderer personalizado para todos los headers de la tabla
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                         boolean hasFocus, int row, int column) {
                JLabel label = new JLabel(value.toString());
                label.setHorizontalAlignment(JLabel.CENTER);
                if (column == 4) { // Columna de acciones
                    label.setFont(UIConstants.BODY_FONT.deriveFont(Font.BOLD, UIConstants.BODY_FONT.getSize() - 2));
                } else { // Resto de columnas con fuente ligeramente más grande
                    label.setFont(UIConstants.BODY_FONT.deriveFont(Font.BOLD, UIConstants.BODY_FONT.getSize() + 1));
                }
                label.setForeground(Color.BLACK);
                label.setBackground(UIConstants.BACKGROUND_COLOR);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                return label;
            }
        };
        
        // Aplicar el renderer personalizado a todas las columnas
        for (int i = 0; i < productosTable.getColumnCount(); i++) {
            productosTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        
        // Agregar MouseListener directo para detectar clics en la columna de acciones
        productosTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = productosTable.rowAtPoint(e.getPoint());
                int col = productosTable.columnAtPoint(e.getPoint());
                
                // Si se hace clic en la columna de acciones (columna 4)
                if (col == 4 && row >= 0) {
                    eliminarProducto(row);
                } else if (col >= 0 && col < 4 && row >= 0) {
                    // Seleccionar producto para edición
                    seleccionarProductoParaEdicion(row);
                }
            }
        });
        
        tableScrollPane = new JScrollPane(productosTable);
        tableScrollPane.setPreferredSize(new Dimension(600, 300));
        tableScrollPane.setMinimumSize(new Dimension(400, 200));
        tableScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        panel.add(tableScrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Crea el panel de botones
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, UIConstants.PADDING, UIConstants.PADDING));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR),
            new EmptyBorder(UIConstants.PADDING, UIConstants.PADDING, 
                          UIConstants.PADDING, UIConstants.PADDING)
        ));
        
        agregarButton = createStyledButton("Agregar", UIConstants.SUCCESS_COLOR);
        actualizarButton = createStyledButton("Actualizar", UIConstants.WARNING_COLOR);
        limpiarButton = createStyledButton("Limpiar", UIConstants.SECONDARY_COLOR);
        refrescarButton = createStyledButton("Refrescar", UIConstants.PRIMARY_COLOR);
        
        panel.add(agregarButton);
        panel.add(actualizarButton);
        panel.add(limpiarButton);
        panel.add(refrescarButton);
        
        // Inicialmente deshabilitar el botón actualizar
        actualizarButton.setEnabled(false);
        
        return panel;
    }
    
    /**
     * Organiza los componentes en el layout
     */
    private void layoutComponents() {
        // No agregamos header aquí, MainFrame ya tiene uno
        
        // Panel de contenido con layout horizontal responsive
        contentPanel.setLayout(new BorderLayout(UIConstants.PADDING, UIConstants.PADDING));
        
        // Panel izquierdo para formulario y botones
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BorderLayout(UIConstants.PADDING, UIConstants.PADDING));
        leftPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Panel derecho para búsqueda y tabla
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout(UIConstants.PADDING, UIConstants.PADDING));
        rightPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(tablePanel, BorderLayout.CENTER);
        
        // Agregar paneles al contenido
        contentPanel.add(leftPanel, BorderLayout.WEST);
        contentPanel.add(rightPanel, BorderLayout.CENTER);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Agregar el panel principal al frame
        setContentPane(mainPanel);
    }
    
    /**
     * Configura los manejadores de eventos
     */
    private void setupEventHandlers() {
        // Botón agregar producto
        agregarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarProducto();
            }
        });
        
        // Botón actualizar producto
        actualizarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarProducto();
            }
        });
        
        // Botón limpiar formulario
        limpiarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });
        
        // Botón buscar
        buscarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarProductos();
            }
        });
        
        // Botón refrescar
        refrescarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refrescarTabla();
            }
        });
        
        // Campo de búsqueda con búsqueda en tiempo real
        searchField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarProductos();
            }
        });
    }
    
    /**
     * Configura la tabla
     */
    private void setupTable() {
        // Configurar sorter para la tabla
        TableRowSorter<ProductTableModel> sorter = new TableRowSorter<>(tableModel);
        productosTable.setRowSorter(sorter);
        
        // Configurar renderer para centrar el contenido
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        for (int i = 0; i < productosTable.getColumnCount(); i++) {
            productosTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Configurar ancho de columnas inicial
        productosTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
        productosTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Nombre
        productosTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Precio
        productosTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Estado
        productosTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Acciones
        
        // Hacer que la columna de acciones sea fija
        productosTable.getColumnModel().getColumn(4).setMinWidth(100);
        productosTable.getColumnModel().getColumn(4).setMaxWidth(100);
        productosTable.getColumnModel().getColumn(4).setResizable(false);
        
        // Configurar tabla
        productosTable.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        productosTable.setFillsViewportHeight(true);
        productosTable.setDefaultEditor(Object.class, null);
        
        // Personalizar colores de selección
        productosTable.setSelectionBackground(new Color(240, 248, 255));
        productosTable.setSelectionForeground(Color.BLACK);
        
        // Configurar scroll pane
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    }
    
    /**
     * Agrega un nuevo producto
     */
    private void agregarProducto() {
        try {
            // Validar campos
            if (!validarCampos()) {
                return;
            }
            
            // Crear producto
            String active = "Activo".equals(estadoComboBox.getSelectedItem()) ? "Y" : "N";
            Product producto = new Product(
                0, // ID se genera automáticamente
                nombreField.getText().trim(),
                Float.parseFloat(precioField.getText().trim()),
                active
            );
            
            // Agregar a la base de datos
            if (ProductManager.insertarProducto(producto)) {
                limpiarFormulario();
                refrescarTabla();
                mostrarMensaje("Producto agregado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                mostrarMensaje("Error al agregar el producto", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            mostrarMensaje("Por favor ingrese un valor numérico válido para el precio", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), "Error de validación", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            mostrarMensaje("Error de conexión al API", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Actualiza un producto existente
     */
    private void actualizarProducto() {
        try {
            if (productoSeleccionado == null) {
                mostrarMensaje("Por favor seleccione un producto de la tabla", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validar campos
            if (!validarCampos()) {
                return;
            }
            
            // Actualizar producto
            productoSeleccionado.setName(nombreField.getText().trim());
            productoSeleccionado.setPrice(Float.parseFloat(precioField.getText().trim()));
            productoSeleccionado.setActive("Activo".equals(estadoComboBox.getSelectedItem()) ? "Y" : "N");
            
            // Actualizar en la base de datos
            if (ProductManager.actualizarProducto(productoSeleccionado)) {
                limpiarFormulario();
                refrescarTabla();
                mostrarMensaje("Producto actualizado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                modoEdicion = false;
                actualizarButton.setEnabled(false);
                agregarButton.setEnabled(true);
            } else {
                mostrarMensaje("Error al actualizar el producto", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            mostrarMensaje("Por favor ingrese un valor numérico válido para el precio", "Error de formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), "Error de validación", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            mostrarMensaje("Error de conexión al API", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Valida los campos del formulario
     */
    private boolean validarCampos() {
        boolean valido = true;
        
        // Limpiar errores previos
        limpiarErrores();
        
        // Validar nombre
        if (nombreField.getText().trim().isEmpty()) {
            nombreErrorLabel.setText("Campo requerido");
            nombreErrorLabel.setVisible(true);
            valido = false;
        }
        
        // Validar precio
        try {
            float precio = Float.parseFloat(precioField.getText().trim());
            if (precio < 0) {
                precioErrorLabel.setText("El precio debe ser mayor o igual a 0");
                precioErrorLabel.setVisible(true);
                valido = false;
            }
        } catch (NumberFormatException e) {
            precioErrorLabel.setText("Formato inválido");
            precioErrorLabel.setVisible(true);
            valido = false;
        }
        
        return valido;
    }
    
    /**
     * Limpia el formulario
     */
    private void limpiarFormulario() {
        nombreField.setText("");
        precioField.setText("0.00");
        estadoComboBox.setSelectedIndex(0);
        limpiarErrores();
        
        // Restaurar modo normal
        modoEdicion = false;
        productoSeleccionado = null;
        actualizarButton.setEnabled(false);
        agregarButton.setEnabled(true);
        
        // Establecer foco en el campo nombre
        nombreField.requestFocus();
    }
    
    /**
     * Limpia todos los mensajes de error
     */
    private void limpiarErrores() {
        nombreErrorLabel.setVisible(false);
        precioErrorLabel.setVisible(false);
    }
    
    /**
     * Busca productos
     */
    private void buscarProductos() {
        String busqueda = searchField.getText().trim();
        List<Product> resultados;
        
        if (busqueda.isEmpty()) {
            resultados = ProductManager.obtenerTodosLosProductos();
        } else {
            resultados = ProductManager.buscarProductos(busqueda);
        }
        
        tableModel.setProductos(resultados);
    }
    
    /**
     * Refresca la tabla
     */
    private void refrescarTabla() {
        tableModel.refrescarTabla();
        searchField.setText("");
    }
    
    /**
     * Selecciona un producto para edición
     */
    private void seleccionarProductoParaEdicion(int row) {
        int modelRow = productosTable.convertRowIndexToModel(row);
        productoSeleccionado = tableModel.getProducto(modelRow);
        
        if (productoSeleccionado != null) {
            nombreField.setText(productoSeleccionado.getName());
            precioField.setText(String.valueOf(productoSeleccionado.getPrice()));
            estadoComboBox.setSelectedItem("Y".equals(productoSeleccionado.getActive()) ? "Activo" : "Inactivo");
            
            // Cambiar a modo edición
            modoEdicion = true;
            actualizarButton.setEnabled(true);
            agregarButton.setEnabled(false);
        }
    }
    
    /**
     * Elimina un producto
     */
    private void eliminarProducto(int row) {
        int modelRow = productosTable.convertRowIndexToModel(row);
        Product producto = tableModel.getProducto(modelRow);
        
        if (producto != null) {
            int confirmacion = JOptionPane.showOptionDialog(
                this,
                "¿Está seguro de que desea eliminar este producto?\nProducto: " + producto.getName(),
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"Sí", "No"},
                "No"
            );
            
            if (confirmacion == 0) { // 0 = Sí, 1 = No
                try {
                    if (ProductManager.eliminarProducto(producto.getProduct_id())) {
                        refrescarTabla();
                        mostrarMensaje("Producto eliminado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        mostrarMensaje("Error al eliminar el producto", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    mostrarMensaje("Error de conexión a la base de datos", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    /**
     * Muestra un mensaje al usuario
     */
    private void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }
    
    /**
     * Crea un campo de texto estilizado
     */
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(UIConstants.FIELD_WIDTH, UIConstants.FIELD_HEIGHT));
        field.setMinimumSize(new Dimension(200, 40));
        field.setFont(UIConstants.BODY_FONT);
        
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER_COLOR, 1),
            new EmptyBorder(8, 10, 8, 10)
        ));
        
        if (placeholder != null && !placeholder.isEmpty()) {
            field.setToolTipText(placeholder);
        }
        
        return field;
    }
    
    /**
     * Crea un botón estilizado
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(UIConstants.BUTTON_WIDTH, UIConstants.BUTTON_HEIGHT));
        button.setMinimumSize(new Dimension(100, 35));
        button.setFont(UIConstants.BODY_FONT);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        
        // Efectos hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    /**
     * Crea una etiqueta de error
     */
    private JLabel createErrorLabel() {
        JLabel label = new JLabel("");
        label.setFont(UIConstants.SMALL_FONT);
        label.setForeground(UIConstants.DANGER_COLOR);
        label.setVisible(false);
        return label;
    }
    
    /**
     * Renderer personalizado para la columna de acciones
     */
    private class ActionButtonRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                     boolean hasFocus, int row, int column) {
            JButton button = new JButton("Eliminar");
            
            // Color rojo permanente para el botón eliminar
            Color rojoEliminar = new Color(220, 53, 69); // Rojo más intenso
            button.setBackground(rojoEliminar);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(rojoEliminar.darker(), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
            
            button.setPreferredSize(new Dimension(80, 30));
            button.setFont(UIConstants.BODY_FONT);
            
            button.setSelected(false);
            button.setRolloverEnabled(false);
            button.setEnabled(true);
            button.setVisible(true);
            
            // Asegurar que el color rojo se mantenga siempre
            button.setBackground(rojoEliminar);
            button.setForeground(Color.WHITE);
            
            // Efecto hover personalizado para mantener el rojo
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(rojoEliminar.darker());
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(rojoEliminar);
                }
            });
            
            return button;
        }
    }
}
