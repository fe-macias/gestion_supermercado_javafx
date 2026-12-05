package com.gestionsupermercado.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.gestionsupermercado.model.Trabajador;

public class TrabajadorDAO {
    private Trabajador mapearTrabajador(ResultSet rs) throws SQLException {
        String rut = rs.getString("rut");
        String nombre = rs.getString("nombre");
        String correo = rs.getString("correo");
        Trabajador trabajador = new Trabajador(rut, nombre, correo);
        return trabajador;
    }

    public List<Trabajador> listarTodos() throws SQLException {
        String consultaSql = "SELECT rut , nombre , correo FROM TRABAJADOR WHERE activo = 1 ORDER BY nombre";
        List<Trabajador> trabajador = new ArrayList<>();
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trabajador.add(mapearTrabajador(rs));

            }
            return trabajador;

        }
    }

    public Trabajador buscarRut(String rut) throws SQLException {
        String consultaSql = "SELECT rut , nombre , correo FROM TRABAJADOR WHERE rut = ?";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTrabajador(rs);

                }

            }
            return null;
        }
    }

    public boolean insertar(Trabajador trabajador, String password, int idRol) throws SQLException {
        String consultaSql = "INSERT INTO TRABAJADOR (rut , nombre , correo , password_hash , id_rol) VALUES (? , ? , ? , ? , ?)";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, trabajador.getRut());
            ps.setString(2, trabajador.getNombre());
            ps.setString(3, trabajador.getCorreo());
            ps.setString(4, password);
            ps.setInt(5, idRol);
            return ps.executeUpdate() > 0;

        }
    }
}
