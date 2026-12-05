package com.commission.cl.commission.controller;

import com.commission.cl.commission.dao.ClienteDAO;
import com.commission.cl.commission.SceneManager;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.cliente.ClienteRedSocial;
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
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;


public class ClienteController {

    @FXML
    private Button btnActualizar;

    @FXML
    private Button btnAgregar;

    @FXML
    private Button btnEliminar;

    @FXML
    private CheckBox chkSoloVip;

    @FXML
    private TableColumn<Cliente, String> colCliente;

    @FXML
    private TableColumn<Cliente, Integer> colComm;

    @FXML
    private TableColumn<Cliente, String> colId;

    @FXML
    private TableColumn<Cliente, String> colMail;

    @FXML
    private TableColumn<Cliente, String> colRedes;

    @FXML
    private TableColumn<Cliente, String> colVip;

    @FXML
    private TableView<Cliente> tablaClientes;


    @FXML
    private TextField txtBusqueda;

    private final ClienteDAO clienteDao = new ClienteDAO();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;

    @FXML

    void initialize(){
        configurarColumnas();
        configurarFiltros();
        cargarClientes();

    }



    private void configurarColumnas() {
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdCliente()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreCliente()));
        colMail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMail()));
        colVip.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isEsVip() ? "★ Sí" : "No"));
        colComm.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getCantidadComisiones()));


        // COLUMNA REDES CON MENU DESPLEGABLE para ahorrar espacio
        colRedes.setCellFactory(columna -> new TableCell<>() {
            private final MenuButton menuRedes = new MenuButton();
            {
                menuRedes.setMaxWidth(Double.MAX_VALUE);
            }


            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                Cliente cliente = getTableRow().getItem();
                List<ClienteRedSocial> redes = cliente.getRedes();

                if (redes == null || redes.isEmpty()) {
                    setText("Sin redes");
                    setGraphic(null);
                } else {
                    setText(null);
                    menuRedes.getItems().clear();

                    // MUESTRA PRIMERA RED EN BOTON Y EN EL SELECCIONADOR SI HAY MAS
                    ClienteRedSocial primera = redes.get(0);
                    menuRedes.setText(primera.getDescripcionRedSocial() + ": "+ primera.getUsernameRedSocial());
                    menuRedes.setTooltip(new Tooltip("Selecciona una red para copiar su usuario al portapapeles"));
                    menuRedes.setMaxWidth(Double.MAX_VALUE);

                    for (ClienteRedSocial red : redes) {
                        String etiqueta = red.getDescripcionRedSocial() + ": " + red.getUsernameRedSocial();

                        MenuItem opcion = new MenuItem(etiqueta + " 📋");
                        opcion.setOnAction(e -> {
                            ClipboardContent content = new ClipboardContent();
                            content.putString(red.getUsernameRedSocial());
                            Clipboard.getSystemClipboard().setContent(content);
                        });
                        menuRedes.getItems().add(opcion);
                    }
                    setGraphic(menuRedes);
                }
            }
        });
    }

    private void configurarFiltros(){
        clientesFiltrados = new FilteredList<>(clientes, p -> true);
        tablaClientes.setItems(clientesFiltrados);

        txtBusqueda.textProperty().addListener((obs,oldVal,newVal) -> aplicarFiltros());
        chkSoloVip.selectedProperty().addListener((obs,oldVal,newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros(){
        String textoBusqueda = txtBusqueda.getText() == null ?  "" : txtBusqueda.getText().toLowerCase().trim();
        boolean soloVips = chkSoloVip.isSelected();

        clientesFiltrados.setPredicate(cliente -> {
            boolean coincideNombre = cliente.getNombreCliente().toLowerCase().contains(textoBusqueda);
            boolean coincideVips = !soloVips || cliente.isEsVip();
            return coincideNombre && coincideVips;
        });
    }


    private void cargarClientes(){
        try{
            clientes.setAll(clienteDao.obtenerTodos());

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    private void abrirModalCliente(Cliente clienteAEditar){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/commission/cl/commission/clienteform-view.fxml"));
            Parent root = loader.load();

            ClienteFormController modalController = loader.getController();
            modalController.setCliente(clienteAEditar);

            Scene scene = new Scene(root);
            SceneManager.aplicarEstilos(scene);

            Stage modalStage = new Stage();
            modalStage.setTitle(clienteAEditar == null ? "Agregar Cliente": "Actualizar Cliente");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.setScene(scene);
            modalStage.showAndWait();

            cargarClientes();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void actualizarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarAlerta("Sin seleccion","Selecciona un cliente de la tabla para poder continuar");
            return;

        }
        abrirModalCliente(seleccionado);




    }

    @FXML
    void agregarCliente() {
        abrirModalCliente(null);

    }

    @FXML
    void eliminarCliente() {

        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarAlerta("Sin seleccion","Selecciona un cliente de la tabla para poder continuar");
            return;
        }
        try{
            clienteDao.eliminar(seleccionado.getIdCliente());
            cargarClientes();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private void mostrarAlerta(String titulo, String mensaje){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();

    }

}
