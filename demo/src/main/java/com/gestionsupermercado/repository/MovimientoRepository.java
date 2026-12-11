package com.gestionsupermercado.repository;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.gestionsupermercado.dao.MovimientoDAO;
import com.gestionsupermercado.dao.ProductoDAO;
import com.gestionsupermercado.dao.TrabajadorDAO;
import com.gestionsupermercado.model.EstadoMovimiento;
import com.gestionsupermercado.model.MovimientoInvalidoException;
import com.gestionsupermercado.model.MovimientoInventario;
import com.gestionsupermercado.model.Producto;
import com.gestionsupermercado.model.Trabajador;

public class MovimientoRepository {
    private final MovimientoDAO dao;
    private final ProductoDAO productoDao = new ProductoDAO();
    private final TrabajadorDAO trabajadorDao = new TrabajadorDAO();

    public MovimientoRepository(MovimientoDAO dao) {
        this.dao = dao;
    }


    public List<MovimientoInventario> listar() throws SQLException {
        List<MovimientoInventario> lista = dao.listar();
        Map<String, Trabajador> trabajadores = new HashMap<>();
        for (MovimientoInventario m : lista) {
            Trabajador trabajador = trabajadores.computeIfAbsent(m.getTrabajador().getRut(), rut -> m.getTrabajador());
            m.setTrabajador(trabajador);
            trabajador.agregarMovimiento(m);
        }
        return lista;
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoDao.listaProductos();
    }

    public List<Trabajador> listarTrabajadores() throws SQLException {
        return trabajadorDao.listarTodos();
    }

    public String siguienteCodigo() throws SQLException {
        return dao.siguienteCodigo();
    }

    public void registrar(MovimientoInventario m) throws SQLException {
        if (m.getEstado() != EstadoMovimiento.REGISTRADO) {
            throw new MovimientoInvalidoException("Todo movimiento nuevo debe iniciar en estado Registrado.");
        }
        m.validarOperacion(m.getProducto().getStockActual());
        dao.insertar(m);
        m.getTrabajador().agregarMovimiento(m);
    }

    public void modificar(MovimientoInventario m) throws SQLException {
        exigirEditable(m, "editar");
        m.validarOperacion((m.getProducto().getStockActual()));
        dao.actualizar(m);
    }


    public void avanzarEstado(MovimientoInventario m) throws SQLException{
        EstadoMovimiento siguiente = m.getEstado().siguiente();
        if (siguiente == EstadoMovimiento.APLICADO) {
            m.validarOperacion(m.getProducto().getStockActual());
        }
        m.avanzarEstado();
        dao.avanzarEstado(m);
    }

    public void eliminar(MovimientoInventario m) throws SQLException {
        exigirEditable(m, "eliminar");
        dao.eliminar(m.getCodigo());
        m.getTrabajador().getMovimiento().remove(m);
    }

    private void exigirEditable(MovimientoInventario m, String accion) {
        if (!m.esEditable()) {
            throw new MovimientoInvalidoException("No se puede " + accion + " el movimiento " + m.getCodigo() + ": ya esta aplicado y no puede modificarse para resguardar la trazabilidad del stock");
        }
    }
}
