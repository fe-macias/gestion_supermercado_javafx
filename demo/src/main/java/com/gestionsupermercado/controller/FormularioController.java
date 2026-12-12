package com.gestionsupermercado.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;

import com.gestionsupermercado.model.Entrada;
import com.gestionsupermercado.model.EstadoMovimiento;
import com.gestionsupermercado.model.MovimientoInvalidoException;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Salida;
import com.gestionsupermercado.model.Trabajador;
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
            vista.getCbTrabajador().setDisable(true);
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
            MovimientoInventario movimiento;
            if (VistaFormulario.TIPO_ENTRADA.equals(tipo)) {
                String proveedor = vista.getTxtProveedor().getText();
                int costoUnitario = Integer.parseInt(vista.getTxtCostoUnitario().getText().trim());
                movimiento = new Entrada(codigo, fecha, producto, trabajador, cantidad, estado, proveedor, costoUnitario);
                
            } else {
                String solicitante = vista.getTxtSolicitante().getText();
                String motivo = vista.getCbMotivo().getEditor().getText();
                movimiento = new Salida(codigo, fecha, producto, trabajador, cantidad, estado, solicitante, motivo);
            }
            if (movimientoEditar == null) {
                repository.registrar(movimiento);
                
            } else {
                repository.modificar(movimiento);
            }
            flag = true;
            vista.cerrar();
        } catch (NumberFormatException e) {
            vista.mostrarError("La cantidad y el costo unitario deben ser números válidos");
            
        } catch(MovimientoInvalidoException e) {
            vista.mostrarError(e.getMessage());

        } catch(SQLException e) {
            vista.mostrarError("Error en la base de datos: " + e.getMessage());

        }
    }
}
