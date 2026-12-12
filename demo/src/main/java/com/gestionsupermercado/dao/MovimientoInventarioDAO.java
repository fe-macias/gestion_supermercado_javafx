package com.gestionsupermercado.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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
public class MovimientoInventarioDAO implements MovimientoDAO{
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
    @Override
    public List<MovimientoInventario> listar() throws SQLException {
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
    @Override
    public String siguienteCodigo() throws SQLException {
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

    // Inserta un movimiento en 2 tablas (padre + hija) dentro de una transaccion
    // ("todo o nada")
    @Override
    public void insertar(MovimientoInventario movimiento) throws SQLException {
        String consultaSql = "INSERT INTO MOVIMIENTO_INVENTARIO (codigo, fecha, tipo_movimiento, cantidad, estado, id_producto, id_trabajador) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false); // Inicia transaccion manual
            try {
                // resolvemos los ids de producto y trabajador usando la misma conexion
                int idProducto = obtenerCrearIdProducto(con, movimiento.getProducto().getCodigo());
                int idTrabajador = obtenerIdtrabajador(con, movimiento.getTrabajador().getRut());
                String tipo = (movimiento instanceof Entrada) ? "ENTRADA" : "SALIDA";

                // insertamos en la tabla padre y recuperamos el ID_MOVIMIENTO generado por
                // Oracle
                int idMovimiento;
                try (PreparedStatement ps = con.prepareStatement(consultaSql, new String[] { "ID_MOVIMIENTO" })) {
                    ps.setString(1, movimiento.getCodigo());
                    ps.setTimestamp(2, Timestamp.valueOf(movimiento.getFecha()));
                    ps.setString(3, tipo);
                    ps.setInt(4, movimiento.getCantidad());
                    ps.setString(5, movimiento.getEstado().name()); // .name() -> 'REGISTRADO' en mayusculas
                    ps.setInt(6, idProducto);
                    ps.setInt(7, idTrabajador);
                    if (ps.executeUpdate() != 1){
                        throw new SQLException("No se pudo ingresar el registro.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se pudo obtener el ID del movimiento insertado.");
                        }
                        idMovimiento = keys.getInt(1);
                    }
                }

                // 3. Insertamos en la tabla hija correspondiente (herencia en 3FN)
                if (movimiento instanceof Entrada entrada) {
                    int idProveedor = obtenerOCrearIdProveedor(con, entrada.getProveedor());
                    String sqlEntrada = "INSERT INTO ENTRADA_INVENTARIO (id_movimiento, id_proveedor, costo_unitario) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sqlEntrada)) {
                        ps.setInt(1, idMovimiento);
                        ps.setInt(2, idProveedor);
                        ps.setInt(3, entrada.getCostoUnitario());
                        if (ps.executeUpdate() != 1){
                        throw new SQLException("No se pudo ingresar el registro.");
                    }
                    }
                } else if (movimiento instanceof Salida salida) {
                    String sqlSalida = "INSERT INTO SALIDA_INVENTARIO (id_movimiento, solicitante, motivo) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sqlSalida)) {
                        ps.setInt(1, idMovimiento);
                        ps.setString(2, salida.getSolicitante());
                        ps.setString(3, salida.getMotivo());
                        if (ps.executeUpdate() != 1){
                        throw new SQLException("No se pudo ingresar el registro.");
                    }
                    }
                }

                con.commit(); // Si ambos INSERT salieron bien, confirmamos todo en Oracle
            } catch (SQLException | RuntimeException e) {
                con.rollback(); // Si algo falla, deshacemos todo para no dejar datos a medias
                throw e;
            }
        }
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

    // busca el proveedor por nombre y, si no existe, lo crea y
    // devuelve su ID generado
    private int obtenerOCrearIdProveedor(Connection con, String nombreProveedor) throws SQLException {
        String consultaSql = "SELECT id_proveedor FROM PROVEEDOR WHERE UPPER(nombre) = UPPER(?)";
        try (PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, nombreProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_proveedor");
                }
            }
        }

        // Si no existia, lo insertamos ya que la base de datos nos pide si o si un not
        // null y pedimos el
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

    private int obtenerIdtrabajador(Connection con, String rut) throws SQLException {
        String consultaSql = "SELECT id_trabajador FROM TRABAJADOR WHERE rut = ?";
        try (PreparedStatement ps = con.prepareStatement(consultaSql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_trabajador");

                }

            }

        }
        throw new MovimientoInvalidoException("No existe el trabajador asociado a este rut" + rut);
    }

    // Elimina un movimiento solo si no esta Aplicado , borra primero las tablas
    // hijas y luego el padre
    // para respetar las llaves foraneas de la base de datos
    @Override
    public void eliminar(String codigo) throws SQLException {
        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false);
            try {
                // buscamos id_movimiento y estado actual en la base de datos
                int idMovimiento;
                String estadoActual;
                String sqlBuscar = "SELECT id_movimiento, estado FROM MOVIMIENTO_INVENTARIO WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                    ps.setString(1, codigo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new MovimientoInvalidoException("No existe el movimiento: " + codigo);
                        }
                        idMovimiento = rs.getInt("id_movimiento");
                        estadoActual = rs.getString("estado");
                    }
                }

                // Regla de negocio: no se puede eliminar si ya esta Aplicado
                if (EstadoMovimiento.APLICADO.name().equals(estadoActual)) {
                    throw new MovimientoInvalidoException("No se puede eliminar un movimiento en estado Aplicado.");
                }

                // Borramos primero en las tablas hijas y al final en la tabla padre
                try (PreparedStatement ps = con
                        .prepareStatement("DELETE FROM ENTRADA_INVENTARIO WHERE id_movimiento = ?")) {
                    ps.setInt(1, idMovimiento);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con
                        .prepareStatement("DELETE FROM SALIDA_INVENTARIO WHERE id_movimiento = ?")) {
                    ps.setInt(1, idMovimiento);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con
                        .prepareStatement("DELETE FROM MOVIMIENTO_INVENTARIO WHERE id_movimiento = ?")) {
                    ps.setInt(1, idMovimiento);
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No se pudo eliminar");

                        
                    }
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                // rollback es como un ctrl z , vuelve a un estado hacia atras
                con.rollback();
                throw e;
            }
        }
    }

    // Actualiza un movimiento en tabla padre e hija dentro de una transaccion, solo
    // si NO esta Aplicado
    @Override
    public void actualizar(MovimientoInventario movimiento) throws SQLException {
        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false);
            try {
                // Buscamos id_movimiento y estado actual en la base de datos
                int idMovimiento;
                String estadoActual;
                String sqlBuscar = "SELECT id_movimiento, estado FROM MOVIMIENTO_INVENTARIO WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                    ps.setString(1, movimiento.getCodigo());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new MovimientoInvalidoException("No existe el movimiento: " + movimiento.getCodigo());
                        }
                        idMovimiento = rs.getInt("id_movimiento");
                        estadoActual = rs.getString("estado");
                    }
                }

                // regla de negocio: si ya esta Aplicado no se puede editar
                if (EstadoMovimiento.APLICADO.name().equals(estadoActual)) {
                    throw new MovimientoInvalidoException("No se puede editar un movimiento en estado Aplicado.");
                }

                // Resolvemos IDs y actualizamos tabla padre
                int idProducto = obtenerCrearIdProducto(con, movimiento.getProducto().getCodigo());
                int idTrabajador = obtenerIdtrabajador(con, movimiento.getTrabajador().getRut());

                String sqlMovimiento = "UPDATE MOVIMIENTO_INVENTARIO SET fecha = ?, cantidad = ?, id_producto = ?, id_trabajador = ? WHERE id_movimiento = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlMovimiento)) {
                    ps.setTimestamp(1, Timestamp.valueOf(movimiento.getFecha()));
                    ps.setInt(2, movimiento.getCantidad());
                    ps.setInt(3, idProducto);
                    ps.setInt(4, idTrabajador);
                    ps.setInt(5, idMovimiento);
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No se pudo actualizar el movimiento");
                    }
                }
                // actualizamos la tabla hija correspondiente
                if (movimiento instanceof Entrada entrada) {
                    int idProveedor = obtenerOCrearIdProveedor(con, entrada.getProveedor());
                    String sqlEntrada = "UPDATE ENTRADA_INVENTARIO SET id_proveedor = ?, costo_unitario = ? WHERE id_movimiento = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlEntrada)) {
                        ps.setInt(1, idProveedor);
                        ps.setInt(2, entrada.getCostoUnitario());
                        ps.setInt(3, idMovimiento);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new SQLException("No se pudo actualizar el movimiento");
                            
                        }
                    }
                } else if (movimiento instanceof Salida salida) {
                    String sqlSalida = "UPDATE SALIDA_INVENTARIO SET solicitante = ?, motivo = ? WHERE id_movimiento = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlSalida)) {
                        ps.setString(1, salida.getSolicitante());
                        ps.setString(2, salida.getMotivo());
                        ps.setInt(3, idMovimiento);
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new SQLException("No se pudo actualizar el movimiento");
                            
                        }
                    }
                }

                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Avanza el estado en orden estricto (Registrar , Validar , Aplicado).
    // Al pasar a Aplicado, valida y actualiza el stock del producto dentro de la
    // misma transaccion
    // usando polimorfismo a traves de la interfaz ImpactableEnStock.
    @Override
    public void avanzarEstado(MovimientoInventario movimiento) throws SQLException {
        EstadoMovimiento siguienteEstado = movimiento.getEstado().siguiente();
        try (Connection con = ConexionDB.conectar()) {
            con.setAutoCommit(false);
            try {
                // Si el movimiento pasa a APLICADO, validamos y actualizamos el stock real en
                // nuestra base de datos
                if (siguienteEstado == EstadoMovimiento.APLICADO) {
                    int stockActual;
                    String sqlStock = "SELECT stock_actual FROM PRODUCTO WHERE codigo = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                        ps.setString(1, movimiento.getProducto().getCodigo());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new MovimientoInvalidoException(
                                        "No existe el producto: " + movimiento.getProducto().getCodigo());
                            }
                            stockActual = rs.getInt("stock_actual");
                        }
                    }

                    // Polimorfismo (ImpactableEnStock): valida sin preguntar si es Entrada o Salida
                    movimiento.validarOperacion(stockActual);
                    int nuevoStock = stockActual + movimiento.calcularVariacionStock();

                    String sqlActualizarStock = "UPDATE PRODUCTO SET stock_actual = ? WHERE codigo = ?";
                    try (PreparedStatement ps = con.prepareStatement(sqlActualizarStock)) {
                        ps.setInt(1, nuevoStock);
                        ps.setString(2, movimiento.getProducto().getCodigo());
                        int filas = ps.executeUpdate();
                        if (filas == 0) {
                            throw new SQLException("No se pudo actualizar el stock del producto");
                            
                        }
                    }
                }

                // Actualizamos el estado del movimiento en la base de datos
                String sqlEstado = "UPDATE MOVIMIENTO_INVENTARIO SET estado = ? WHERE codigo = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlEstado)) {
                    ps.setString(1, siguienteEstado.name());
                    ps.setString(2, movimiento.getCodigo());
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("No se pudo actualizar el movimiento");
                    }
                }

                con.commit();
                movimiento.avanzarEstado(); // Solo actualizamos en memoria si Oracle confirmo el commit
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

}
