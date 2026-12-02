package com.gestionsupermercado.model;

public interface ImpactableEnStock {
    boolean validarOperacion(int stockActual);
    int calcularVariacionStock();
}
