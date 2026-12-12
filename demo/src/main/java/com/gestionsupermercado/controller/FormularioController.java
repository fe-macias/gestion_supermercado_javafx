package com.gestionsupermercado.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;

import com.gestionsupermercado.model.Entrada;
import com.gestionsupermercado.model.EstadoMovimiento;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Salida;
import com.gestionsupermercado.model.Trabajador;
import com.gestionsupermercado.repository.MovimientoRepository;
import com.gestionsupermercado.view.VistaFormulario;

import javafx.scene.control.TextField;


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
        vista.getBtnGuardar().setOnAction(e -> guardar());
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
            vista.getTxtCodigo().setText(movimientoEditar.getCodigo());
            vista.getTxtCantidad().setText(String.valueOf(movimientoEditar.getCantidad()));
            for (Producto p : vista.getCbProducto().getItems() ) {
                if (p.getCodigo().equals(movimientoEditar.getProducto().getCodigo())) {
                    vista.getCbProducto().setValue(p);
                    break;  
                }
                
            }
            for (Trabajador t : vista.getCbTrabajador().getItems()) {
                if (t.getRut().equals(movimientoEditar.getTrabajador().getRut())) {
                    vista.getCbTrabajador().setValue(t);
                    break;
                }
                
            }
            if (movimientoEditar instanceof Entrada entrada) {
                vista.getCbTipo().setValue(VistaFormulario.TIPO_ENTRADA);
                vista.getTxtProveedor().setText(entrada.getProveedor());
                vista.getTxtCostoUnitario().setText(String.valueOf(entrada.getCostoUnitario()));
                
            } else if (movimientoEditar instanceof Salida salida) {
                vista.getCbTipo().setValue(VistaFormulario.TIPO_SALIDA);
                vista.getTxtSolicitante().setText(salida.getSolicitante());
                vista.getCbMotivo().setValue(salida.getMotivo());
                vista.getCbMotivo().getEditor().setText(salida.getMotivo());    
            }
            
        }

    }
    private void guardar() {
        vista.limpiarError();
        String tipo = vista.getCbTipo().getValue();
        Producto producto = vista.getCbProducto().getValue();
        Trabajador trabajador = vista.getCbTrabajador().getValue();
        if (tipo == null) {
            vista.mostrarError("Debe seleccionar el tipo de movimiento");
            return;
        }
        try {
            int cantidad = Integer.parseInt(vista.getTxtCantidad().getText().trim());
            String codigo = vista.getTxtCodigo().getText();
            LocalDateTime fecha;
            if (movimientoEditar == null) {
                fecha = LocalDateTime.now();
                
            } else {
                fecha = movimientoEditar.getFecha();
            }
            EstadoMovimiento estado;
            if (movimientoEditar == null) {
                estado = EstadoMovimiento.REGISTRADO;
                
            } else {
                estado = movimientoEditar.getEstado();
                
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}
