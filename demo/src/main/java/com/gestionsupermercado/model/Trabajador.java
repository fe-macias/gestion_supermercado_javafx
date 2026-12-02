package com.gestionsupermercado.model;

public class Trabajador {
    private String rut;
    private String nombre;
    private String correo;
    public Trabajador(String rut, String nombre, String correo) {
        this.setRut(rut);
        this.setNombre(nombre);
        this.setCorreo(correo);
    }
    public String getRut() {
        return rut;
    }
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Rut no puede estar vacio");
        }
        this.rut = rut;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre no puede estar vacio");      
        }
        this.nombre = nombre;
    }
    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty() || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo debe ser valido y contener @");
        }
        this.correo = correo;
    }
    @Override 
    public String toString(){
        return getNombre() + " (" + getRut() + ") ";
    }
    
}
