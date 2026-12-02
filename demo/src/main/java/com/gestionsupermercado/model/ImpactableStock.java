package com.gestionsupermercado.model;

public interface ImpactableStock {
    boolean validarOperacion(int stockActual);
    int calcularVariacionStock();
}
