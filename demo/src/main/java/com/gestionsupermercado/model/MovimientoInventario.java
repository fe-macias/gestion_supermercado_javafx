package com.gestionsupermercado.model;

import java.time.LocalDateTime;

public abstract class MovimientoInventario implements ImpactableEnStock {
    private String codigo;
    private LocalDateTime fecha;
    private Producto producto;
    private Trabajador trabajador;
    private int cantidad;
    private EstadoMovimiento estado;

    // MovimientoInventario es abstract y de ella heredan Entrada y Salida , ambos
    // con "contratos" que sobreescriben calcularTotalMovimiento()

    public MovimientoInventario(String codigo, LocalDateTime fecha, Producto producto, Trabajador trabajador,
            int cantidad, EstadoMovimiento estado) {
        this.setCodigo(codigo);
        this.setFecha(fecha);
        this.setProducto(producto);
        this.setTrabajador(trabajador);
        this.setCantidad(cantidad);
        this.setEstado(estado);
    }

    // cada subclase tiene su contrato , que quiere decir que hace su propio calculo
    // aplicando su formula correspondiente
    public abstract int calcularTotalMovimiento();

    public String getCodigo() {
        return codigo;
    }

    // Lo dejamos privado por que evitamos que el identificador unico no se pueda
    // instanciar despues de crearse
    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("MOV-\\d{3}")) {
            throw new MovimientoInvalidoException(
                    "El codigo debe tener el formato MOV-000 (ej.: MOV-001.)");

        }
        this.codigo = codigo;
    }

    public LocalDateTime getFecha() {
        return fecha;

    }

    public void setFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new MovimientoInvalidoException("La fecha es obligatoria.");
        }
        this.fecha = fecha;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new MovimientoInvalidoException("Debe seleccionar un producto.");

        }
        this.producto = producto;
    }

    public Trabajador getTrabajador() {
        return trabajador;
    }

    public void setTrabajador(Trabajador trabajador) {
        if (trabajador == null) {
            throw new MovimientoInvalidoException("Debe indicar el trabajador responsable.");
        }
        this.trabajador = trabajador;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 10000) {
            throw new MovimientoInvalidoException("La cantidad debe estar entre 1 y 10.000.");
        }
        this.cantidad = cantidad;
    }

    public EstadoMovimiento getEstado() {
        return estado;
    }

    // Este metodo lo dejamos en privado por que asi impedimos que hayan saltos de
    // estados
    private void setEstado(EstadoMovimiento estado) {
        if (estado == null) {
            throw new MovimientoInvalidoException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    // La regla de negocio es que delega la constante enum el avance estrategico de
    // registrado , validado y aplicado
    public void avanzarEstado() {
        this.estado = this.estado.siguiente();
    }

    // Una vez ya en su estado Aplicado , el movimiento queda bloqueado para el
    // trabajador y no es posible hacer modificaciones
    public boolean esEditable() {
        return !this.estado.esFinal();
    }
}
