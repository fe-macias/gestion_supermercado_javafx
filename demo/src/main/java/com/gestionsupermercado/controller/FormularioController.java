package com.gestionsupermercado.controller;

import java.sql.SQLException;

import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.repository.MovimientoRepository;
import com.gestionsupermercado.view.VistaFormulario;


public class FormularioController {
    private final VistaFormulario vista;
    private final MovimientoRepository repository;
    private final MovimientoInventario movimientoEditar;
    private boolean flag = false;

    public FormularioController(VistaFormulario vista , MovimientoRepository repository , MovimientoInventario movimientoEditar) throws SQLException {
        this.vista = vista;
        this.repository = repository;
        this.movimientoEditar = movimientoEditar;
        vista.getCbProducto().getItems().setAll(repository.listarProductos());
        vista.getCbTrabajador().getItems().setAll(repository.listarTrabajadores());
        vista.getCbTipo().valueProperty().addListener((obs , anterior , nuevoTipo) -> {
            vista.habilitarCamposSegunTipo(nuevoTipo);
            vista.limpiarError();
        });
        inicializarFormulario();
        vista.getBtnCancelar().setOnAction(e -> vista.cerrar());
    }

    public boolean mostrar(){
        vista.mostrar();
        return flag;
    }
    
    private void inicializarFormulario() throws SQLException {
        if (movimientoEditar == null) {
            vista.setTitulo("Nuevo movimiento");
            vista.getTxtCodigo().setText(repository.siguienteCodigo());
            
        } else {
            vista.setTitulo("Editar movimiento");
            vista.getCbTipo().setDisable(true);
        }

    }
}
