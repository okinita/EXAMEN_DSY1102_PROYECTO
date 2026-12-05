package com.commission.cl.commission.controller;

import com.commission.cl.commission.dao.*;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.comision.Animacion;
import com.commission.cl.commission.model.comision.Comision;
import com.commission.cl.commission.model.comision.Ilustracion;
import com.commission.cl.commission.model.detalle.*;
import com.commission.cl.commission.model.enums.EstadoComision;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CommFormController {

    @FXML
    private VBox boxAnimacion;

    @FXML
    private HBox boxIlustracion;

    @FXML
    private Button btnAgregarClas;

    @FXML
    private Button btnAnadirAlt;

    @FXML
    private Button btnAnadirFormato;

    @FXML
    private Button btnCerrar;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnRecalcular;

    @FXML
    private CheckBox chkEsCleanUp;

    @FXML
    private CheckBox chkEsLoop;

    @FXML
    private ComboBox<OpcionClasificacion> cmbClasificacion;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private ComboBox<FormatoArchivo> cmbFormatoArchivo;
    @FXML
    private ComboBox<FormatoLienzo> cmbLienzo;

    @FXML
    private DatePicker dpFechaEntrega;

    @FXML
    private DatePicker dpFechaInicio;

    @FXML
    private Label lblTituloModal;

    @FXML
    private ListView<AltComision> listAlts;

    @FXML
    private ListView<OpcionClasificacion> listClasificaciones;

    @FXML
    private ListView<FormatoArchivo> listFormatoArchivo;

    @FXML
    private RadioButton rbAnimacion;
    @FXML
    private RadioButton rbIlustracion;


    @FXML
    private Spinner<Integer> spnPersonajes;

    @FXML
    private TextField txtDescAlt;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private TextField txtDpi;

    @FXML
    private TextField txtDuracion;

    @FXML
    private TextField txtFps;

    @FXML
    private TextField txtPrecioAlt;

    @FXML
    private TextField txtPrecioFinal;

    @FXML
    private TextField txtTitulo;


    private final ComisionDAO comDao = new ComisionDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final LienzoDAO lienzoDao = new LienzoDAO();
    private final FormatoArchivoDAO archivoDao = new FormatoArchivoDAO();
    private final OpcionClasificacionDAO opcionDao = new OpcionClasificacionDAO();

    private final ObservableList<OpcionClasificacion> classSel = FXCollections.observableArrayList();
    private final ObservableList<FormatoArchivo> archivosSel = FXCollections.observableArrayList();
    private final ObservableList<AltComision> altsSel = FXCollections.observableArrayList();

    private Comision comisionEnEdicion;
    private Map<String, ReglaPrecio> reglasPrecio = new HashMap<>();

    @FXML
    void initialize(){
        spnPersonajes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1,20,1));
        dpFechaInicio.setValue(LocalDate.now());
        listClasificaciones.setItems(classSel);
        listFormatoArchivo.setItems(archivosSel);
        listAlts.setItems(altsSel);

        configurarComboClientes();

        cargarCatalogos();
        configurarListenersTipoYCalculo();
        configurarDobleClickEliminar();
        recalcularPrecio();



    }




    public void setComision(Comision comision){
        this.comisionEnEdicion = comision;
        if (comision == null){
            lblTituloModal.setText("Nueva Comisión");
            return;
        }
        lblTituloModal.setText("Editar Comisión (" +comision.getIdComision()+")");
        cmbCliente.getItems().stream()
                .filter(c -> c.getIdCliente().equals(comision.getCliente().getIdCliente()))
                .findFirst()
                .ifPresentOrElse(
                        c -> cmbCliente.getSelectionModel().select(c),
                        () -> cmbCliente.setValue(comision.getCliente())
                );
        txtTitulo.setText(comision.getTituloComision());
        txtDescripcion.setText(comision.getDescComision());
        cmbLienzo.setValue(comision.getFormatoLienzo());
        spnPersonajes.getValueFactory().setValue(comision.getCantPersonajes());
        dpFechaInicio.setValue(comision.getFechaInicio());
        dpFechaEntrega.setValue(comision.getFechaEntregaEstimada());
        txtPrecioFinal.setText(String.valueOf(comision.getPrecioHistorico()));

        classSel.setAll(comision.getClasificaciones());
        archivosSel.setAll(comision.getFormatoArchivos());
        altsSel.setAll(comision.getAlts());
        if (comision instanceof Ilustracion ilu){
            rbIlustracion.setSelected(true);
            txtDpi.setText(String.valueOf(ilu.getResolucionDpi()));

        } else if (comision instanceof Animacion ani) {
            rbAnimacion.setSelected(true);
            txtDuracion.setText(String.valueOf(ani.getDuracionAnimacion()));
            txtFps.setText(String.valueOf(ani.getFps()));
            chkEsLoop.setSelected(ani.isEsLoop());
            chkEsCleanUp.setSelected(ani.isEsCleanUp());

        }

    }


    private void configurarListenersTipoYCalculo(){
        //ALTERNACION ENTRE CAJA DE ILUSTRACION Y ANIMACION
        rbIlustracion.selectedProperty().addListener((obs,oldVal,esIlu) ->{
            boxIlustracion.setVisible(esIlu);
            boxIlustracion.setManaged(esIlu);
            boxAnimacion.setManaged(!esIlu);
            boxAnimacion.setVisible(!esIlu);
            recalcularPrecio(); // RECALCULA EL PRECIO POR CAMBIO DE CATEGORIA
        });
        cmbCliente.valueProperty().addListener((obs, oldVal, newVal) -> recalcularPrecio());
        spnPersonajes.valueProperty().addListener((obs, o, n) -> recalcularPrecio());
        chkEsLoop.selectedProperty().addListener((obs, o, n) -> recalcularPrecio());
        chkEsCleanUp.selectedProperty().addListener((obs, o, n) -> recalcularPrecio());
        txtDuracion.textProperty().addListener((obs, o, n) -> recalcularPrecio());
    }

    private void configurarDobleClickEliminar(){
        listClasificaciones.setOnMouseClicked(e ->{
            if (e.getClickCount() == 2 && listClasificaciones.getSelectionModel().getSelectedItem() != null){
                classSel.remove(listClasificaciones.getSelectionModel().getSelectedItem());
                recalcularPrecio();
            }
        });
        listFormatoArchivo.setOnMouseClicked(e ->{
            if (e.getClickCount() == 2 && listFormatoArchivo.getSelectionModel().getSelectedItem() != null){
                archivosSel.remove(listFormatoArchivo.getSelectionModel().getSelectedItem());
            }
        });
        listAlts.setOnMouseClicked(e ->{
            if (e.getClickCount() == 2 && listAlts.getSelectionModel().getSelectedItem() != null){
                altsSel.remove(listAlts.getSelectionModel().getSelectedItem());
                recalcularPrecio();
            }
        });
    }

    private void cargarCatalogos(){
        try{
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDao.obtenerTodos()));
            cmbLienzo.setItems(FXCollections.observableArrayList(lienzoDao.obtenerTodos()));
            cmbFormatoArchivo.setItems(FXCollections.observableArrayList(archivoDao.obtenerTodos()));
            cmbClasificacion.setItems(FXCollections.observableArrayList(opcionDao.obtenerTodos()));
            reglasPrecio.clear();
            ObservableList<OpcionClasificacion> opcionesArtisticas = FXCollections.observableArrayList();

            for (OpcionClasificacion op : opcionDao.obtenerTodos()) {
                if(op.getCategoria().isEsSistema()){
                    reglasPrecio.put(op.getDescOpcion().trim().toUpperCase(),
                    new ReglaPrecio(op.getPrecioFijo(),op.getMultiplicador()));
                }
                else {
                    opcionesArtisticas.add(op);
                }


            }
            cmbClasificacion.setItems(opcionesArtisticas);
        } catch (SQLException e) {
            mostrarAlerta("Error","Error al cargar catálogos: "+ e.getMessage());
        }
    }


    @FXML
    void agregarClasificacion() {
        OpcionClasificacion op = cmbClasificacion.getValue();
        if(op != null){
            boolean yaExiste = classSel.stream().anyMatch(c->c.getIdOpcion() == op.getIdOpcion());
            if (!yaExiste){
                classSel.add(op);
                recalcularPrecio();
            }

            cmbClasificacion.getSelectionModel().clearSelection();

        }

    }
    @FXML
    void agregarAlt() {
        String desc = txtDescAlt.getText().trim();
        String precioStr = txtPrecioAlt.getText() == null ? "" : txtPrecioAlt.getText().trim();
        if (desc.isEmpty() || precioStr.isEmpty()){
            mostrarAlerta("Campos incompletos","No puede dejar vació el precio o la descripción del Alt");
            return;
        }
        try{
            double precio = Double.parseDouble(precioStr.replace(",","."));
            altsSel.add(new AltComision(desc, precio,false));
            txtDescAlt.clear();
            txtPrecioAlt.clear();
            recalcularPrecio();
        }
        catch (NumberFormatException e){
            mostrarAlerta("Precio inválido","Ingresa un monto númerico válido para el Alt");
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Dato invalido",e.getMessage());
        }

    }



    @FXML
    void agregarFormatoArchivo() {
        FormatoArchivo fa = cmbFormatoArchivo.getValue();
        if (fa != null){
            boolean yaExiste = archivosSel.stream().anyMatch(c->c.getIdFormatoArchivo() == fa.getIdFormatoArchivo());
            if (!yaExiste){
                archivosSel.add(fa);
            }

            cmbFormatoArchivo.getSelectionModel().clearSelection();

        }

    }

    @FXML
    void cerrarModal() {
        ((Stage) txtTitulo.getScene().getWindow()).close();

    }

    @FXML
    void guardarComision() {
        if(cmbCliente.getValue() == null || txtTitulo.getText().isBlank() ||
        cmbLienzo.getValue() == null){
            mostrarAlerta("Campos obligatorios", "Debes seleccionar Cliente, Título y Formato de Lienzo.");
            return;

        }
        if (cmbLienzo.getValue() == null) {
            mostrarAlerta("Falta lienzo", "Debes seleccionar un formato de lienzo.");
            return;
        }
        if (archivosSel.isEmpty()) {
            mostrarAlerta("Falta formato", "Agrega al menos un formato de archivo de entrega (ej. PNG, PSD).");
            return;
        }

        try {
            if (txtPrecioFinal.getText() == null || txtPrecioFinal.getText().trim().isEmpty()) {
                recalcularPrecio();
            }
            double precioFinal = txtPrecioFinal.getText().isBlank() ? 0.0 : Double.parseDouble(txtPrecioFinal.getText().replace(",", ".").trim());
            if (precioFinal < 0){
                mostrarAlerta("Precio inválido", "El precio total no puede ser negativo.");
                return;
            }
            Comision comision = construirObjetoComision(precioFinal,false);
            if (comisionEnEdicion == null) {
                comDao.guardar(comision);
            } else {
                comision.setIdComision(comisionEnEdicion.getIdComision());
                comision.setEstado(comisionEnEdicion.getEstado());
                comision.setAbonos(comisionEnEdicion.getAbonos());
                comision.setReferencias(comisionEnEdicion.getReferencias());
                comDao.actualizar(comision);
            }
            cerrarModal();
        } catch (NumberFormatException e){
            mostrarAlerta("Error numérico", "Revisa que DPI, Duración, FPS y Precio sean números válidos.");
        } catch (SQLException e) {
            mostrarAlerta("Error de Base de Datos", e.getMessage());
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Dato Invalido",e.getMessage());
        }

    }

    @FXML
    void recalcularPrecio() {
        try{
            Comision temp = construirObjetoComision(0.0,true);
            double total = temp.costoComision(reglasPrecio);
            txtPrecioFinal.setText(String.format("%.2f",total));
        }catch (Exception ignored){

        }

    }


    private Comision construirObjetoComision(double precio, boolean modoCalculo){
        String titulo = (txtTitulo.getText() == null || txtTitulo.getText().isBlank())
                ? (modoCalculo ? "Borrador" : "")
                : txtTitulo.getText().trim();
        String desc = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        int personajes = spnPersonajes.getValue();
        LocalDate inicio = dpFechaInicio.getValue() != null ? dpFechaInicio.getValue() : LocalDate.now();
        LocalDate estimada = modoCalculo ? null : dpFechaEntrega.getValue();
        Cliente cli = cmbCliente.getValue();
        FormatoLienzo lienzo = cmbLienzo.getValue();
        int idUsuario = SesionUsuario.getIdUsuarioActual();
        EstadoComision estado = (comisionEnEdicion != null) ? comisionEnEdicion.getEstado() : EstadoComision.NO_INICIADO;
        LocalDate entregaFinal = (comisionEnEdicion != null) ? comisionEnEdicion.getFechaEntregaFinal() : null;
        Comision com;
        if (rbIlustracion.isSelected()){
            int dpi = txtDpi.getText().isBlank() ? 300 : Integer.parseInt(txtDpi.getText().trim());
            com = (comisionEnEdicion == null)
                ? new Ilustracion(titulo, desc, personajes, inicio, estimada, null, precio, cli, lienzo, idUsuario, estado, dpi)
                : new Ilustracion(comisionEnEdicion.getIdComision(), titulo, desc, personajes, inicio, estimada, entregaFinal, precio, cli, lienzo, idUsuario, estado, dpi);
        }
        else{
            int duracion = txtDuracion.getText().isBlank() ? 0 : Integer.parseInt(txtDuracion.getText().trim());
            double fps = txtFps.getText().isBlank() ? 24.0 : Double.parseDouble(txtFps.getText().trim().replace(",","."));
            com = (comisionEnEdicion == null)
                    ? new Animacion(titulo, desc, personajes, inicio, estimada, null, precio, cli, lienzo, idUsuario, estado, duracion, fps, chkEsLoop.isSelected(), chkEsCleanUp.isSelected())
                    : new Animacion(comisionEnEdicion.getIdComision(), titulo, desc, personajes, inicio, estimada, entregaFinal, precio, cli, lienzo, idUsuario, estado, duracion, fps, chkEsLoop.isSelected(), chkEsCleanUp.isSelected());
        }
        com.setClasificaciones(new ArrayList<>(classSel));
        com.setFormatoArchivos(new ArrayList<>(archivosSel));
        com.setAlts(new ArrayList<>(altsSel));
        if (comisionEnEdicion != null){
            com.setAbonos(new ArrayList<>(comisionEnEdicion.getAbonos()));
            com.setReferencias(new ArrayList<>(comisionEnEdicion.getReferencias()));
        }
        return com;
    }

    private void configurarComboClientes() {
        javafx.util.Callback<ListView<Cliente>, ListCell<Cliente>> cellFactory = lv -> new ListCell<>() {
            @Override
            protected void updateItem(Cliente cli, boolean empty) {
                super.updateItem(cli, empty);
                if (empty || cli == null) {
                    setText(null);
                    setStyle("");
                } else if (cli.isEsVip()) {
                    setText("★ " + cli.getNombreCliente() + " (VIP)");
                    setStyle("-fx-text-fill: #7c3aed; -fx-font-weight: bold;");
                } else {
                    setText(cli.getNombreCliente());
                    setStyle("-fx-text-fill: #2e1065; -fx-font-weight: normal;");
                }
            }
        };

        cmbCliente.setCellFactory(cellFactory);
        cmbCliente.setButtonCell(cellFactory.call(null));
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}

