package com.gestionsupermercado.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.gestionsupermercado.model.Entrada;
import com.gestionsupermercado.model.EstadoMovimiento;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Salida;
import com.gestionsupermercado.model.Trabajador;

public class MovimientoInventarioDAO {
    private MovimientoInventario mapearMovimiento(ResultSet rs) throws SQLException {
        Producto producto = new Producto(
                rs.getString("prod_codigo"),
                rs.getString("nombre_descriptivo"),
                rs.getInt("stock_actual"),
                rs.getInt("precio_venta"));

        Trabajador trabajador = new Trabajador(
                rs.getString("rut"),
                rs.getString("trab_nombre"),
                rs.getString("correo"));

        String codigo = rs.getString("mov_codigo");
        LocalDateTime fecha = rs.getTimestamp("fecha").toLocalDateTime();
        int cantidad = rs.getInt("cantidad");
        EstadoMovimiento estado = EstadoMovimiento.valueOf(rs.getString("estado"));
        String tipo = rs.getString("tipo_movimiento");
        if ("ENTRADA".equals(tipo)) {
            String proveedor = rs.getString("prov_nombre");
            if (proveedor == null) {
                proveedor = "Ajuste manual";
            }
            int costoUnitario = rs.getInt("costo_unitario");
            return new Entrada(codigo, fecha, producto, trabajador, cantidad, estado, proveedor, costoUnitario);
        } else {
            String solicitante = rs.getString("solicitante");
            String motivo = rs.getString("motivo");
            return new Salida(codigo, fecha, producto, trabajador, cantidad, estado, solicitante, motivo);
        }
    }

    public List<MovimientoInventario> listarMovimientoInventarios() throws SQLException {
        List<MovimientoInventario> listaMovimientos = new ArrayList<>();
        String consultaSql = """
                SELECT m.codigo AS mov_codigo,
                       m.fecha,
                       m.tipo_movimiento,
                       m.cantidad,
                       m.estado,
                       p.codigo AS prod_codigo,
                       p.nombre_descriptivo,
                       p.stock_actual,
                       p.precio_venta,
                       t.rut,
                       t.nombre AS trab_nombre,
                       t.correo,
                       e.costo_unitario,
                       pr.nombre AS prov_nombre,
                       s.solicitante,
                       s.motivo
                FROM MOVIMIENTO_INVENTARIO m
                INNER JOIN PRODUCTO p ON m.id_producto = p.id_producto
                INNER JOIN TRABAJADOR t ON m.id_trabajador = t.id_trabajador
                LEFT JOIN ENTRADA_INVENTARIO e ON m.id_movimiento = e.id_movimiento
                LEFT JOIN PROVEEDOR pr ON e.id_proveedor = pr.id_proveedor
                LEFT JOIN SALIDA_INVENTARIO s ON m.id_movimiento = s.id_movimiento
                ORDER BY m.fecha DESC, m.id_movimiento DESC
                """;
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql);
                ResultSet rs = ps.executeQuery();) {
            while (rs.next()) {
                listaMovimientos.add(mapearMovimiento(rs));
            }
            return listaMovimientos;
        }

    }
}
