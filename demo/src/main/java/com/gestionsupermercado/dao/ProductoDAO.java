package com.gestionsupermercado.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.gestionsupermercado.model.Producto;

public class ProductoDAO {
    public List<Producto> listaProductos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String consultaSql = "SELECT codigo , nombre_descriptivo , stock_actual , precio_venta FROM PRODUCTO ORDER BY nombre_descriptivo";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String nombreDescriptivo = rs.getString("nombre_descriptivo");
                int stockActual = rs.getInt("stock_actual");
                int precioVenta = rs.getInt("precio_venta");
                productos.add(new Producto(codigo, nombreDescriptivo, stockActual, precioVenta));
            }
            return productos;

        }
    }

}
