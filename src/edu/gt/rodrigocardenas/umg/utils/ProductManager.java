package edu.gt.rodrigocardenas.umg.utils;

import edu.gt.rodrigocardenas.umg.api.ProductApi;
import edu.gt.rodrigocardenas.umg.models.Product;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manager para operaciones CRUD de productos con Oracle Database
 * @author Rodrigo Gerardo Cárdenas Monroy
 */
public class ProductManager {
    
    private static final Logger logger = Logger.getLogger(ProductManager.class.getName());
    
    /**
     * Obtiene todos los productos de la base de datos
     * @return Lista de productos
     */
    public static List<Product> obtenerTodosLosProductos() {
        try {
            return getApi().getAll();
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al obtener productos del API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Inserta un nuevo producto en la base de datos
     * @param producto Producto a insertar
     * @return true si se insertó correctamente, false en caso contrario
     */
    public static boolean insertarProducto(Product producto) {
        try {
            // La API genera el ID; ignorar el ID local si es 0
            Product created = getApi().create(producto);
            return created != null && created.getProduct_id() > 0;
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al insertar producto en el API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Actualiza un producto existente en la base de datos
     * @param producto Producto a actualizar
     * @return true si se actualizó correctamente, false en caso contrario
     */
    public static boolean actualizarProducto(Product producto) {
        try {
            return getApi().update(producto);
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al actualizar producto en el API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Elimina un producto de la base de datos por ID
     * @param productId ID del producto a eliminar
     * @return true si se eliminó correctamente, false en caso contrario
     */
    public static boolean eliminarProducto(int productId) {
        try {
            return getApi().deleteById(productId);
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al eliminar producto en el API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Busca productos por ID o nombre
     * @param busqueda Término de búsqueda
     * @return Lista de productos que coinciden con la búsqueda
     */
    public static List<Product> buscarProductos(String busqueda) {
        try {
            return getApi().searchByNameOrId(busqueda);
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al buscar productos en el API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Verifica si un producto existe por ID
     * @param productId ID del producto a verificar
     * @return true si existe, false en caso contrario
     */
    public static boolean existeProducto(int productId) {
        // No hay endpoint específico, resolvemos con listado
        try {
            List<Product> all = getApi().getAll();
            for (Product p : all) {
                if (p.getProduct_id() == productId) return true;
            }
            return false;
        } catch (RuntimeException ex) {
            logger.log(Level.SEVERE, "Error al verificar existencia en el API", ex);
            throw new RuntimeException(UIConstants.CONNECTION_ERROR, ex);
        }
    }
    
    /**
     * Obtiene el siguiente ID disponible para un nuevo producto
     * @return Siguiente ID disponible
     */
    public static int obtenerSiguienteId() {
        // La API suele autogenerar ID; este método ya no es crítico.
        // Se calcula localmente para mostrar un valor tentativo en UI.
        try {
            int max = 0;
            for (Product p : getApi().getAll()) {
                if (p.getProduct_id() > max) max = p.getProduct_id();
            }
            return max + 1;
        } catch (RuntimeException ex) {
            logger.log(Level.WARNING, "No se pudo calcular siguiente ID desde API", ex);
            return 1;
        }
    }
    
    /**
     * Cierra los recursos de base de datos
     * @param rs ResultSet a cerrar
     * @param st Statement a cerrar
     * @param conn Connection a cerrar
     */
    private static ProductApi api;

    private static synchronized ProductApi getApi() {
        if (api == null) {
            api = new ProductApi();
        }
        return api;
    }
}
