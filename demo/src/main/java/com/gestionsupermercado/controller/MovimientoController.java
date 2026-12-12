package com.gestionsupermercado.controller;

import java.sql.SQLException;
import java.util.Optional;

import com.gestionsupermercado.dao.MovimientoInventarioDAO;
import com.gestionsupermercado.dao.ProductoDAO;
import com.gestionsupermercado.dao.TrabajadorDAO;
import com.gestionsupermercado.model.Entrada;
import com.gestionsupermercado.model.EstadoMovimiento;
import com.gestionsupermercado.model.MovimientoInvalidoException;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.repository.MovimientoRepository;
import com.gestionsupermercado.view.VistaFormulario;
import com.gestionsupermercado.view.VistaPrincipal;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert.AlertType;

public class MovimientoController {
    private final VistaPrincipal vista;
    private final MovimientoRepository repository;

    private final ObservableList<MovimientoInventario> movimientos = FXCollections.observableArrayList();
    private final FilteredList<MovimientoInventario> filtrados = new FilteredList<>(movimientos, m -> true);

    public MovimientoController(VistaPrincipal vista, MovimientoRepository repository) {
        this.vista = vista;
        this.repository = repository;

        SortedList<MovimientoInventario> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(vista.getTabla().comparatorProperty());
        vista.setItems(ordenados);

        configurarBusqueda();
        configurarSeleccion();
        configurarAcciones();
        cargarMovimientos();
    }

//Busqueda en tiempo real
    private void configurarBusqueda() {
        vista.getTxtBusqueda().textProperty().addListener((obs, anterior, texto) -> filtrados.setPredicate(m -> coincide(m, texto)));

    }

    private boolean coincide(MovimientoInventario m, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }

        String buscado = texto.trim().toLowerCase();
        String tipo = (m instanceof Entrada) ? "entrada" : "salida";
        return m.getCodigo().toLowerCase().contains(buscado)
                || m.getProducto().toString().toLowerCase().contains(buscado)
                || m.getTrabajador().getNombre().toLowerCase().contains(buscado)
                || tipo.contains(buscado)
                || m.getEstado().toString().toLowerCase().contains(buscado);
    }

    private void configurarSeleccion() {
        vista.getTabla().getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> actualizarBotones(seleccionado));
    }

    private void configurarAcciones() {
        vista.getBtnNuevo().setOnAction(e -> abrirFormulario(null));
        vista.getBtnEditar().setOnAction(e -> abrirFormulario(seleccionado()));
        vista.getBtnEliminar().setOnAction(e -> eliminarSeleccionado());
        vista.getBtnAvanzarEstado().setOnAction(e -> avanzarSeleccionado());
    }



    private void cargarMovimientos() {
        try {
            movimientos.setAll(repository.listar());

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los movimientos", e.getMessage());
        }
        actualizarIndicadores();
        actualizarBotones(seleccionado());
    }

    private void abrirFormulario(MovimientoInventario movimiento) {
        try {
            VistaFormulario formulario = new VistaFormulario();
            FormularioController controlador = new FormularioController(formulario, repository, movimiento);
            if (controlador.mostrar()) {
                cargarMovimientos();
            }
        } catch (SQLException e) {
            mostrarError("No se pudo abrir el formulario", e.getMessage());
        }
    }


    private void avanzarSeleccionado() {
        MovimientoInventario m = seleccionado();
        if (m == null) {
            return;
        }
        try {
            EstadoMovimiento siguiente = m.getEstado().siguiente();
            if (!confirmar("Avanzar estado", "Pasar el movimiento " + m.getCodigo() +  " de " + m.getEstado() + " a " + siguiente + "?")) {
                return;
            }
            repository.avanzarEstado(m);
        } catch (MovimientoInvalidoException e) {
            mostrarError("Operacion no permitida", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos", e.getMessage());
        }
        cargarMovimientos();
    }

    private void eliminarSeleccionado() {
        MovimientoInventario m = seleccionado();
        if (m == null) {
            return;
        }
        try {
            if (!confirmar("Eliminar movimiento", "Seguro que quieres eliminar el movimiento " + m.getCodigo() + "?")) {
                return;
            }
            repository.eliminar(m);
        } catch (MovimientoInvalidoException e) {
            mostrarError("Operacion no permitida", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos", e.getMessage());
        }
        cargarMovimientos();
    }

    private MovimientoInventario seleccionado() {
        return vista.getTabla().getSelectionModel().getSelectedItem();
    }

    private void actualizarBotones(MovimientoInventario m) {
        boolean sinSeleccion = (m == null);
        vista.getBtnEditar().setDisable(sinSeleccion || !m.esEditable());
        vista.getBtnEliminar().setDisable(sinSeleccion || !m.esEditable());
        vista.getBtnAvanzarEstado().setDisable(sinSeleccion || m.getEstado().esFinal());
    }

    private void actualizarIndicadores() {
        long suma = movimientos.stream().mapToLong(MovimientoInventario::calcularTotalMovimiento).sum();
        vista.actualizarIndicadores(movimientos.size(), suma);
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alerta = new Alert(AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
