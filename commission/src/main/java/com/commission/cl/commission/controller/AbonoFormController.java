package com.commission.cl.commission.controller;

import com.commission.cl.commission.dao.ComisionDAO;
import com.commission.cl.commission.dao.MetodoPagoDAO;
import com.commission.cl.commission.model.comision.Comision;
import com.commission.cl.commission.model.detalle.AltComision;
import com.commission.cl.commission.model.detalle.ReferenciaComm;
import com.commission.cl.commission.model.pago.AbonoComm;
import com.commission.cl.commission.model.pago.MetodoPago;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;

public class AbonoFormController {

    @FXML
    private HBox CENTER_LEFT;

    @FXML
    private Button btnAgregarReferencia;

    @FXML
    private Button btnCerrar;

    @FXML
    private Button btnEliminarAbono;

    @FXML
    private Button btnEliminarRef;

    @FXML
    private Button btnRegistrarAbono;

    @FXML
    private ComboBox<MetodoPago> cmbMetodoPago;

    @FXML
    private TableColumn<AltComision, String> colDescAlt;

    @FXML
    private TableColumn<ReferenciaComm, String> colDescRef;

    @FXML
    private TableColumn<AltComision, String> colEstadoAlt;

    @FXML
    private TableColumn<AbonoComm, String> colFechaAbono;

    @FXML
    private TableColumn<AbonoComm, String> colMetodoAbono;

    @FXML
    private TableColumn<AbonoComm, String> colMonto;

    @FXML
    private TableColumn<AltComision, String> colPrecioAlt;

    @FXML
    private TableColumn<ReferenciaComm, String> colUrlRef;

    @FXML
    private DatePicker dpFechaAbono;

    @FXML
    private Label lblCliente;

    @FXML
    private Label lblTituloComm;

    @FXML
    private Label lblTotalPagado;

    @FXML
    private Label lblTotalPedido;

    @FXML
    private Label lblTotalPendiente;

    @FXML
    private TableView<AbonoComm> tablaAbonos;

    @FXML
    private TableView<AltComision> tablaAlts;

    @FXML
    private TableView<ReferenciaComm> tablaReferencias;

    @FXML
    private TextField txtDescRef;

    @FXML
    private TextField txtMontoAbono;

    @FXML
    private TextField txtUrlRef;

    private final ComisionDAO comDao = new ComisionDAO();
    private final MetodoPagoDAO pagoDao = new MetodoPagoDAO();
    private Comision comisionActiva;

    @FXML
    void initialize(){
        dpFechaAbono.setValue(LocalDate.now());
        configurarColumnas();
        configurarDobleClick();
        cargarMetodosPago();

    }

    public void setComision(Comision comision){
        this.comisionActiva = comision;
        lblTituloComm.setText(comision.getIdComision() + " - "+comision.getTituloComision());
        lblCliente.setText("Cliente: " + comision.getCliente().getNombreCliente());
        refrescarDatos();
    }

    private void refrescarDatos(){
        try{
            comDao.buscarPorId(comisionActiva.getIdComision()).ifPresent(actualizada ->{
                this.comisionActiva = actualizada;
                tablaAbonos.setItems(FXCollections.observableArrayList(actualizada.getAbonos()));
                tablaAlts.setItems(FXCollections.observableArrayList(actualizada.getAlts()));
                tablaReferencias.setItems(FXCollections.observableArrayList(actualizada.getReferencias()));
                actualizarResumenDinero();
            });
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ", "No se pudieron refrescar los datos: " + e.getMessage());
        }
    }

    private void actualizarResumenDinero(){
        double total = comisionActiva.getPrecioHistorico();
        double pagado = comisionActiva.getTotalPagado();
        double pendiente = Math.max(0,total - pagado);

        lblTotalPedido.setText(String.format("Total: $%,.0f", total));
        lblTotalPendiente.setText(String.format("Pendiente: $%,.0f", pendiente));
        lblTotalPagado.setText(String.format("Pagado: $%,.0f", pagado));

    }

    private void configurarColumnas() {
        colFechaAbono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaAbono().toString()));
        colMetodoAbono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMetodoPago().getDescMetodoPago()));
        colMonto.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().getMonto())));

        colDescAlt.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescAlt()));
        colPrecioAlt.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().getPrecioAlt())));
        colEstadoAlt.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isEstaTerminado() ? "✔ Terminado" : "Pendiente"));

        colDescRef.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescRef()));
        colUrlRef.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUrlRef()));
    }

    private void configurarDobleClick(){
        // CAMBIO DE ESTADO DE ALT TERMINADO/PENDIENTE
        tablaAlts.setOnMouseClicked(e ->{
            if(e.getClickCount() == 2){
                AltComision alt = tablaAlts.getSelectionModel().getSelectedItem();
                if (alt != null){
                    try{
                        boolean nuevoEstado = !alt.isEstaTerminado();
                        comDao.actualizarEstadoAlt(alt.getIdAlt(), nuevoEstado);
                        refrescarDatos();
                    } catch (SQLException ex) {
                        mostrarAlerta("Error: ", ex.getMessage());
                    }
                }
            }
        });
        // COPIAR URL
        tablaReferencias.setOnMouseClicked(e ->{
            if(e.getClickCount() == 2){
                ReferenciaComm ref = tablaReferencias.getSelectionModel().getSelectedItem();
                if (ref != null && !"Sin enlace".equals(ref.getUrlRef())){
                    ClipboardContent content = new ClipboardContent();
                    content.putString(ref.getUrlRef());
                    Clipboard.getSystemClipboard().setContent(content);

                }
            }
        });
    }

    private void cargarMetodosPago(){
        try{
            cmbMetodoPago.setItems(FXCollections.observableArrayList(pagoDao.obtenerTodos()));
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ", e.getMessage());
        }
    }



    @FXML
    void agregarReferencia() {
        try {
        String url = txtUrlRef.getText() == null ? "" : txtUrlRef.getText().trim();
        String desc = txtDescRef.getText() == null ? "" : txtDescRef.getText().trim();
        if (url.isEmpty() && desc.isEmpty()){
            mostrarAlerta("Datos insuficientes", "Debes ingresar al menos una URL o una descripción de referencia.");
            return;
        }

        String urlFinal = url.isEmpty() ? "Sin enlace" : url;
        String descFinal = desc.isEmpty() ? "Referencia sin nota" : desc;

        comDao.agregarReferencia(comisionActiva.getIdComision(), new ReferenciaComm(urlFinal, descFinal));
        txtUrlRef.clear();
        txtDescRef.clear();
        refrescarDatos();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ", e.getMessage());
        }
    }

    @FXML
    void cerrarModal() {
        ((Stage) lblTituloComm.getScene().getWindow()).close();

    }

    @FXML
    void eliminarAbonoSel() {
        AbonoComm sel = tablaAbonos.getSelectionModel().getSelectedItem();
        if(sel == null){
            mostrarAlerta("Sin selección","Selecciona un abono de la tabla para eliminarla");
            return;
        }
        try{
            comDao.eliminarAbono(sel.getIdAbono());
            refrescarDatos();
        } catch (SQLException e) {
            mostrarAlerta("Error SQL: ",e.getMessage());
        }

    }

    @FXML
    void eliminarRef() {
        ReferenciaComm sel = tablaReferencias.getSelectionModel().getSelectedItem();
        if(sel == null){
            mostrarAlerta("Sin selección","Selecciona una referencia de la tabla para eliminarla");
            return;
        }
        try{
            comDao.eliminarReferencia(sel.getIdRef());
            refrescarDatos();
        } catch (SQLException e) {
            mostrarAlerta("Erro SQL: ",e.getMessage());
        }

    }

    @FXML
    void registrarAbono() {
        MetodoPago mp = cmbMetodoPago.getValue();
        String montoStr = txtMontoAbono.getText() == null ? "" : txtMontoAbono.getText().trim();
        LocalDate fecha = dpFechaAbono.getValue() != null ? dpFechaAbono.getValue() : LocalDate.now();
        if (mp == null || montoStr.isEmpty()){
            mostrarAlerta("Datos incompletos", "Selecciona un método de pago e ingresa el monto");
            return;
        }
        try{
            double monto = Double.parseDouble(montoStr.replace(",","."));
            if (monto <= 0){
                mostrarAlerta("Monto inválido", "El monto del abono debe ser mayor a $0.");
                return;
            }
            double totalPedido = comisionActiva.getPrecioHistorico();
            double totalPagado = comisionActiva.getTotalPagado();
            double pendiente = Math.max(0, totalPedido - totalPagado);

            if (monto > pendiente + 0.01){
                double excedente = monto - pendiente;
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Pago superior al saldo pendiente");
                confirm.setHeaderText(pendiente == 0 ?
                        "Esta comisión ya esta pagada en su totalidad"
                        : String.format("El monto supera el saldo pendiente por $%,.0f", excedente));
                confirm.setContentText("¿Deseas registrarlo de todas formas como propina o pago extra?");
                java.util.Optional<ButtonType> res = confirm.showAndWait();
                if (res.isEmpty() || res.get() != ButtonType.OK) {
                    return;
                }

            }

            AbonoComm nuevo = new AbonoComm(mp, monto, fecha);

            comDao.registrarAbono(comisionActiva.getIdComision(),nuevo);
            txtMontoAbono.clear();
            cmbMetodoPago.getSelectionModel().clearSelection();
            refrescarDatos();

        }
        catch (NumberFormatException e){
            mostrarAlerta("Número inválido", "Ingresa un monto numérico válido.");
        }
        catch (IllegalArgumentException e){
            mostrarAlerta("Dato invalido",e.getMessage());
        }
        catch (SQLException e) {
            mostrarAlerta("Error SQL: ", e.getMessage());
        }

    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}

