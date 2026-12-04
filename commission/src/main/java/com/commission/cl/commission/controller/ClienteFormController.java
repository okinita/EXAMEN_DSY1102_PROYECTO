package com.commission.cl.commission.controller;

import com.commission.cl.commission.DAO.ClienteDAO;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.cliente.ClienteRedSocial;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteFormController {

    @FXML
    private Button btnAnadirRed;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardarCliente;

    @FXML
    private Button btnQuitarRed;

    @FXML
    private CheckBox chkVip;

    @FXML
    private ComboBox<ClienteRedSocial> cmbRedSocial;

    @FXML
    private Label lblTituloModal;

    @FXML
    private ListView<ClienteRedSocial> listRedesCliente;

    @FXML
    private TextField txtMail;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtUsernameRed;

    private final ClienteDAO clienteDao = new ClienteDAO();
    private final ObservableList<ClienteRedSocial> redesAgregadas = FXCollections.observableArrayList();
    private Cliente clienteEnEdicion;

    @FXML
    void initialize() throws SQLException {
        listRedesCliente.setItems(redesAgregadas);
        cargarCatalogoRedes();

    }

    public void setCliente(Cliente cliente){
        this.clienteEnEdicion = cliente;

        if (cliente != null){
            lblTituloModal.setText("Actualizar Cliente (" +  cliente.getIdCliente() + ")");
            txtNombre.setText(cliente.getNombreCliente());
            txtMail.setText("No entregado".equals(cliente.getMail()) ? "": cliente.getMail());
            chkVip.setSelected(cliente.isEsVip());
            if (cliente.getRedes() != null){
                redesAgregadas.setAll(cliente.getRedes());
            }
        }
        else {
            lblTituloModal.setText("Nuevo Cliente");
        }

    }

    private void cargarCatalogoRedes() throws SQLException {
        try{
            cmbRedSocial.setItems(FXCollections.observableArrayList(clienteDao.obtenerCatalogoRedes()));
        } catch (SQLException e) {
            mostrarAlerta("Error","No se pudieron cargar las redes sociales: "+ e.getMessage());
        }


    }




    @FXML
    void anadirRed() {
        ClienteRedSocial redSel = cmbRedSocial.getValue();
        String username = txtUsernameRed.getText().trim();
        if (redSel == null || username.isEmpty()){
            mostrarAlerta("Datos Incompletos","Selecciona una red social y escribe el @usuario");
            return;
        }
        // Evitar duplicados
        redesAgregadas.removeIf(r -> r.getIdRedSocial() == redSel.getIdRedSocial());
        redesAgregadas.add(new ClienteRedSocial(redSel.getIdRedSocial(), redSel.getDescripcionRedSocial(), username));

        txtUsernameRed.clear();
        cmbRedSocial.getSelectionModel().clearSelection();



    }
    @FXML
    void quitarRed() {

        ClienteRedSocial sel = listRedesCliente.getSelectionModel().getSelectedItem();
        if (sel != null){
            redesAgregadas.remove(sel);

        }



    }

    @FXML
    void cerrarModal() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();

    }

    @FXML
    void guardarCliente() {

        String nombre = txtNombre.getText().trim();
        if(nombre.isEmpty()){
            mostrarAlerta("Nombre requerido","El nombre no puede estar vacio");
            return;
        }
        String mail = txtMail.getText().trim();
        boolean vip = chkVip.isSelected();
        try{
            if (clienteEnEdicion == null)
            {
               Cliente nuevo = new Cliente(nombre,mail,vip);
               nuevo.setRedes(new ArrayList<>(redesAgregadas));
               clienteDao.guardar(nuevo);
            }
            else{
                clienteEnEdicion.setNombreCliente(nombre);
                clienteEnEdicion.setMail(mail);
                clienteEnEdicion.setEsVip(vip);
                clienteEnEdicion.setRedes(new ArrayList<>(redesAgregadas));
                clienteDao.actualizar(clienteEnEdicion);


            }
            cerrarModal();
        } catch (SQLException e) {
            if("23505".equals(e.getSQLState())){
                mostrarAlerta("Correo duplicado","Ya existe otro cliente registrado con ese correo");
            }
            else{
                mostrarAlerta("Error al guardar",e.getMessage());
            }
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Dato Invalido", e.getMessage());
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
