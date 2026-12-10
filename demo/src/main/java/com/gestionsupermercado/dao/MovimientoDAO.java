package com.gestionsupermercado.dao;

import java.sql.SQLException;
import java.util.List;

import com.gestionsupermercado.model.MovimientoInventario;

public interface MovimientoDAO {
    List<MovimientoInventario> listar() throws SQLException;

    MovimientoInventario buscarPorCodigo(String codigo) throws SQLException;

    String siguienteCodigo() throws SQLException;

    void insertar(MovimientoInventario movimiento) throws SQLException;
    
    void actualizar(MovimientoInventario movimiento) throws SQLException;

    void actualizarEstado(MovimientoInventario movimiento) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    
} 
    

