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
                productos.add(mapearProducto(rs));

            }
            return productos;

        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombreDescriptivo = rs.getString("nombre_descriptivo");
        int stockActual = rs.getInt("stock_actual");
        int precioVenta = rs.getInt("precio_venta");
        Producto producto = new Producto(codigo, nombreDescriptivo, stockActual, precioVenta);
        return producto;
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        String consultaSql = "SELECT codigo , nombre_descriptivo , stock_actual , precio_venta FROM PRODUCTO WHERE codigo = ?";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);

                }

            }
            return null;
        }

    }

    public boolean insertar(Producto producto, int stockMinimo, int idCategoria) throws SQLException {
        String consultaSql = "INSERT INTO PRODUCTO(nombre_descriptivo , codigo , stock_actual , stock_minimo , precio_venta , id_categoria) VALUES (? , ? , ? , ? , ? , ?)";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, producto.getNombreDescriptivo());
            ps.setString(2, producto.getCodigo());
            ps.setInt(3, producto.getStockActual());
            ps.setInt(4, stockMinimo);
            ps.setInt(5, producto.getPrecioVenta());
            ps.setInt(6, idCategoria);
            return ps.executeUpdate() > 0;

        }
    }

    public boolean actualizarStock(String codigo, int nuevoStock) throws SQLException {
        String consultaSql = "UPDATE PRODUCTO SET stock_actual = ? WHERE codigo = ?";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setInt(1, nuevoStock);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        }
    }

}
