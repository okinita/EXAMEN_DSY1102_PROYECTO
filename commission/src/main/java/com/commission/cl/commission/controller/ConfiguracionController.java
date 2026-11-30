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
import javafx.scene.control.Button;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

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
    private CheckBox chkEsSistema;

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
                    }
                    else{
                        lblCategoriaSeleccionada.setText("2. Opciones de :");
                        tablaOpciones.getItems().clear();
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
            throw new RuntimeException(e);
        }
    }

    @FXML
    void anadirCategoria() {
        String nombre = validarTexto(txtNuevaCategoria);
        try {
            CategoriaClasificacion nueva = new CategoriaClasificacion(nombre,chkEsSistema.isSelected());
            catDao.guardar(nueva);
            txtNuevaCategoria.clear();
            chkEsSistema.setSelected(false);
            cargarCategorias();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void eliminarCategoria() {
        if (categoriaActiva == null){
            System.out.println("no");
            return;
        }

        try{
            catDao.eliminar(categoriaActiva.getIdCategoria());
            cargarCategorias();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
    // OPCIONES

    private void cargarOpcionesCategoria(CategoriaClasificacion categoria){
        try{
            tablaOpciones.setItems(FXCollections.observableArrayList(opDao.obtenerPorCategoria(categoria)));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void guardarOpcion() {
        if (categoriaActiva == null){
            System.out.println("NO");
            return;
        }
        String desc = validarTexto(txtDescOpcion);
        try{
            double precioFijo = txtPrecioFijo.getText().isBlank() ? 0.0 :
                    Double.parseDouble(txtPrecioFijo.getText().trim());
            double multiplicador = txtMultiplicador.getText().isBlank() ? 1.0  :
                    Double.parseDouble(txtMultiplicador.getText().trim());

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

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }
    @FXML
    void eliminarOpcion() {
        if (opcionEnEdicion == null){
            System.out.println("no");
            return;
        }
        try{
            opDao.eliminar(opcionEnEdicion.getIdOpcion());
            limpiarOpcion();
            cargarOpcionesCategoria(categoriaActiva);
        } catch (SQLException e) {
            throw new RuntimeException(e);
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
            throw new RuntimeException(e);
        }
    }
    private void cargarFormatoArchivos(){
        try{
            listArchivo.setItems(FXCollections.observableArrayList(archivoDao.obtenerTodos()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    private void cargarMetodoPagos(){
        try{
            listMetodoPago.setItems(FXCollections.observableArrayList(pagoDao.obtenerTodos()));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @FXML
    void anadirFormato() {
        String desc = validarTexto(txtNuevoFormato);
        try{
            archivoDao.guardar(new FormatoArchivo(desc));
            txtNuevoFormato.clear();
            cargarFormatoArchivos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void anadirLienzo() {
        String desc = validarTexto(txtNuevoLienzo);
        try{
            lienzoDao.guardar(new FormatoLienzo(desc));
            txtNuevoLienzo.clear();
            cargarLienzos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void anadirMetodo() {
        String desc = validarTexto(txtNuevoMetodo); //METERLO DENTRO DEL TRY Y COLOCAR ILLEGAL -- con todos
        try{
            pagoDao.guardar(new MetodoPago(desc));
            txtNuevoMetodo.clear();
            cargarMetodoPagos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @FXML
    void eliminarFormato() {
        FormatoArchivo seleccionado = listArchivo.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            return;
        }
        try{
            archivoDao.eliminar(seleccionado.getIdFormatoArchivo());
            cargarFormatoArchivos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void eliminarLienzo() {
        FormatoLienzo seleccionado = listLienzo.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            return;
        }
        try {
            lienzoDao.eliminar(seleccionado.getIdLienzo());
            cargarLienzos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void eliminarMetodo() {
        MetodoPago seleccionado = listMetodoPago.getSelectionModel().getSelectedItem();
        if (seleccionado == null){
            return;
        }
        try{
            pagoDao.eliminar(seleccionado.getIdMetodoPago());
            cargarMetodoPagos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }


    //AUXILIARES

    private String validarTexto(TextField campo){
        String texto = campo.getText().trim();
        if(texto.isEmpty()){
            throw new IllegalArgumentException("El campo no puede estar vacío");
        }
        return texto;
    }

}

