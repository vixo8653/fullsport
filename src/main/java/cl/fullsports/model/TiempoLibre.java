package cl.fullsports.model;

public class TiempoLibre extends Reserva {

    private int cantidadJugadores;
    private boolean arriendaImplementos;

    public TiempoLibre(long id, String codigo, Cliente cliente, Deporte deporte, int horas,
                       Horario horario, EstadoReserva estado, int jugadores, boolean implementos) {
        super(id, codigo, cliente, deporte, horas, horario, estado);
        setCantidadJugadores(jugadores);
        arriendaImplementos = implementos;
    }

    public TiempoLibre(String codigo, Cliente cliente, Deporte deporte, int horas,
                       Horario horario, int jugadores, boolean implementos) {
        this(0, codigo, cliente, deporte, horas, horario, EstadoReserva.RESERVADA, jugadores, implementos);
    }

    public int getCantidadJugadores() {
        return cantidadJugadores;
    }

    public void setCantidadJugadores(int v) {
        if (v < 4 || v > 14) {
            throw new IllegalArgumentException("Jugadores: mínimo 4 y máximo 14");
        }
        cantidadJugadores = v;
    }

    public boolean isArriendaImplementos() {
        return arriendaImplementos;
    }

    public void setArriendaImplementos(boolean v) {
        arriendaImplementos = v;
    }

    @Override
    public int calcularCosto() {
        int costo = 15000 * getDuracionHoras();
        if (arriendaImplementos) {
            costo += 3000;
        }
        costo += recargoNocturno();
        return costo;
    }

    @Override
    public String getDetalle() {
        String implementos = arriendaImplementos ? "con implementos" : "sin implementos";
        return cantidadJugadores + " jugadores, " + implementos;
    }

    @Override
    public String getTipoReserva() {
        return "TIEMPO_LIBRE";
    }
}
