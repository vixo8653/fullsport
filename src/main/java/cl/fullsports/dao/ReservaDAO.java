package cl.fullsports.dao;

import cl.fullsports.model.Reserva;

import java.sql.SQLException;
import java.util.List;

public interface ReservaDAO {

    List<Reserva> listar() throws SQLException;

    void insertar(Reserva r) throws SQLException;

    boolean actualizar(Reserva r) throws SQLException;

    boolean eliminar(long id) throws SQLException;

    String siguienteCodigo() throws SQLException;

    // excluirId: id de la reserva que se está editando, para no contarla a sí misma (0 si es nueva)
    long contarActivasPorCliente(long clienteId, long excluirId) throws SQLException;

    long contarActivasPorTipo(String tipo, long excluirId) throws SQLException;
}
