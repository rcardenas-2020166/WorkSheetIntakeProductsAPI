## Proyecto: Consumo de API de Productos (Java Swing)

Aplicación de escritorio construida con Java Swing para la gestión de productos consumiendo un API REST. Permite listar, buscar, crear, actualizar y eliminar productos a través de un cliente HTTP basado en `java.net.http`.

### Características principales
- Interfaz de usuario en Java Swing con diseño responsivo básico.
- Operaciones CRUD contra el servicio `http://localhost:8081/api/products`.
- Búsqueda por ID o nombre (filtrado en cliente si no existe endpoint de búsqueda).
- Manejo de errores con mensajes al usuario y logging.

### Requisitos
- JDK 11 o superior (se utiliza `java.net.http`).
- Apache Ant (opcional si se compila por línea de comandos). 
- NetBeans (opcional; el proyecto incluye metadatos `nbproject/`).
- API REST de productos en ejecución en `http://localhost:8081` con el recurso `/api/products`.

### Arquitectura y estructura
- Paquete base: `edu.gt.rodrigocardenas.umg`
  - `api/ProductApi.java`: cliente HTTP para el API de productos.
  - `gui/frames/MainFrame.java`: marco principal y navegación.
  - `gui/frames/ProductFrame.java`: UI de gestión de productos (formulario, tabla, búsqueda).
  - `utils/ProductManager.java`: capa de orquestación de operaciones con el API.
  - `utils/ProductTableModel.java`, `utils/UIConstants.java`: soporte de UI.
  - `models/Product.java`: modelo de dominio del producto.
  - `Main.java`: punto de entrada.
- Construcción: `build.xml` (Ant), `nbproject/` (NetBeans).

### Configuración
- URL base del API: por defecto `http://localhost:8081/api/products`.
  - Definida en `api/ProductApi.java` (constructor sin parámetros).
  - Para cambiarla, edite el valor por defecto o utilice el constructor con `baseUrl` al crear la instancia en `utils/ProductManager` (método `getApi()`).

### Endpoints esperados (servidor externo)
- `GET /api/products` → lista de productos.
- `POST /api/products` → crea producto.
- `PUT /api/products/{id}` → actualiza producto.
- `DELETE /api/products/{id}` → elimina producto.

Estructura JSON manejada por el cliente:
```json
{
  "product_id": number,
  "name": string,
  "price": number,
  "active": "Y" | "N"
}
```

### Cómo ejecutar
1) NetBeans
- Abrir la carpeta del proyecto en NetBeans (detecta `nbproject/`).
- Limpiar y compilar (Clean and Build).
- Ejecutar el proyecto; el `main` es `edu.gt.rodrigocardenas.umg.Main`.

2) Ant (línea de comandos)
- Requisitos: Ant instalado y `JAVA_HOME` apuntando a JDK 11+.
- En la raíz del proyecto:
  - `ant clean`
  - `ant jar` (opcional, según configuración)
  - `ant run` (si el target está disponible en su entorno)

3) IDE alternativo (IntelliJ/Eclipse)
- Importar como proyecto Java existente.
- Asegurar nivel de lenguaje 11+.
- Establecer `Main class`: `edu.gt.rodrigocardenas.umg.Main`.
- Ejecutar.

### Uso
- Al iniciar, la aplicación intenta verificar conexión al API.
- Vista principal: formulario para crear/editar, búsqueda y tabla de productos.
- Acciones:
  - Agregar: valida campos y envía `POST`.
  - Actualizar: requiere seleccionar un registro en la tabla y envía `PUT`.
  - Eliminar: botón "Eliminar" en la tabla por fila que envía `DELETE`.
  - Buscar: filtra resultados por ID o nombre (cliente).
  - Refrescar: recarga desde `GET /api/products`.

### Manejo de errores y logging
- Los errores de red o del API se muestran al usuario mediante diálogos y se registran con `java.util.logging`.
- Mensajes de validación en formulario para nombre y precio.

### Problemas comunes (Troubleshooting)
- No conecta al API al iniciar:
  - Verifique que el servicio corra en `http://localhost:8081` y `GET /api/products` responda 200.
  - Revise firewall/proxy.
  - Asegure JDK 11+ y conectividad local.
- JSON inesperado:
  - El cliente usa un parser mínimo. Asegure que el JSON cumpla el esquema indicado y no contenga cambios estructurales.
- Compilación falla por versión de Java:
  - Ajuste el SDK del proyecto a JDK 11 o superior.

### Desarrollo
- Clases clave para extender:
  - `ProductApi`: agregar manejo de headers, autenticación o nuevos endpoints.
  - `ProductManager`: reglas de negocio y validaciones adicionales.
  - `ProductFrame`: mejoras de UX, paginación, ordenamiento avanzado.

### Licencia
No se ha especificado una licencia. Añada una si es necesario.


