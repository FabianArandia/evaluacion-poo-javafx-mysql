package com.fabian.evaluacionpoojavafxmysql;

import com.fabian.evaluacionpoojavafxmysql.controller.PedidoController;
import com.fabian.evaluacionpoojavafxmysql.dao.ClienteDAO;
import com.fabian.evaluacionpoojavafxmysql.dao.ClienteDAOMySQL;
import com.fabian.evaluacionpoojavafxmysql.dao.PedidoDAO;
import com.fabian.evaluacionpoojavafxmysql.dao.PedidoDAOMySQL;
import com.fabian.evaluacionpoojavafxmysql.exception.PersistenciaException;
import com.fabian.evaluacionpoojavafxmysql.repository.PedidoRepository;
import com.fabian.evaluacionpoojavafxmysql.repository.PedidoRepositoryImpl;
import com.fabian.evaluacionpoojavafxmysql.service.PedidoService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Los DAO obtienen sus conexiones desde ConexionDB.
        ClienteDAO clienteDAO = new ClienteDAOMySQL();
        PedidoDAO pedidoDAO = new PedidoDAOMySQL(clienteDAO);
        PedidoRepository repositorio = new PedidoRepositoryImpl(pedidoDAO, clienteDAO);
        PedidoService servicio = new PedidoService(repositorio);

        FXMLLoader cargador = new FXMLLoader(MainApp.class.getResource("pedidos.fxml"));
        cargador.setControllerFactory(clase -> new PedidoController(servicio));
        Scene escena = new Scene(cargador.load(), 1280, 720);

        stage.setTitle("Hornito de Lonquén - Comandas");
        stage.setScene(escena);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaximized(true); // la tabla tiene diez columnas
        stage.show();

        cargarDatosIniciales(stage, cargador.getController());
    }

    /** Si MySQL está apagado, permite encenderlo y reintentar sin reiniciar la aplicación. */
    private void cargarDatosIniciales(Stage stage, PedidoController controlador) {
        while (true) {
            try {
                controlador.cargarPedidos();
                return;
            } catch (PersistenciaException e) {
                ButtonType reintentar = new ButtonType("Reintentar", ButtonBar.ButtonData.OK_DONE);
                ButtonType salir = new ButtonType("Salir", ButtonBar.ButtonData.CANCEL_CLOSE);
                Alert alerta = new Alert(Alert.AlertType.ERROR,
                        "No fue posible leer la base de datos hornito_lonquen.\n\n"
                                + "Abre XAMPP, inicia MySQL y presiona Reintentar.",
                        reintentar, salir);
                alerta.setTitle("Sin conexión");
                alerta.setHeaderText("No hay conexión con MySQL");
                alerta.initOwner(stage);
                alerta.getDialogPane().getStylesheets().addAll(stage.getScene().getRoot().getStylesheets());
                if (alerta.showAndWait().orElse(salir) != reintentar) {
                    Platform.exit();
                    return;
                }
            }
        }
    }
}
