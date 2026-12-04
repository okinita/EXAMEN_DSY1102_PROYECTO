package com.commission.cl.commission.controller;

import com.commission.cl.commission.DAO.*;
import com.commission.cl.commission.model.detalle.CategoriaClasificacion;
import com.commission.cl.commission.model.detalle.FormatoArchivo;
import com.commission.cl.commission.model.detalle.FormatoLienzo;
import com.commission.cl.commission.model.detalle.OpcionClasificacion;
import com.commission.cl.commission.model.pago.MetodoPago;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.sql.SQLException;

public class ConfiguracionController {
    // CONFIGURACION CLASIFICACION Y OPCIONES
    @FXML
    private Button btnAgregarCategoria;

    @FXML
    private Button btnEliminarCategoria;

    @FXML
    private Button btnEliminarOpcion;

    @FXML
    private Button btnGuardarOpcion;

    @FXML
    private Button btnLimpiarOpcion;


    @FXML
    private TableColumn<OpcionClasificacion, String> colDescripcion;

    @FXML
    private TableColumn<OpcionClasificacion, Double> colMultiplicador;

    @FXML
    private TableColumn<OpcionClasificacion, Double> colPrecioFijo;

    @FXML
    private Label lblCategoriaSeleccionada;

    @FXML
    private ListView<CategoriaClasificacion> listCategorias;

    @FXML
    private TabPane tabPaneConfig;

    @FXML
    private TableView<OpcionClasificacion> tablaOpciones;

    @FXML
    private TextField txtDescOpcion;

    @FXML
    private TextField txtMultiplicador;

    @FXML
    private TextField txtNuevaCategoria;

    @FXML
    private TextField txtPrecioFijo;

    //DAOS
    private final CatalogoDAO catDao = new CatalogoDAO();
    private final OpcionClasificacionDAO opDao = new OpcionClasificacionDAO();
    private final FormatoArchivoDAO archivoDao = new FormatoArchivoDAO();
    private final LienzoDAO lienzoDao = new LienzoDAO();
    private final MetodoPagoDAO pagoDao = new MetodoPagoDAO();

    private CategoriaClasificacion categoriaActiva;
    private OpcionClasificacion opcionEnEdicion;


    // FORMATOS Y PAGOS

    @FXML
    private Button btnAnadirFormato;

    @FXML
    private Button btnAnadirLienzo;

    @FXML
    private Button btnAnadirMetodo;


    @FXML
    private Button btnEliminarFormato;

    @FXML
    private Button btnEliminarLienzo;

    @FXML
    private Button btnEliminarMetodo;


    @FXML
    private ListView<FormatoArchivo> listArchivo;


    @FXML
    private ListView<FormatoLienzo> listLienzo;

    @FXML
    private ListView<MetodoPago> listMetodoPago;


    @FXML
    private TextField txtNuevoFormato;

    @FXML
    private TextField txtNuevoLienzo;

    @FXML
    private TextField txtNuevoMetodo;






    //ss

    @FXML
    private void initialize(){
        cargarCategorias();
        cargarFormatoArchivos();
        cargarLienzos();
        cargarMetodoPagos();
        configurarColumnas();
        listenerConfig();



    }

    private void configurarColumnas() {
        colDescripcion.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getDescOpcion()));
        colPrecioFijo.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getPrecioFijo()));
        colMultiplicador.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getMultiplicador()));
    }
    //LISTENER (Capturador de  evento de seleccion)
    private void  listenerConfig(){
        listCategorias.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) ->
                {
                    categoriaActiva = seleccionada;
                    limpiarOpcion();
                    if (seleccionada != null){
                        lblCategoriaSeleccionada.setText("2. Opciones de : "+ seleccionada.getNombreCategoria());
                        cargarOpcionesCategoria(seleccionada);

                        boolean esSistema = seleccionada.isEsSistema();
                        btnEliminarCategoria.setDisable(esSistema);
                        txtDescOpcion.setDisable(esSistema);
                        btnEliminarOpcion.setDisable(esSistema);
                        btnLimpiarOpcion.setDisable(esSistema);
                    }
                    else{
                        lblCategoriaSeleccionada.setText("2. Opciones de :");
                        tablaOpciones.getItems().clear();
                        btnEliminarCategoria.setDisable(false);
                        txtDescOpcion.setDisable(false);
                        btnEliminarOpcion.setDisable(false);
                        btnLimpiarOpcion.setDisable(false);
                    }


        });

        tablaOpciones.getSelectionModel().selectedItemProperty().addListener((obs,anterior,seleccionada) ->
        {
            opcionEnEdicion = seleccionada;
            if (seleccionada != null){
                txtDescOpcion.setText(seleccionada.getDescOpcion());
                txtMultiplicador.setText(String.valueOf(seleccionada.getMultiplicador()));
                txtPrecioFijo.setText(String.valueOf(seleccionada.getPrecioFijo()));
            }
        });
    }



    // CATEGORIAS

    private void cargarCategorias(){
        try{
            listCategorias.setItems(FXCollections.observableArrayList(catDao.obtenerTodos()));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }

    @FXML
    void anadirCategoria() {

        try {
            String nombre = validarTexto(txtNuevaCategoria);
            CategoriaClasificacion nueva = new CategoriaClasificacion(nombre,false);
            boolean duplicada = listCategorias.getItems().stream()
                    .anyMatch(c -> c.getNombreCategoria().equalsIgnoreCase(nombre));
            if (duplicada){
                mostrarAlerta("Duplicado","Ya existe una categoría con ese nombre");
                return;
            }
            catDao.guardar(nueva);
            txtNuevaCategoria.clear();
            cargarCategorias();

        } catch (IllegalArgumentException e){
            mostrarAlerta("Campo vacío",e.getMessage());
        }
        catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }

    @FXML
    void eliminarCategoria() {
        if (categoriaActiva == null){
            mostrarAlerta("Error: ","Debe seleccionar una categoría para poder eliminarla");
            return;
        }

        try{
            catDao.eliminar(categoriaActiva.getIdCategoria());
            cargarCategorias();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL", "No se puede eliminar esta categoría porque tiene opciones asociadas en comisiones");
        }

    }
    // OPCIONES

    private void cargarOpcionesCategoria(CategoriaClasificacion categoria){
        try{
            tablaOpciones.setItems(FXCollections.observableArrayList(opDao.obtenerPorCategoria(categoria)));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }

    @FXML
    void guardarOpcion() {
        if (categoriaActiva == null){
            mostrarAlerta("Error: ","¡Debe seleccionar una categoría!");
            return;
        }
        if (categoriaActiva.isEsSistema() && opcionEnEdicion == null) {
            mostrarAlerta("Acción no permitida", "No puedes crear nuevas reglas en la categoría del sistema; selecciona una existente para editar sus valores.");
            return;
        }

        try{
            String desc = validarTexto(txtDescOpcion);
            double precioFijo = txtPrecioFijo.getText().isBlank() ? 0.0 : Double.parseDouble(txtPrecioFijo.getText().trim().replace(",", "."));
            double multiplicador = txtMultiplicador.getText().isBlank() ? 1.0  : Double.parseDouble(txtMultiplicador.getText().trim().replace(",", "."));

            if (opcionEnEdicion == null){
                OpcionClasificacion nueva = new OpcionClasificacion(desc, precioFijo,multiplicador,categoriaActiva);
                opDao.guardar(nueva);

            }
            else{
                opcionEnEdicion.setDescOpcion(desc);
                opcionEnEdicion.setPrecioFijo(precioFijo);
                opcionEnEdicion.setMultiplicador(multiplicador);
                opDao.actualizar(opcionEnEdicion);
            }
            limpiarOpcion();
            cargarOpcionesCategoria(categoriaActiva);

        } catch (NumberFormatException e){
            mostrarAlerta("Número inválido", "El Precio Fijo y el Multiplicador deben ser valores numéricos válidos.");
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Dato Invalido",e.getMessage());
        }
        catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }
    @FXML
    void eliminarOpcion() {
        if (opcionEnEdicion == null){
            mostrarAlerta("Error: ","Debes seleccionar una opción para poder eliminarla");
            return;
        }
        try{
            opDao.eliminar(opcionEnEdicion.getIdOpcion());
            limpiarOpcion();
            cargarOpcionesCategoria(categoriaActiva);
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }



    @FXML
    void limpiarOpcion() {
        opcionEnEdicion = null;
        txtDescOpcion.clear();
        txtPrecioFijo.clear();
        txtMultiplicador.clear();
        tablaOpciones.getSelectionModel().clearSelection();

    }

// FORMATOS Y PAGOS

    private void cargarLienzos(){
        try{
            listLienzo.setItems(FXCollections.observableArrayList(lienzoDao.obtenerTodos()));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }
    private void cargarFormatoArchivos(){
        try{
            listArchivo.setItems(FXCollections.observableArrayList(archivoDao.obtenerTodos()));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }
    private void cargarMetodoPagos(){
        try{
            listMetodoPago.setItems(FXCollections.observableArrayList(pagoDao.obtenerTodos()));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }


    @FXML
    void anadirFormato() {

        try{
            String desc = validarTexto(txtNuevoFormato);
            archivoDao.guardar(new FormatoArchivo(desc));
            txtNuevoFormato.clear();
            cargarFormatoArchivos();
        }catch (IllegalArgumentException e){
            mostrarAlerta("Campo vacío",e.getMessage());
        }
        catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }

    @FXML
    void anadirLienzo() {
        try{
            String desc = validarTexto(txtNuevoLienzo);
            lienzoDao.guardar(new FormatoLienzo(desc));
            txtNuevoLienzo.clear();
            cargarLienzos();
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Campo vacío",e.getMessage());
        }catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }

    @FXML
    void anadirMetodo() {
        try{
            String desc = validarTexto(txtNuevoMetodo);
            pagoDao.guardar(new MetodoPago(desc));
            txtNuevoMetodo.clear();
            cargarMetodoPagos();
        } catch (IllegalArgumentException e){
            mostrarAlerta("Campo vacío",e.getMessage());
        }catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }
    }


    @FXML
    void eliminarFormato() {
        FormatoArchivo seleccionado = listArchivo.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarAlerta("Error: ","Debes seleccionar un formato de archivo para poder eliminarlo");
            return;
        }
        try{
            archivoDao.eliminar(seleccionado.getIdFormatoArchivo());
            cargarFormatoArchivos();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }

    @FXML
    void eliminarLienzo() {
        FormatoLienzo seleccionado = listLienzo.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarAlerta("Error: ","Debes seleccionar un formato de lienzo para poder eliminarlo");
            return;
        }
        try {
            lienzoDao.eliminar(seleccionado.getIdLienzo());
            cargarLienzos();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }

    @FXML
    void eliminarMetodo() {
        MetodoPago seleccionado = listMetodoPago.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            mostrarAlerta("Error: ","Debes seleccionar un metodo de pago para poder eliminarlo");
            return;
        }
        try{
            pagoDao.eliminar(seleccionado.getIdMetodoPago());
            cargarMetodoPagos();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }


    //AUXILIARES

    private String validarTexto(TextField campo){
        String texto = campo.getText().trim();
        if(texto.isEmpty()){
            mostrarAlerta("Error","El campo de texto no puede estar vacío ni ser nulo");
        }
        return texto;
    }


    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}

