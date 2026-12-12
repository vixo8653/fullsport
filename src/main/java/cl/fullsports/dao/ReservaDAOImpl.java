package cl.fullsports.dao;

import cl.fullsports.database.Conexion;
import cl.fullsports.model.Clases;
import cl.fullsports.model.Cliente;
import cl.fullsports.model.Deporte;
import cl.fullsports.model.EstadoReserva;
import cl.fullsports.model.Horario;
import cl.fullsports.model.NivelClase;
import cl.fullsports.model.Reserva;
import cl.fullsports.model.TiempoLibre;
import cl.fullsports.model.TipoCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    // Busca el cliente dueño de una reserva (usa la misma conexión)
    private Cliente buscarCliente(Connection c, long id) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE id=?";

        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) {
                    throw new SQLException("Cliente no encontrado");
                }
                return new Cliente(
                        r.getLong("id"),
                        r.getString("rut"),
                        r.getString("nombre_completo"),
                        r.getString("telefono"),
                        TipoCliente.valueOf(r.getString("tipo")));
            }
        }
    }

    // Convierte una fila de la tabla reserva en TiempoLibre o Clases según su tipo
    private Reserva map(Connection c, ResultSet r) throws SQLException {
        Cliente cliente = buscarCliente(c, r.getLong("cliente_id"));
        String tipo = r.getString("tipo_reserva");
        long id = r.getLong("id");
        String codigo = r.getString("codigo");
        Deporte deporte = Deporte.valueOf(r.getString("deporte"));
        int horas = r.getInt("duracion_horas");
        Horario horario = Horario.valueOf(r.getString("horario"));
        EstadoReserva estado = EstadoReserva.valueOf(r.getString("estado"));

        Reserva reserva;
        if (tipo.equals("TIEMPO_LIBRE")) {
            reserva = new TiempoLibre(id, codigo, cliente, deporte, horas, horario, estado,
                    r.getInt("cantidad_jugadores"),
                    r.getBoolean("arrienda_implementos"));
        } else {
            reserva = new Clases(id, codigo, cliente, deporte, horas, horario, estado,
                    r.getString("entrenador"),
                    NivelClase.valueOf(r.getString("nivel")));
        }
        reserva.setCostoTotal(r.getInt("costo_total"));
        return reserva;
    }

    @Override
    public List<Reserva> listar() throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reserva ORDER BY fecha_creacion DESC";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                lista.add(map(c, r));
            }
        }
        return lista;
    }

    // Rellena los 12 parámetros (?) comunes de INSERT y UPDATE
    private void asignarParametros(PreparedStatement p, Reserva r) throws SQLException {
        p.setString(1, r.getCodigo());
        p.setLong(2, r.getCliente().getId());
        p.setString(3, r.getTipoReserva());
        p.setString(4, r.getDeporte().name());
        p.setInt(5, r.getDuracionHoras());
        p.setString(6, r.getHorario().name());
        p.setString(7, r.getEstado().name());

        if (r instanceof TiempoLibre t) {
            p.setInt(8, t.getCantidadJugadores());
            p.setBoolean(9, t.isArriendaImplementos());
            p.setNull(10, Types.VARCHAR);
            p.setNull(11, Types.VARCHAR);
        } else {
            Clases cl = (Clases) r;
            p.setNull(8, Types.INTEGER);
            p.setNull(9, Types.BOOLEAN);
            p.setString(10, cl.getEntrenador());
            p.setString(11, cl.getNivel().name());
        }

        p.setInt(12, r.calcularCosto());
    }

    @Override
    public void insertar(Reserva r) throws SQLException {
        String sql = "INSERT INTO reserva(codigo, cliente_id, tipo_reserva, deporte, duracion_horas, "
                + "horario, estado, cantidad_jugadores, arrienda_implementos, entrenador, nivel, "
                + "costo_total) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            asignarParametros(p, r);
            if (p.executeUpdate() != 1) {
                throw new SQLException("No se insertó la reserva");
            }
        }
    }

    @Override
    public boolean actualizar(Reserva r) throws SQLException {
        String sql = "UPDATE reserva SET codigo=?, cliente_id=?, tipo_reserva=?, deporte=?, "
                + "duracion_horas=?, horario=?, estado=?, cantidad_jugadores=?, "
                + "arrienda_implementos=?, entrenador=?, nivel=?, costo_total=? "
                + "WHERE id=?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            asignarParametros(p, r);
            p.setLong(13, r.getId());
            return p.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(long id) throws SQLException {
        String sql = "DELETE FROM reserva WHERE id=?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            return p.executeUpdate() == 1;
        }
    }

    // Genera el próximo código: RES-0001, RES-0002, ...
    @Override
    public String siguienteCodigo() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1 AS n FROM reserva";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            r.next();
            return String.format("RES-%04d", r.getInt("n"));
        }
    }

    @Override
    public long contarActivasPorCliente(long clienteId, long excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE cliente_id=? AND estado<>'FINALIZADA' AND id<>?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, clienteId);
            p.setLong(2, excluirId);
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getLong(1);
            }
        }
    }

    @Override
    public long contarActivasPorTipo(String tipo, long excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE tipo_reserva=? AND estado<>'FINALIZADA' AND id<>?";

        try (Connection c = Conexion.obtenerConexion();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, tipo);
            p.setLong(2, excluirId);
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getLong(1);
            }
        }
    }
}
