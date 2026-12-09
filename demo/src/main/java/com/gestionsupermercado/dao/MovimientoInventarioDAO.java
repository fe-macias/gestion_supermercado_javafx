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
import com.gestionsupermercado.model.MovimientoInvalidoException;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Salida;
import com.gestionsupermercado.model.Trabajador;

// Traduce cada fila del ResultSet de Oracle a un objeto Java:
// crea las instancias de Producto y Trabajador, convierte el TIMESTAMP a LocalDateTime
// y el texto del estado al enum EstadoMovimiento. Como MovimientoInventario es abstracta,
// revisa tipo_movimiento: si es "ENTRADA" crea una Entrada y si no una Salida (polimorfismo).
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

    // Consulta todos los movimientos en Oracle uniendo la tabla padre con sus
    // tablas relacionadas:
    // usa INNER JOIN con PRODUCTO y TRABAJADOR porque siempre existen en todo
    // movimiento,
    // y LEFT JOIN con ENTRADA, PROVEEDOR y SALIDA porque cada movimiento es solo
    // Entrada o solo Salida.
    // Recorre cada fila del ResultSet con try catch, la mapea a objeto Java y la
    // agrega a la lista.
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

    // Quita "MOV-" (desde posicion 5), busca el numero mas alto en la tabla y le
    // suma 1 para armar el siguiente MOV-000
    public String generarSiguienteCodigo() throws SQLException {
        String consultaSql = "SELECT MAX(TO_NUMBER(SUBSTR(codigo, 5))) AS ultimo_num FROM MOVIMIENTO_INVENTARIO";
        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(consultaSql);
                ResultSet rs = ps.executeQuery();) {
            int ultimo = 0;
            if (rs.next()) {
                ultimo = rs.getInt("ultimo_num");
            }
            return String.format("MOV-%03d", ultimo + 1);

        }
    }

    public boolean insertar() throws SQLException {
        return true;
    }

    private int obtenerCrearIdProducto(Connection con, String codigoProducto) throws SQLException {
        String consultaSql = "SELECT id_producto FROM PRODUCTO WHERE codigo = ?";
        try (PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, codigoProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_producto");

                }

            }

        }
        throw new MovimientoInvalidoException("No existe el codigo de este producto" + codigoProducto);
    }

    // Mantiene la 3FN: busca el proveedor por nombre y, si no existe, lo crea y
    // devuelve su ID generado por Oracle
    private int obtenerOCrearIdProveedor(Connection con, String nombreProveedor) throws SQLException {
        String sqlBuscar = "SELECT id_proveedor FROM PROVEEDOR WHERE UPPER(nombre) = UPPER(?)";
        try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
            ps.setString(1, nombreProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_proveedor");
                }
            }
        }

        // Si no existia, lo insertamos (contacto es NOT NULL en Oracle) y pedimos el
        // ID_PROVEEDOR generado
        String sqlInsertar = "INSERT INTO PROVEEDOR (nombre, contacto) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sqlInsertar, new String[] { "ID_PROVEEDOR" })) {
            ps.setString(1, nombreProveedor);
            ps.setString(2, "Sin contacto");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID del proveedor creado.");
    }

}
