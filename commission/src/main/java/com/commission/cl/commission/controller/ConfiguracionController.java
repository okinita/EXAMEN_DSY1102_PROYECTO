package com.commission.cl.commission.controller;

import com.commission.cl.commission.DAO.CatalogoDAO;
import com.commission.cl.commission.DAO.OpcionClasificacionDAO;
import com.commission.cl.commission.model.detalle.CategoriaClasificacion;
import com.commission.cl.commission.model.detalle.OpcionClasificacion;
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

    private final CatalogoDAO catDao = new CatalogoDAO();
    private final OpcionClasificacionDAO opDao = new OpcionClasificacionDAO();

    private CategoriaClasificacion categoriaActiva;
    private OpcionClasificacion opcionEnEdicion;

    @FXML
    private void initialize(){
        cargarCategorias();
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
        String nombre = txtNuevaCategoria.getText().trim();
        if (nombre.isEmpty()){
            System.out.println("NO");
            return;
        }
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
        String desc = txtDescOpcion.getText().trim();
        if (desc.isEmpty()){
            System.out.println("no");
            return;
        }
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

}

