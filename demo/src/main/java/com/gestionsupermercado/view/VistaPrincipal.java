package com.gestionsupermercado.view;

import java.time.format.DateTimeFormatter;

import com.gestionsupermercado.model.Entrada;
import com.gestionsupermercado.model.MovimientoInventario;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;

public class VistaPrincipal {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final BorderPane raiz = new BorderPane();

    private final TextField txtBusqueda = new TextField();
    private final TableView<MovimientoInventario> tabla = new TableView<>();

    private final Button btnNuevo = new Button("Nuevo");
    private final Button btnEditar = new Button("Editar");
    private final Button btnEliminar = new Button("Eliminar");
    private final Button btnAvanzarEstado = new Button("Avanzar estado");

    private final Label lblTotalMovimientos = new Label("0");
    private final Label lblValorTotal = new Label("0");

    public VistaPrincipal() {
        raiz.setTop(crearEncabezado());
        raiz.setCenter(crearTabla());
        raiz.setBottom(crearBarraIndicadores());
        raiz.setPadding(new Insets(12));
    }

    private Parent crearEncabezado() {
        Label titulo = new Label("Inventario de almacen - Movimientos");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        txtBusqueda.setPromptText("Buscar por codigo, producto, trabajador, tipo o estado.");
        HBox.setHgrow(txtBusqueda, Priority.ALWAYS);


        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnAvanzarEstado.setDisable(true);

        HBox acciones = new HBox(8, txtBusqueda, btnNuevo, btnEditar, btnEliminar, btnAvanzarEstado);
        acciones.setAlignment(Pos.CENTER_LEFT);

        VBox encabezado = new VBox(10, titulo, acciones);
        encabezado.setPadding(new Insets(0, 0, 10, 0));
        return encabezado;


    }

    private Parent crearTabla() {
        TableColumn<MovimientoInventario, String> colCodigo = new TableColumn<>("Codigo");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));

        TableColumn<MovimientoInventario, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(FORMATO_FECHA)));

        TableColumn<MovimientoInventario, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue() instanceof Entrada ? "Entrada" : "Salida"));

        TableColumn<MovimientoInventario, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().toString()));

        TableColumn<MovimientoInventario, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<Integer>(c.getValue().getCantidad()));

        TableColumn<MovimientoInventario, String> colTrabajador = new TableColumn<>("Trabajador");
        colTrabajador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTrabajador().getNombre()));

        TableColumn<MovimientoInventario, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));

        TableColumn<MovimientoInventario, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(formatearMonto(c.getValue().calcularTotalMovimiento())));

        tabla.getColumns().addAll(colCodigo, colFecha, colTipo, colProducto, colCantidad, colTrabajador, colEstado, colTotal);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.setPlaceholder(new Label("No hay movimientos para mostrar"));
        return tabla;



    }

    private Parent crearBarraIndicadores() {
        Label etiquetaTotal = new Label("Total de movimientos:");
        Label etiquetaValor = new Label("Valor total calculado:");
        lblTotalMovimientos.setStyle("-fx-font-weight: bold;");
        lblValorTotal.setStyle("-fx-font-weight: bold;");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        HBox barra = new HBox(8, etiquetaTotal, lblTotalMovimientos, espacio, etiquetaValor, lblValorTotal);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(10));
        barra.setStyle("-fx-background-color: #eef2f7; -fx-border-color: #c9d2de; -fx-border-width: 1 0 0 0;");
        return barra;

    }

    private String formatearMonto(long monto) {
        return String.format("$%,d", monto);
    }

    public void setItems(ObservableList<MovimientoInventario> items) {
        tabla.setItems(items);
    }

    public void actualizarIndicadores(int totalMovimientos, long sumaValor) {
        lblTotalMovimientos.setText(String.valueOf(totalMovimientos));
        lblValorTotal.setText(formatearMonto(sumaValor));
    }

    public Parent getRaiz() {
        return raiz;
    }

    public TextField getTxtBusqueda() {
        return txtBusqueda;
    }

    public TableView<MovimientoInventario> getTabla() {
        return tabla;
    }

    public Button getBtnNuevo() {
        return btnNuevo;
    }

    public Button getBtnEditar() {
        return btnEditar;
    }

    public Button getBtnEliminar() {
        return btnEliminar;
    }

    public Button getBtnAvanzarEstado() {
        return btnAvanzarEstado;
    }
        
    
}
