package com.gestionsupermercado.view;

import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Salida;
import com.gestionsupermercado.model.Trabajador;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class VistaFormulario {
    public static final String TIPO_ENTRADA = "Entrada";
    public static final String TIPO_SALIDA = "Salida";

    private final Stage stage = new Stage();

    private final ComboBox<String> cbTipo = new ComboBox<>();
    private final TextField txtCodigo = new TextField();
    private final ComboBox<Producto> cbProducto = new ComboBox<>();
    private final ComboBox<Trabajador> cbTrabajador = new ComboBox<>();
    private final TextField txtCantidad = new TextField();

    private final TextField txtProveedor = new TextField();
    private final TextField txtCostoUnitario = new TextField();

    private final TextField txtSolicitante = new TextField();
    private final ComboBox<String> cbMotivo = new ComboBox<>();

    private final Label lblError = new Label();
    private final Button btnGuardar = new Button("Guardar");
    private final Button btnCancelar = new Button("Cancelar");

    public VistaFormulario() {
        cbTipo.getItems().addAll(TIPO_ENTRADA, TIPO_SALIDA);
        cbTipo.setPromptText("Seleccione el tipo");

        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);

        cbProducto.setPromptText("Seleccione un producto");
        cbTrabajador.setPromptText("Seleccione al trabajador responsable");
        txtCantidad.setPromptText("1 a 10.000");

        txtProveedor.setPromptText("2 a 80 caracteres");
        txtCostoUnitario.setPromptText("Mayor o igual a 1");

        txtSolicitante.setPromptText("2 a 80 caracteres");
        cbMotivo.setEditable(true);
        cbMotivo.getItems().addAll(Salida.MOTIVO_TRASPASO, Salida.MOTIVO_BAJA);
        cbMotivo.setPromptText("Traspaso interno, Baja o descripcion");

        lblError.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        lblError.setWrapText(true);
        lblError.setMaxWidth(420);

        habilitarCamposSegunTipo(null);

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(false);
        stage.setScene(new Scene(construirContenido(), 480, 560));

    }

    private VBox construirContenido() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        int fila = 0;

        agregarFila(grid, "Tipo de movimiento", cbTipo, fila++);
        agregarFila(grid, "Codigo", txtCodigo, fila++);
        agregarFila(grid, "Producto", cbProducto, fila++);
        agregarFila(grid, "Trabajador", cbTrabajador, fila++);
        agregarFila(grid, "Cantidad", txtCantidad, fila++);
        agregarFila(grid, "Proveedor (Entrada)", txtProveedor, fila++);
        agregarFila(grid, "Costo Unitario (Entrada)", txtCostoUnitario, fila++);
        agregarFila(grid, "Solicitante (Salida)", txtSolicitante, fila++);
        agregarFila(grid, "Motivo (Salida)", cbMotivo, fila++);

        HBox botones = new HBox(10, btnGuardar, btnCancelar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        VBox contenido = new VBox(10, grid, lblError, botones);
        contenido.setPadding(new Insets(10));
        return contenido;
    }

    private void agregarFila(GridPane grid, String etiqueta, Region campo, int fila) {
        campo.setPrefWidth(280);
        grid.add(new Label(etiqueta), 0, fila);
        grid.add((Node) campo, 1, fila);
    }

    public void habilitarCamposSegunTipo(String tipo) {
        boolean esEntrada = TIPO_ENTRADA.equals(tipo);
        boolean esSalida = TIPO_SALIDA.equals(tipo);

        txtProveedor.setDisable(!esEntrada);
        txtCostoUnitario.setDisable(!esEntrada);
        if (!esEntrada) {
            txtProveedor.clear();
            txtCostoUnitario.clear();
            
        }

        txtSolicitante.setDisable(!esSalida);
        cbMotivo.setDisable(!esSalida);
        if (!esSalida) {
            txtSolicitante.clear();
            cbMotivo.setValue(null);
            cbMotivo.getEditor().clear();
        }
    }

    public void setTitulo(String titulo) {
        stage.setTitle(titulo);
    }

    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    public void limpiarError() {
        lblError.setText("");
    }

    public void mostrar() {
        stage.showAndWait();
    }

    public void cerrar() {
        stage.close();
    }

    public ComboBox<String> getCbTipo() {
        return cbTipo;
    }

    public TextField getTxtCodigo() {
        return txtCodigo;
    }

    public ComboBox<Producto> getCbProducto() {
        return cbProducto;
    }

    public ComboBox<Trabajador> getCbTrabajador() {
        return cbTrabajador;
    }

    public TextField getTxtCantidad() {
        return txtCantidad;
    }

    public TextField getTxtProveedor() {
        return txtProveedor;
    }

    public TextField getTxtCostoUnitario() {
        return txtCostoUnitario;
    }

    public TextField getTxtSolicitante() {
        return txtSolicitante;
    }

    public ComboBox<String> getCbMotivo() {
        return cbMotivo;
    }

    public Button getBtnGuardar() {
        return btnGuardar;
    }

    public Button getBtnCancelar() {
        return btnCancelar;
    }


}
