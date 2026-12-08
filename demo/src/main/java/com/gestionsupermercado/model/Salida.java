package com.gestionsupermercado.model;

import java.time.LocalDateTime;

public class Salida extends MovimientoInventario {
    public static final String MOTIVO_TRASPASO = "Traspaso interno";
    public static final String MOTIVO_BAJA = "Baja";

    private String solicitante;
    private String motivo;

    public Salida(String codigo, LocalDateTime fecha, Producto producto, Trabajador trabajador, int cantidad,
            EstadoMovimiento estado, String solicitante, String motivo) {
        super(codigo, fecha, producto, trabajador, cantidad, estado);
        this.setSolicitante(solicitante);
        this.setMotivo(motivo);
    }

    @Override
    public int calcularTotalMovimiento() {
        return getCantidad() * getProducto().getPrecioVenta();
    }

    // Uno de los contratos de ImpactableEnStock que debe cumplir esta subclase ,
    // impide que se pueda despachar mas unidades de x producto disponibles en el
    // stock
    @Override
    public boolean validarOperacion(int stockActual) {
        if (getCantidad() > stockActual) {
            throw new MovimientoInvalidoException("No se puede despachar " + getCantidad()
                    + " unidades: el stock disponible es " + stockActual + ".");

        }
        return true;
    }

    @Override
    public int calcularVariacionStock() {
        return -getCantidad();
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        if (solicitante == null || solicitante.trim().length() < 2 || solicitante.trim().length() > 80) {
            throw new MovimientoInvalidoException("El solicitante debe tener entre 2 y 80 caracteres.");
        }
        this.solicitante = solicitante.trim();
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        if (motivo == null) {
            throw new MovimientoInvalidoException("El motivo es obligatorio.");
        }
        String m = motivo.trim();
        boolean esFijo = m.equals(MOTIVO_TRASPASO) || m.equals(MOTIVO_BAJA);
        boolean descripcionValida = m.length() >= 5 && m.length() <= 150;
        if (!esFijo && !descripcionValida) {
            throw new MovimientoInvalidoException(
                    "El motivo debe ser 'Traspaso interno', 'Baja' o una descripcion de 5 a 150 caracteres.");
        }
        this.motivo = m;
    }

    @Override
    public String toString() {
        return "Salida{" + getCodigo() + ", solicitante='" + solicitante + "', motivo='" + motivo + "', total="
                + calcularTotalMovimiento() + "}";
    }

}
