# Restaurante Hornito de Lonquén

Aplicación de escritorio para gestionar las comandas del restaurante, desarrollada en Java con JavaFX y MySQL para la Evaluación Parcial 3 de DSY1102.

## Funcionalidades

- Registrar pedidos de tres tipos: empanadas, platos a la carta y postres caseros.
- Listar las comandas con su detalle, estado y total en pesos chilenos.
- Avanzar el estado: `Ingresado → En cocina → Listo para servir → Entregado`.
- Eliminar pedidos, con confirmación previa.

### Precios

El total se calcula en la aplicación y no se guarda en la base de datos.

| Tipo | Precio unitario | Recargo por unidad |
|---|---|---|
| Empanada | $2.500 | $500 con masa de hoja |
| Plato a la carta | $10.000 | $2.000 con agregado |
| Postre casero | $3.000 | $1.000 en porción grande |

### Reglas de negocio

- El código de comanda es único y tiene el formato `A1`, `A2`, … (máximo 10 caracteres). Se puede escribir en minúscula.
- La cantidad va de 1 a 10 y la mesa de 1 a 25.
- Cada cliente (nombre y mesa) puede tener como máximo 3 pedidos en total.
- Capacidad máxima de unidades no entregadas: 25 empanadas, 12 platos a la carta y 10 postres caseros.

## Requisitos

- **JDK 21** o superior, con la variable `JAVA_HOME` configurada.
- **MySQL** o MariaDB en `localhost:3306` (por ejemplo, el de **XAMPP**), con usuario `root` sin clave.
- **Maven Wrapper**, incluido en el proyecto: no es necesario instalar Maven. La primera ejecución requiere internet para descargar Maven y las dependencias.

## Base de datos

> [!WARNING]
> El script **elimina y vuelve a crear** la base de datos `hornito_lonquen`. Se pierden todos los datos que tenga. Respáldala antes si quieres conservarlos.

### Opción A: phpMyAdmin

1. Abre el panel de XAMPP e inicia **Apache** y **MySQL**.
2. Entra a <http://localhost/phpmyadmin>.
3. Abre la pestaña **Importar**, sin seleccionar ninguna base de datos.
4. Elige el archivo `sql/hornito_lonquen.sql`.
5. Presiona **Importar**.

### Opción B: línea de comandos

Con MySQL iniciado, desde la raíz del proyecto:

```powershell
C:\xampp\mysql\bin\mysql.exe -u root -e "source sql/hornito_lonquen.sql"
```

El script crea las tablas y un pedido de ejemplo de cada tipo.

### Modelo de datos

![Diagrama MER de hornito_lonquen](docs/diagrama-mer.png)

Para usar otro usuario, clave o puerto, edita `src/main/java/com/fabian/evaluacionpoojavafxmysql/db/ConexionDB.java`.

## Ejecución

Con MySQL iniciado, en Windows:

```powershell
./mvnw.cmd clean javafx:run
```

En Linux o macOS se usa `./mvnw clean javafx:run`.

Si MySQL está apagado, la aplicación lo avisa y permite reintentar.

## Pruebas

```powershell
./mvnw.cmd test
```

Las pruebas verifican los totales y los límites por cliente y de capacidad. Usan un repositorio en memoria, así que no necesitan MySQL.

## Arquitectura

```
Vista (FXML) → Controller → Service → Repository → DAO → MySQL
```

```
src/main/java/com/fabian/evaluacionpoojavafxmysql/
├── Launcher.java     Punto de entrada
├── MainApp.java      Arma las capas y abre la ventana
├── controller/       Eventos de la pantalla
├── service/          Reglas de negocio
├── repository/       Acceso a los datos que usa el servicio
├── dao/              SQL con PreparedStatement y transacciones
├── db/               Conexión a MySQL
├── model/            Clientes, pedidos y enumeraciones
└── exception/        Errores de negocio y de persistencia

src/main/resources/com/fabian/evaluacionpoojavafxmysql/
├── pedidos.fxml      Pantalla principal
└── style.css         Tema visual

src/test/java/        Pruebas con JUnit 5
sql/                  Script de la base de datos
docs/                 Diagrama MER
```
