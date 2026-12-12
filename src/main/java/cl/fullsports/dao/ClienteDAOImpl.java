package cl.fullsports.dao;

import cl.fullsports.database.Conexion;
import cl.fullsports.model.Cliente;
import cl.fullsports.model.TipoCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    // Convierte una fila de la tabla cliente en un objeto Cliente
    private Cliente map(ResultSet r) throws SQLException {
        return new Cliente(
                r.getLong("id"),
                r.getString("rut"),
                r.getString("nombre_completo"),
                r.getString("telefono"),
                TipoCliente.valueOf(r.getString("tipo")));
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nombre_completo";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(map(rs));
            }
        }
        return lista;
    }

    @Override
    public Optional<Cliente> buscarPorId(long id) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE id=?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void insertar(Cliente x) throws SQLException {
        String sql = "INSERT INTO cliente(rut, nombre_completo, telefono, tipo) VALUES(?, ?, ?, ?)";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, x.getRut());
            ps.setString(2, x.getNombreCompleto());
            ps.setString(3, x.getTelefono());
            ps.setString(4, x.getTipo().name());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se insertó el cliente");
            }

            // Guardamos en el objeto el id que generó MySQL
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    x.setId(k.getLong(1));
                }
            }
        }
    }

    @Override
    public boolean actualizar(Cliente x) throws SQLException {
        String sql = "UPDATE cliente SET rut=?, nombre_completo=?, telefono=?, tipo=? WHERE id=?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, x.getRut());
            ps.setString(2, x.getNombreCompleto());
            ps.setString(3, x.getTelefono());
            ps.setString(4, x.getTipo().name());
            ps.setLong(5, x.getId());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(long id) throws SQLException {
        String sql = "DELETE FROM cliente WHERE id=?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
