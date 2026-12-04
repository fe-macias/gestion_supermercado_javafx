package com.gestionsupermercado.model;

public enum EstadoMovimiento {
    REGISTRADO("Registrado"),
    VALIDADO("Validado"),
    APLICADO("Aplicado");

    private final String etiqueta;

    EstadoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public boolean esFinal() {
        return this == APLICADO;
    }

    public EstadoMovimiento siguiente() {
        if (esFinal())  {
            throw new MovimientoInvalidoException("El movimiento ya esta Aplicado: no puede avanzar de estado.");
            
        }
        return values()[ordinal() + 1];
    }

    public boolean puedeAvanzarA(EstadoMovimiento destino) {
        return !esFinal() && destino == siguiente();
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
