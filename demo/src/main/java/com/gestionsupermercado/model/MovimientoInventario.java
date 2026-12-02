package com.gestionsupermercado.model;

import java.time.LocalDateTime;

public abstract class MovimientoInventario implements ImpactableStock {
    private String codigo;
    private LocalDateTime fecha;
    private Producto producto;
    private Trabajador trabajador;
    private int cantidad;
    private EstadoMovimiento estado;
    
    public MovimientoInventario(String codigo, LocalDateTime fecha, Producto producto, Trabajador trabajador,
            int cantidad, EstadoMovimiento estado) {
        this.setCodigo(codigo);
        this.setFecha(fecha);
        this.setProducto(producto);
        this.setTrabajador(trabajador);
        this.setCantidad(cantidad);
        this.setEstado(estado);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Trabajador getTrabajador() {
        return trabajador;
    }

    public void setTrabajador(Trabajador trabajador) {
        this.trabajador = trabajador;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public EstadoMovimiento getEstado() {
        return estado;
    }

    public void setEstado(EstadoMovimiento estado) {
        this.estado = estado;
    }
}
