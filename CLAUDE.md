Analiza este proyecto Maven + JavaFX existente (paquete base actual: com.fabian.evaluacionpoojavafxmysql) y construye la solución completa para la Evaluación Parcial 3 (DSY1102 - Restaurante Hornito de Lonquén) aplicando arquitectura en capas (Vista -> Controller -> Service -> Repository -> DAO -> MySQL) y sin guardar el total en la base de datos.

REGLAS DE NEGOCIO Y ESPECIFICACIONES EXACTAS (OBLIGATORIAS):
1. Stack y dependencias:
    - Agrega com.mysql:mysql-connector-j (versión estable 9.1.0 o 8.4.0) en pom.xml y configura module-info.java (requires javafx.controls, javafx.fxml, java.sql, y opens/exports necesarios para que compile sin errores).
    - Elimina los archivos de ejemplo HelloApplication, HelloController y hello-view.fxml una vez que crees las clases reales, dejando Launcher.java apuntando a MainApp.java.

2. Base de datos (crear carpeta sql/ en la raíz y archivo sql/hornito_lonquen.sql):
    - Orden: DROP DATABASE IF EXISTS hornito_lonquen; CREATE DATABASE hornito_lonquen CHARACTER SET utf8mb4; USE hornito_lonquen;
    - Tablas ENGINE=InnoDB con restricciones nombradas (fk_, chk_):
        * cliente: id_cliente (INT PK AUTO_INCREMENT), nombre_completo (VARCHAR(100) NOT NULL), numero_mesa (TINYINT NOT NULL, CHECK 1 a 25), UNIQUE(nombre_completo, numero_mesa).
        * pedido: codigo_comanda (VARCHAR(10) PK), nombre_preparacion (VARCHAR(100) NOT NULL), cantidad (TINYINT NOT NULL, CHECK 1 a 10), modalidad ENUM('LOCAL','LLEVAR'), estado ENUM('INGRESADO','EN_COCINA','LISTO_PARA_SERVIR','ENTREGADO') DEFAULT 'INGRESADO', tipo ENUM('EMPANADA','PLATO_CARTA','POSTRE_CASERO'), id_cliente (INT FK a cliente).
        * empanada: codigo_comanda (PK y FK a pedido ON DELETE CASCADE), tipo_masa ENUM('TRADICIONAL','HOJA','INTEGRAL'), relleno ENUM('PINO_CARNE','QUESO_CAMARON','NAPOLITANA','VEGETARIANA').
        * plato_carta: codigo_comanda (PK y FK a pedido ON DELETE CASCADE), preparacion_base ENUM('PASTEL_CHOCLO','HUMITAS','PLATEADA_HORNO','COSTILLAR'), agregado ENUM('ENSALADA_CHILENA','PAPAS_COCIDAS','SIN_AGREGADO').
        * postre_casero: codigo_comanda (PK y FK a pedido ON DELETE CASCADE), variedad ENUM('MOTE_HUESILLOS','LECHE_ASADA','SOPAIPILLAS_PASADAS'), tamano_porcion ENUM('NORMAL','GRANDE').
    - Incluye al menos 1 registro de prueba por cada tipo de pedido (3 en total) para probar el script desde cero.

3. Modelo OO y Validaciones (paquete model y exception):
    - Excepciones personalizadas: ReglaNegocioException y PersistenciaException.
    - Enums con etiqueta legible: TipoPedido, EstadoPedido (INGRESADO -> EN_COCINA -> LISTO_PARA_SERVIR -> ENTREGADO con método Optional<EstadoPedido> siguiente()), Modalidad, TipoMasa, Relleno, PreparacionBase, Agregado, VariedadPostre, TamanoPorcion.
    - Cliente: id, nombreCompleto (trim, not blank, max 100), numeroMesa (1 a 25).
    - Clase abstracta Pedido: codigoComanda (regex ^A[1-9][0-9]*$), nombrePreparacion (trim, not blank, max 100), cantidad (1 a 10), modalidad, estado (nace en INGRESADO; incluir constructor adicional con estado para reconstruir desde BD), cliente. Métodos: abstract int calcularTotal(), abstract TipoPedido getTipo(), abstract String getDetalle(), void avanzarEstado().
    - Subclases y fórmulas de cálculo exactas (int en pesos chilenos):
        * Empanada: cantidad * (2500 + (tipoMasa == HOJA ? 500 : 0))
        * PlatoCarta: cantidad * (10000 + (agregado != SIN_AGREGADO ? 2000 : 0))
        * PostreCasero: cantidad * (3000 + (tamanoPorcion == GRANDE ? 1000 : 0))

4. Capa DB, DAO y Repository (paquetes db, dao, repository):
    - ConexionDB: URL jdbc:mysql://localhost:3306/hornito_lonquen, usuario root, clave vacía, driver com.mysql.cj.jdbc.Driver.
    - Interfaces ClienteDAO, PedidoDAO y sus implementaciones MySQL usando únicamente PreparedStatement con constantes SQL (sin concatenar strings), transacciones con setAutoCommit(false)/commit/rollback al insertar cliente+pedido+subtabla, LEFT JOIN en listarTodos() reutilizando instancias Cliente en un Map, y lanzando PersistenciaException ante SQLException.
    - Interfaz PedidoRepository y PedidoRepositoryImpl delegando al DAO sin contener SQL.

5. Capa Service (paquete service):
    - PedidoService sin SQL, con validaciones de negocio (ReglaNegocioException):
        * Rechazar codigoComanda duplicado.
        * Buscar cliente existente por nombre y mesa para reutilizar su id.
        * R2: Máximo 3 pedidos totales por cliente.
        * R3: Capacidad máxima activa simultánea (excluyendo estado ENTREGADO), sumando cantidades/porciones: máximo 25 empanadas, 12 platos a la carta y 10 postres caseros. Informar cupo disponible si se excede.

6. Interfaz Gráfica JavaFX (paquete controller y resources/.../pedidos.fxml):
    - Pantalla única ordenada: formulario a la izquierda (txtCodigo, txtPreparacion, spnCantidad 1-10, cmbModalidad, cmbTipo, txtCliente, spnMesa 1-25, paneles dinámicos boxEmpanada, boxPlato, boxPostre ocultando visible y managed según cmbTipo), tabla tblPedidos al centro con todas las columnas (incluyendo detalle y total formateado), lblTotal y botones Registrar, Avanzar estado (deshabilitado si está ENTREGADO), Eliminar (con confirmación) y Limpiar.
    - MainApp inyecta PedidoService al controlador usando FXMLLoader.setControllerFactory y maneja error amigable si MySQL/XAMPP está apagado.

Ejecuta esto paso a paso, crea todos los archivos necesarios y al final corre `mvn clean compile` para verificar que no haya ningún error de compilación.