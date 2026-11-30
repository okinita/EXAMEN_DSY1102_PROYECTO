package com.commission.cl.commission.DAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface DAOInterface<T, ID> {
    List<T> obtenerTodos() throws SQLException;
    void guardar(T entidad) throws SQLException;
    void actualizar(T entidad) throws SQLException;
    void eliminar(ID id) throws SQLException;
    Optional<T> buscarPorId(ID id) throws SQLException;



}
