package cl.fullsports.dao;

import cl.fullsports.model.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {

    List<Cliente> listar() throws SQLException;

    Optional<Cliente> buscarPorId(long id) throws SQLException;

    void insertar(Cliente c) throws SQLException;

    boolean actualizar(Cliente c) throws SQLException;

    boolean eliminar(long id) throws SQLException;
}
