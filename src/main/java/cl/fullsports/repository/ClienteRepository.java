package cl.fullsports.repository;

import cl.fullsports.dao.ClienteDAO;
import cl.fullsports.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {

    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public List<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    // Si el id es 0 es un cliente nuevo; si no, se actualiza
    public void guardar(Cliente c) throws SQLException {
        if (c.getId() == 0) {
            dao.insertar(c);
        } else if (!dao.actualizar(c)) {
            throw new SQLException("Cliente no encontrado");
        }
    }

    public void eliminar(long id) throws SQLException {
        if (!dao.eliminar(id)) {
            throw new SQLException("No se eliminó el cliente");
        }
    }
}
