package com.fabian.evaluacionpoojavafxmysql.controller;

import com.fabian.evaluacionpoojavafxmysql.exception.PersistenciaException;
import com.fabian.evaluacionpoojavafxmysql.exception.ReglaNegocioException;
import com.fabian.evaluacionpoojavafxmysql.model.*;
import com.fabian.evaluacionpoojavafxmysql.service.PedidoService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class PedidoController {
    private static final NumberFormat FORMATO_MILES =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private final PedidoService servicio;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtPreparacion;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private ComboBox<TipoPedido> cmbTipo;
    @FXML private TextField txtCliente;
    @FXML private Spinner<Integer> spnMesa;

    @FXML private VBox boxEmpanada;
    @FXML private ComboBox<TipoMasa> cmbTipoMasa;
    @FXML private ComboBox<Relleno> cmbRelleno;
    @FXML private VBox boxPlato;
    @FXML private ComboBox<PreparacionBase> cmbPreparacionBase;
    @FXML private ComboBox<Agregado> cmbAgregado;
    @FXML private VBox boxPostre;
    @FXML private ComboBox<VariedadPostre> cmbVariedad;
    @FXML private ComboBox<TamanoPorcion> cmbTamano;

    @FXML private TableView<Pedido> tblPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, Integer> colMesa;
    @FXML private TableColumn<Pedido, TipoPedido> colTipo;
    @FXML private TableColumn<Pedido, String> colPreparacion;
    @FXML private TableColumn<Pedido, String> colDetalle;
    @FXML private TableColumn<Pedido, Integer> colCantidad;
    @FXML private TableColumn<Pedido, Modalidad> colModalidad;
    @FXML private TableColumn<Pedido, EstadoPedido> colEstado;
    @FXML private TableColumn<Pedido, Integer> colTotal;

    @FXML private Label lblTotal;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @FXML
    private void initialize() {
        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10));
        spnMesa.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 25));

        cargarOpciones(cmbModalidad, Modalidad.values());
        cargarOpciones(cmbTipo, TipoPedido.values());
        cargarOpciones(cmbTipoMasa, TipoMasa.values());
        cargarOpciones(cmbRelleno, Relleno.values());
        cargarOpciones(cmbPreparacionBase, PreparacionBase.values());
        cargarOpciones(cmbAgregado, Agregado.values());
        cargarOpciones(cmbVariedad, VariedadPostre.values());
        cargarOpciones(cmbTamano, TamanoPorcion.values());

        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> mostrarPanel(tipo));
        mostrarPanel(cmbTipo.getValue());

        configurarColumnas();
        tblPedidos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, pedido) -> actualizarBotones(pedido));
        actualizarTotal(List.of());
    }

    /** Recarga la tabla desde la base de datos. */
    public void cargarPedidos() {
        List<Pedido> pedidos = servicio.listarPedidos();
        tblPedidos.getSelectionModel().clearSelection();
        tblPedidos.setItems(FXCollections.observableArrayList(pedidos));
        tblPedidos.sort(); // conserva el orden que haya elegido el usuario
        actualizarTotal(pedidos);
    }

    @FXML
    private void registrar() {
        ejecutar(() -> {
            Pedido pedido = crearPedido();
            servicio.registrarPedido(pedido);
            limpiar();
            cargarPedidos();
        });
    }

    @FXML
    private void avanzarEstado() {
        Pedido seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        String codigo = seleccionado.getCodigoComanda();
        ejecutar(() -> {
            servicio.avanzarEstado(codigo);
            cargarPedidos();
            seleccionar(codigo);
        });
    }

    @FXML
    private void eliminar() {
        Pedido seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + seleccionado.getCodigoComanda() + " de "
                        + seleccionado.getCliente() + "? Esta acción no se puede deshacer.");
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        prepararDialogo(confirmacion);
        if (confirmacion.showAndWait().filter(ButtonType.OK::equals).isEmpty()) {
            return;
        }
        ejecutar(() -> {
            servicio.eliminarPedido(seleccionado.getCodigoComanda());
            cargarPedidos();
        });
    }

    @FXML
    private void limpiar() {
        txtCodigo.clear();
        txtPreparacion.clear();
        txtCliente.clear();
        spnCantidad.getValueFactory().setValue(1);
        spnMesa.getValueFactory().setValue(1);
        for (ComboBox<?> combo : List.of(cmbModalidad, cmbTipo, cmbTipoMasa, cmbRelleno,
                cmbPreparacionBase, cmbAgregado, cmbVariedad, cmbTamano)) {
            combo.getSelectionModel().selectFirst();
        }
        tblPedidos.getSelectionModel().clearSelection();
        txtCodigo.requestFocus();
    }

    private Pedido crearPedido() {
        String codigo = txtCodigo.getText().trim().toUpperCase(Locale.ROOT);
        String preparacion = txtPreparacion.getText();
        int cantidad = spnCantidad.getValue();
        Modalidad modalidad = cmbModalidad.getValue();
        Cliente cliente = new Cliente(txtCliente.getText(), spnMesa.getValue());

        return switch (cmbTipo.getValue()) {
            case EMPANADA -> new Empanada(codigo, preparacion, cantidad, modalidad, cliente,
                    cmbTipoMasa.getValue(), cmbRelleno.getValue());
            case PLATO_CARTA -> new PlatoCarta(codigo, preparacion, cantidad, modalidad, cliente,
                    cmbPreparacionBase.getValue(), cmbAgregado.getValue());
            case POSTRE_CASERO -> new PostreCasero(codigo, preparacion, cantidad, modalidad, cliente,
                    cmbVariedad.getValue(), cmbTamano.getValue());
        };
    }

    /** Ejecuta una acción y muestra sus errores sin cerrar la aplicación. */
    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (ReglaNegocioException e) {
            avisar(Alert.AlertType.WARNING, "No se puede completar", e.getMessage());
        } catch (PersistenciaException e) {
            avisar(Alert.AlertType.ERROR, "Error de base de datos",
                    e.getMessage() + "\n\nVerifica que MySQL esté encendido en XAMPP.");
        }
    }

    private void avisar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        prepararDialogo(alerta);
        alerta.showAndWait();
    }

    /** Los diálogos son ventanas aparte: hay que pasarles el estilo de la pantalla. */
    private void prepararDialogo(Alert dialogo) {
        dialogo.initOwner(tblPedidos.getScene().getWindow());
        dialogo.getDialogPane().getStylesheets()
                .addAll(tblPedidos.getScene().getRoot().getStylesheets());
    }

    private <T> void cargarOpciones(ComboBox<T> combo, T[] opciones) {
        combo.getItems().setAll(opciones);
        combo.getSelectionModel().selectFirst();
    }

    private void mostrarPanel(TipoPedido tipo) {
        alternar(boxEmpanada, tipo == TipoPedido.EMPANADA);
        alternar(boxPlato, tipo == TipoPedido.PLATO_CARTA);
        alternar(boxPostre, tipo == TipoPedido.POSTRE_CASERO);
    }

    private void alternar(VBox panel, boolean mostrar) {
        panel.setVisible(mostrar);
        panel.setManaged(mostrar);
    }

    private void configurarColumnas() {
        columna(colCodigo, Pedido::getCodigoComanda);
        columna(colCliente, p -> p.getCliente().getNombreCompleto());
        columna(colMesa, p -> p.getCliente().getNumeroMesa());
        columna(colTipo, Pedido::getTipo);
        columna(colPreparacion, Pedido::getNombrePreparacion);
        columna(colDetalle, Pedido::getDetalle);
        columna(colCantidad, Pedido::getCantidad);
        columna(colModalidad, Pedido::getModalidad);
        columna(colEstado, Pedido::getEstado);
        columna(colTotal, Pedido::calcularTotal);

        // A2 va antes que A10.
        colCodigo.setComparator((a, b) -> a.length() != b.length()
                ? Integer.compare(a.length(), b.length()) : a.compareTo(b));

        colTotal.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer total, boolean vacia) {
                super.updateItem(total, vacia);
                setText(vacia || total == null ? null : formatearPesos(total));
            }
        });
        colTotal.getStyleClass().add("columna-total");

        colEstado.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoPedido estado, boolean vacia) {
                super.updateItem(estado, vacia);
                getStyleClass().removeIf(clase -> clase.startsWith("estado-"));
                if (vacia || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado.getEtiqueta());
                getStyleClass().add(claseDeEstado(estado));
            }
        });
    }

    private static String claseDeEstado(EstadoPedido estado) {
        return switch (estado) {
            case INGRESADO -> "estado-ingresado";
            case EN_COCINA -> "estado-en-cocina";
            case LISTO_PARA_SERVIR -> "estado-listo";
            case ENTREGADO -> "estado-entregado";
        };
    }

    private <T> void columna(TableColumn<Pedido, T> columna, Function<Pedido, T> valor) {
        columna.setCellValueFactory(celda -> new ReadOnlyObjectWrapper<>(valor.apply(celda.getValue())));
    }

    private void actualizarBotones(Pedido pedido) {
        btnAvanzar.setDisable(pedido == null || pedido.getEstado() == EstadoPedido.ENTREGADO);
        btnEliminar.setDisable(pedido == null);
    }

    private void actualizarTotal(List<Pedido> pedidos) {
        int total = pedidos.stream().mapToInt(Pedido::calcularTotal).sum();
        lblTotal.setText("Total de las comandas: " + formatearPesos(total));
    }

    private void seleccionar(String codigo) {
        tblPedidos.getItems().stream()
                .filter(p -> p.getCodigoComanda().equals(codigo))
                .findFirst()
                .ifPresent(tblPedidos.getSelectionModel()::select);
    }

    private static String formatearPesos(int monto) {
        return "$" + FORMATO_MILES.format(monto);
    }
}
