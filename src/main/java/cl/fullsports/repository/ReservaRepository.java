package cl.fullsports.repository;

import cl.fullsports.dao.ReservaDAO;
import cl.fullsports.model.EstadoReserva;
import cl.fullsports.model.Reserva;
import cl.fullsports.model.TiempoLibre;

import java.sql.SQLException;
import java.util.List;

public class ReservaRepository {

    private static final int MAX_ACTIVAS_POR_CLIENTE = 3;
    private static final int MAX_ACTIVAS_TIEMPO_LIBRE = 8;
    private static final int MAX_ACTIVAS_CLASES = 5;

    private final ReservaDAO dao;

    public ReservaRepository(ReservaDAO dao) {
        this.dao = dao;
    }

    public List<Reserva> listar() throws SQLException {
        return dao.listar();
    }

    public void guardar(Reserva r) throws SQLException {
        // Las reservas finalizadas no cuentan para los límites.
        // Se pasa el id para que, al editar, la reserva no se cuente a sí misma.
        if (r.getEstado() != EstadoReserva.FINALIZADA) {
            long activasCliente = dao.contarActivasPorCliente(r.getCliente().getId(), r.getId());
            if (activasCliente >= MAX_ACTIVAS_POR_CLIENTE) {
                throw new IllegalArgumentException("El cliente ya tiene 3 reservas no finalizadas");
            }

            long activasTipo = dao.contarActivasPorTipo(r.getTipoReserva(), r.getId());
            long maximo = (r instanceof TiempoLibre) ? MAX_ACTIVAS_TIEMPO_LIBRE : MAX_ACTIVAS_CLASES;
            if (activasTipo >= maximo) {
                throw new IllegalArgumentException("Se alcanzó el máximo de " + maximo
                        + " reservas activas de " + r.getTipoReserva());
            }
        }

        // Si el id es 0 es una reserva nueva; si no, se actualiza
        if (r.getId() == 0) {
            dao.insertar(r);
        } else if (!dao.actualizar(r)) {
            throw new SQLException("Reserva no encontrada");
        }
    }

    public void eliminar(long id) throws SQLException {
        if (!dao.eliminar(id)) {
            throw new SQLException("No se eliminó la reserva");
        }
    }

    public String siguienteCodigo() throws SQLException {
        return dao.siguienteCodigo();
    }

    // Suma los abonos de las reservas no finalizadas.
    // Polimorfismo: cada reserva calcula su costo según su clase real (TiempoLibre o Clases).
    public int totalAbonosActivos(List<Reserva> lista) {
        int total = 0;
        for (Reserva r : lista) {
            if (r.getEstado() != EstadoReserva.FINALIZADA) {
                total += r.calcularAbonoInicial();
            }
        }
        return total;
    }
}
