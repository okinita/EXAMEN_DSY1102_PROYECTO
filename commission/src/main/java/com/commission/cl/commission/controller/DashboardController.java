package com.commission.cl.commission.controller;

import com.commission.cl.commission.DAO.ClienteDAO;
import com.commission.cl.commission.DAO.ComisionDAO;
import com.commission.cl.commission.login.DatosComisiones;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.comision.Comision;
import com.commission.cl.commission.model.enums.EstadoComision;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML
    private PieChart chartEstados;

    @FXML
    private TableColumn<Comision, String> colCliente;

    @FXML
    private TableColumn<Comision, String> colCom;

    @FXML
    private TableColumn<Comision, String> colEntrega;

    @FXML
    private TableColumn<Comision, String> colEstado;

    @FXML
    private Label lblBienvenida;

    @FXML
    private Label lblClientes;

    @FXML
    private Label lblCommActivas;

    @FXML private VBox boxLeyenda;

    @FXML
    private Label lblPorCobrar;

    @FXML
    private Label lblRecaudado;

    @FXML
    private TableView<Comision> tablaProximasEntregas;

    private final ComisionDAO comDao = new ComisionDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();

    @FXML
    void initialize(){
        String usuario = SesionUsuario.getUsernameActual();
        if (usuario != null && !usuario.isBlank()) {
            lblBienvenida.setText("¡Hola, " + usuario + "! Resumen de tu servicio");
        }
        configurarColumnas();
        cargarDatosDashboard();


    }



    private void configurarColumnas() {
        colEntrega.setCellValueFactory(cell -> {
            LocalDate fecha = cell.getValue().getFechaEntregaEstimada();
            return new SimpleStringProperty(fecha != null ? fecha.toString() : "Sin fecha");
        });
        colCom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTituloComision()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().getNombreCliente()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().toString()));
    }

    @FXML
    void cargarDatosDashboard() {

        tablaProximasEntregas.setPlaceholder(new Label("Cargando Estadisticas"));

        javafx.concurrent.Task<DatosComisiones> tarea = new javafx.concurrent.Task<>(){

            @Override
            protected DatosComisiones call() throws Exception {
                List<Cliente> clientes = clienteDao.obtenerTodos();
                List<Comision> comisiones = comDao.obtenerTodos();
                return new DatosComisiones(clientes,comisiones);
            }
        };

        tarea.setOnSucceeded(e->{

            List<Comision> comisiones = tarea.getValue().comisiones();
            List<Cliente> clientes = tarea.getValue().clientes();
            long activas = comisiones.stream().filter(c -> c.getEstado() != EstadoComision.TERMINADO && c.getEstado() != EstadoComision.ANULADO).count();
            double recaudado = comisiones.stream().mapToDouble(Comision::getTotalPagado).sum();
            double porCobrar = comisiones.stream().filter(c -> c.getEstado() != EstadoComision.ANULADO)
                    .mapToDouble(c -> Math.max(0, c.getPrecioHistorico() - c.getTotalPagado()))
                    .sum();

            long totalClientes = clientes.size();
            long clientesVip = clientes.stream().filter(Cliente::isEsVip).count();

            lblCommActivas.setText(String.valueOf(activas));
            lblRecaudado.setText(String.format("$%,.0f USD", recaudado));
            lblPorCobrar.setText(String.format("$%,.0f USD", porCobrar));
            lblClientes.setText(totalClientes + " / " + clientesVip + " ★");

            // LLENAR TABLA DE ENTREGAS FILTRANDO POR LAS FECHA DE ENTREGA PROXIMA
            List<Comision> urgentes = comisiones.stream().filter(c->c.getEstado() != EstadoComision.TERMINADO && c.getEstado() != EstadoComision.ANULADO)
                    .sorted(Comparator.comparing(Comision::getFechaEntregaEstimada,Comparator.nullsLast(Comparator.naturalOrder()))).toList();

            tablaProximasEntregas.setItems(FXCollections.observableArrayList(urgentes));

            //PIE CHART SETEO

            Map<EstadoComision, Long> conteoPorEstado = comisiones.stream().collect(Collectors.groupingBy(Comision::getEstado, Collectors.counting()));
            ObservableList<PieChart.Data> datosGrafico = FXCollections.observableArrayList();
            conteoPorEstado.forEach((estado,cantidad) ->
                    datosGrafico.add(new PieChart.Data(estado.toString() + " ("+ cantidad + ")",cantidad)));
            chartEstados.setData(datosGrafico);
            boxLeyenda.getChildren().clear();
            String[] coloresPie = {"#f3622d", "#fba71b", "#57b757", "#41a9c9", "#9a42c8"};
            int i = 0;
            for (PieChart.Data d : datosGrafico) {
                String color = coloresPie[i % coloresPie.length];
                d.getNode().setStyle("-fx-pie-color: " + color + ";");

                javafx.scene.shape.Circle punto = new javafx.scene.shape.Circle(5, javafx.scene.paint.Color.web(color));
                Label texto = new Label(d.getName());
                javafx.scene.layout.HBox fila = new javafx.scene.layout.HBox(8, punto, texto);
                fila.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                boxLeyenda.getChildren().add(fila);
                i++;
            }



        });

        tarea.setOnFailed(e->{

            tablaProximasEntregas.setPlaceholder(new Label("Error al cargar"));
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("No se pudieron cargar las estadísticas: " + tarea.getException().getMessage());
            alert.showAndWait();
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);
        hilo.start();


    }



}

