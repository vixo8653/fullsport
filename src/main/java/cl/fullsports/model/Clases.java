package cl.fullsports.model;

public class Clases extends Reserva {

    private String entrenador;
    private NivelClase nivel;

    public Clases(long id, String codigo, Cliente cliente, Deporte deporte, int horas,
                  Horario horario, EstadoReserva estado, String entrenador, NivelClase nivel) {
        super(id, codigo, cliente, deporte, horas, horario, estado);
        setEntrenador(entrenador);
        setNivel(nivel);
    }

    public Clases(String codigo, Cliente cliente, Deporte deporte, int horas,
                  Horario horario, String entrenador, NivelClase nivel) {
        this(0, codigo, cliente, deporte, horas, horario, EstadoReserva.RESERVADA, entrenador, nivel);
    }

    public String getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(String v) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("El entrenador es obligatorio");
        }
        entrenador = v.trim();
    }

    public NivelClase getNivel() {
        return nivel;
    }

    public void setNivel(NivelClase v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione el nivel de la clase");
        }
        nivel = v;
    }

    @Override
    public int calcularCosto() {
        int costo = 20000 * getDuracionHoras();
        if (nivel == NivelClase.AVANZADO) {
            costo += 4000;
        }
        costo += recargoNocturno();
        return costo;
    }

    @Override
    public String getDetalle() {
        return "Entrenador: " + entrenador + " (" + nivel + ")";
    }

    @Override
    public String getTipoReserva() {
        return "CLASES";
    }
}
