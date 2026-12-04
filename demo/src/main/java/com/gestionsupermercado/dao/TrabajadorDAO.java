package com.gestionsupermercado.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.gestionsupermercado.model.Trabajador;

public class TrabajadorDAO {
    private Trabajador mapearTrabajador(ResultSet rs) throws SQLException {
        String rut = rs.getString("rut");
        String nombre = rs.getString("nombre");
        String correo = rs.getString("correo");
        Trabajador trabajador = new Trabajador(rut, nombre, correo);
        return trabajador;
    }
}
