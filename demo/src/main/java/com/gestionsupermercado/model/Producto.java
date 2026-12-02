package com.gestionsupermercado.model;

public class Producto {
    private String codigo;
    private String nombreDescriptivo;
    private int stockActual;
    private int precioVenta;

    public Producto(String codigo, String nombreDescriptivo, int stockActual, int precioVenta) {
        this.setCodigo(codigo);
        this.setNombreDescriptivo(nombreDescriptivo);
        this.setStockActual(stockActual);
        this.setPrecioVenta(precioVenta);
    }
    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Codigo no puede estar vacio");
        }
        this.codigo = codigo;
    }
    public String getNombreDescriptivo() {
        return nombreDescriptivo;
    }
    public void setNombreDescriptivo(String nombreDescriptivo) {
        if (nombreDescriptivo == null || nombreDescriptivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre descriptivo no puede estar vacio"); 
        }
        this.nombreDescriptivo = nombreDescriptivo;
    }
    public int getStockActual() {
        return stockActual;
    }
    public void setStockActual(int stockActual) {
        if (stockActual < 0) {
            throw new IllegalArgumentException("El stock no puede ser igual o menor a 0");
        }
        this.stockActual = stockActual;
    }
    public int getPrecioVenta() {
        return precioVenta;
    }
    public void setPrecioVenta(int precioVenta) {
        if (precioVenta <= 0) {
            throw new IllegalArgumentException("No puede ser el precio de venta menor o igual a 0");
            
        }
        this.precioVenta = precioVenta;
    }
    @Override 
    public String toString(){
        return getCodigo() + " - " + getNombreDescriptivo();
    }
}
