package com.commission.cl.commission.controller;

import com.commission.cl.commission.dao.ClienteDAO;
import com.commission.cl.commission.dao.ComisionDAO;
import com.commission.cl.commission.SceneManager;
import com.commission.cl.commission.model.record.DatosComisiones;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.comision.Comision;
import com.commission.cl.commission.model.enums.EstadoComision;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


public class CommController {

    @FXML
    private Button btnAgregarComision;

    @FXML
    private Button btnEditarPedido;

    @FXML
    private Button btnEliminarComision;

    @FXML
    private Button btnGestionPagos;

    @FXML
    private ComboBox<Cliente> cmbFiltroCliente;

    @FXML
    private ComboBox<EstadoComision> cmbFiltroEstado;

    @FXML
    private ComboBox<String> cmbFiltroTipo;

    @FXML
    private TableColumn<Comision, String> colCliente;

    @FXML
    private TableColumn<Comision, LocalDate> colEntrega;

    @FXML
    private TableColumn<Comision, EstadoComision> colEstado;

    @FXML
    private TableColumn<Comision, String> colId;

    @FXML
    private TableColumn<Comision, String> colPagado;

    @FXML
    private TableColumn<Comision, String> colTipo;

    @FXML
    private TableColumn<Comision, String> colTitulo;

    @FXML
    private TableColumn<Comision, String> colTotal;

    @FXML
    private Label lblActivas;

    @FXML
    private Label lblPorCobrar;

    @FXML
    private TableView<Comision> tablaComisiones;

    @FXML
    private TextField txtBuscar;

    private final ComisionDAO comDao = new ComisionDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final ObservableList<Comision> comisiones = FXCollections.observableArrayList();
    private FilteredList<Comision> listaFiltrada;


    @FXML
    void initialize() {
        configurarColumnas();
        configurarFiltros();
        cargarDatosAsync();


    }

    private void cargarDatosAsync(){
        tablaComisiones.setPlaceholder(new Label("Cargando comisiones..."));

        javafx.concurrent.Task<DatosComisiones> tarea = new javafx.concurrent.Task<>(){



            @Override
            protected DatosComisiones call() throws Exception {
                List<Cliente> clientes = clienteDao.obtenerTodos();
                List<Comision> comisiones = comDao.obtenerTodos();
                return new DatosComisiones(clientes,comisiones);
            }
        };

        tarea.setOnSucceeded(e ->{
            DatosComisiones datos = tarea.getValue();

            Cliente todosClientes = new Cliente("","Todos los clientes","",false);
            ObservableList<Cliente> clientes = FXCollections.observableArrayList();
            clientes.add(todosClientes);
            clientes.addAll(datos.clientes());
            cmbFiltroCliente.setItems(clientes);
            cmbFiltroCliente.getSelectionModel().selectFirst();
            comisiones.setAll(datos.comisiones());
            actualizarResumen();
            tablaComisiones.setPlaceholder(new Label("No hay comisiones registradas"));

        });

        tarea.setOnFailed(e -> {
            tablaComisiones.setPlaceholder(new Label("Error al cargar comisiones"));
            mostrarAlerta("Error", "No se pudieron cargar los datos: " + tarea.getException().getMessage());
        });
        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();
    }


    private void configurarColumnas() {
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdComision()));
        colTitulo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTituloComision()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().getNombreCliente()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoComision()));
        colEntrega.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaEntregaEstimada()));

        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(String.format("$%,.0f USD", cell.getValue().getPrecioHistorico())));
        colPagado.setCellValueFactory(cell -> new SimpleStringProperty(String.format("$%,.0f USD", cell.getValue().getTotalPagado())));

        colEstado.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEstado()));
        colEstado.setCellFactory(columna -> new TableCell<>() {
            private final ComboBox<EstadoComision> comboEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoComision.values()));

            {
                comboEstado.setMaxWidth(Double.MAX_VALUE);
                comboEstado.setOnAction(e -> {
                    Comision com = getTableRow() != null ? getTableRow().getItem() : null;
                    EstadoComision nuevoEstado = comboEstado.getValue();
                    if (com != null && nuevoEstado != null && com.getEstado() != nuevoEstado) {

                        if (nuevoEstado == EstadoComision.TERMINADO && (com.getPrecioHistorico() - com.getTotalPagado()) > 0.01) {
                            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
                            alerta.setTitle("Saldo pendiente");
                            alerta.setHeaderText(String.format("Esta comisión aún tiene $%,.0f USD por cobrar.", (com.getPrecioHistorico() - com.getTotalPagado())));
                            alerta.setContentText("¿Deseas marcarla como Terminada de todas formas?");
                            if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                                comboEstado.setValue(com.getEstado());
                                return;
                            }
                        }
                        try {
                            comDao.actualizarEstado(com.getIdComision(), nuevoEstado);
                            com.setEstado(nuevoEstado);
                            if (nuevoEstado == EstadoComision.TERMINADO) {
                                com.setFechaEntregaFinal(LocalDate.now());
                            }

                            actualizarResumen();
                        } catch (SQLException ex) {
                            mostrarAlerta("Error", "No se pudo actualizar el estado: " + ex.getMessage());
                        }
                    }
                });
            }

            @Override
            protected void updateItem(EstadoComision estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setGraphic(null);
                } else {
                    comboEstado.setValue(estado);
                    setGraphic(comboEstado);
                }
            }
        });
    }

    private void configurarFiltros() {
        listaFiltrada = new FilteredList<>(comisiones, p -> true);
        tablaComisiones.setItems(listaFiltrada);


        cmbFiltroEstado.getItems().setAll((EstadoComision) null);
        cmbFiltroEstado.getItems().addAll(EstadoComision.values());

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos los tipos", "Ilustracion", "Animacion"));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        cmbFiltroCliente.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        Cliente cliSel = cmbFiltroCliente.getValue();
        EstadoComision estSel = cmbFiltroEstado.getValue();
        String tipoSel = cmbFiltroTipo.getValue();
        String busqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase().trim();
        listaFiltrada.setPredicate(com -> {
            boolean okCliente = (cliSel == null || cliSel.getIdCliente().isEmpty() ||
                    com.getCliente().getIdCliente().equals(cliSel.getIdCliente()));

            boolean okEstado = (estSel == null) || com.getEstado() == estSel;

            boolean okTipo = (tipoSel == null || "Todos los tipos".equals(tipoSel)) ||
                    com.getTipoComision().toLowerCase().contains(tipoSel.toLowerCase());

            boolean okTexto = busqueda.isEmpty() || com.getTituloComision().toLowerCase().contains(busqueda) ||
                    com.getIdComision().toLowerCase().contains(busqueda);

            return okCliente && okEstado && okTexto && okTipo;
        });
    }


    private void actualizarResumen() {

        long activas = comisiones.stream().filter(c -> c.getEstado() != EstadoComision.TERMINADO && c.getEstado() != EstadoComision.ANULADO).count();

        double porCobrar = comisiones.stream().filter(c -> c.getEstado() != EstadoComision.ANULADO)
                .mapToDouble(c -> Math.max(0, c.getPrecioHistorico() - c.getTotalPagado())).sum();

        lblActivas.setText("Activas: " + activas);
        lblPorCobrar.setText(String.format("Saldo por cobrar: $%,.0f USD", porCobrar));
    }



    @FXML
    void agregarComision() {
        try {

            if (clienteDao.obtenerTodos().isEmpty()) {
                mostrarAlerta("Sin clientes registrados", "Debes registrar al menos un cliente antes de crear una comisión.");
                return;
            }
            abrirModalFormulario(null);
        } catch (SQLException e) {
        mostrarAlerta("Error", "No se pudo verificar la lista de clientes: " + e.getMessage());
    }

    }

    @FXML
    void editarPedido() {
        Comision sel = tablaComisiones.getSelectionModel().getSelectedItem();
        if(sel == null){
            mostrarAlerta("Sin seleccion","Selecciona una comision de la tabla para poder editar");
            return;
        }
        abrirModalFormulario(sel);



    }

    @FXML
    void eliminarComision() {
        Comision sel = tablaComisiones.getSelectionModel().getSelectedItem();
        if(sel == null){
            mostrarAlerta("Sin seleccion","Selecciona una comision de la tabla para poder eliminar el registro");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar la comisión "+ sel.getIdComision() + "?");
        confirm.setContentText("Se eliminarán también sus abonos,alts y referencias asociadas");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK){
            try{
                comDao.eliminar(sel.getIdComision());
                cargarDatosAsync();
            } catch (SQLException e) {
                mostrarAlerta("Error","No se pudo eliminar: " + e.getMessage());
            }
        }



    }
    private void abrirModalFormulario(Comision commAEditar){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/commission/cl/commission/commform-view.fxml"));
            Parent root = loader.load();

            CommFormController modalController = loader.getController();
            modalController.setComision(commAEditar);
            Scene scene = new Scene(root);
            SceneManager.aplicarEstilos(scene);


            Stage modalStage = new Stage();
            modalStage.setTitle(commAEditar == null ? "Nueva Comisión": "Editar Comisión");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.setScene(scene);
            modalStage.showAndWait();

            cargarDatosAsync();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    private void abrirModalDetallePagos(){
        Comision sel = tablaComisiones.getSelectionModel().getSelectedItem();
        if (sel == null){
            mostrarAlerta("Sin selección", "Selecciona una comisión para gestionar sus abonos y detalles.");
            return;
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/commission/cl/commission/abonoform-view.fxml"));
            Parent root = loader.load();

            AbonoFormController modalController = loader.getController();
            modalController.setComision(sel);
            Scene scene = new Scene(root);
            SceneManager.aplicarEstilos(scene);

            Stage modalStage = new Stage();
            modalStage.setTitle("Abonos y Detalles - "+ sel.getIdComision());
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.setScene(scene);
            modalStage.showAndWait();

            cargarDatosAsync();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}




