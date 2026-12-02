package com.gestionsupermercado.model;

public class Producto {
    private String codigo;
    private String nombreDescriptivo;
    private int stockActual;
    private int precioVenta;

    public Producto(String codigo, String nombreDescriptivo, int stockActual, int precioVenta) {
        this.codigo = codigo;
        this.nombreDescriptivo = nombreDescriptivo;
        this.stockActual = stockActual;
        this.precioVenta = precioVenta;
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
        this.stockActual = stockActual;
    }
    public int getPrecioVenta() {
        return precioVenta;
    }
    public void setPrecioVenta(int precioVenta) {
        this.precioVenta = precioVenta;
    }
    public String toString(){
        return "codigo" + getCodigo() + " - " + "nombre" + getNombreDescriptivo();
    }
}
