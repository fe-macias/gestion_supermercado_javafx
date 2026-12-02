package com.gestionsupermercado.model;

import java.time.LocalDateTime;

public class Entrada extends MovimientoInventario {
    private String proveedor;
    private int costoUnitario;
    
    public Entrada(String codigo, LocalDateTime fecha, Producto producto, Trabajador trabajador, int cantidad,
            EstadoMovimiento estado, String proveedor, int costoUnitario) {
        super(codigo, fecha, producto, trabajador, cantidad, estado);
        this.setProveedor(proveedor);
        this.setCostoUnitario(costoUnitario);
       
    }

    @Override 
    public int calcularTotalMovimiento(){
        return getCantidad() * costoUnitario;

    }

    @Override 
    public boolean validarOperacion(int stockActual) {
        if (stockActual < 0) {
            throw new MovimientoInvalidoException("El stock actual no puede ser negativo.");

        }
        return true;
    }

    @Override 
    public int calcularVariacionStock(){
        return getCantidad();
    }


    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        if (proveedor == null || proveedor.trim().length() < 2 || proveedor.trim().length() > 80) {
            throw new MovimientoInvalidoException("El proveedor debe tener entre 2 y 80 caracteres.");
        }
        this.proveedor = proveedor.trim();
    }

    public int getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(int costoUnitario) {
        if (costoUnitario < 1) {
            throw new MovimientoInvalidoException("El costo unitario debe ser mayor o igual a 1.");
        }
        this.costoUnitario = costoUnitario;
    }

    @Override
    public String toString(){
        return "Entrada{" + getCodigo() + ", proveedor='" + proveedor + "', costoUnitario=" + costoUnitario + ", total=" + calcularTotalMovimiento() + "}";
    }

    

    

}
    
    

