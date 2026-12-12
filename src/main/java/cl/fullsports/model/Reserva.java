package cl.fullsports.model;

public abstract class Reserva implements Comprobable {

    private long id;
    private String codigo;
    private Cliente cliente;
    private Deporte deporte;
    private int duracionHoras;
    private Horario horario;
    private EstadoReserva estado;
    private int costoTotal;

    protected Reserva(long id, String codigo, Cliente cliente, Deporte deporte,
                      int duracionHoras, Horario horario, EstadoReserva estado) {
        this.id = id;
        setCodigo(codigo);
        setCliente(cliente);
        setDeporte(deporte);
        setDuracionHoras(duracionHoras);
        setHorario(horario);
        setEstado(estado);
    }

    // Cada subclase (TiempoLibre, Clases) calcula su costo a su manera
    public abstract int calcularCosto();

    public abstract String getTipoReserva();

    // Texto con los datos propios de cada subtipo (se muestra en la tabla)
    public abstract String getDetalle();

    public long getId() {
        return id;
    }

    public void setId(long v) {
        id = v;
    }

    public String getCodigo() {
        return codigo;
    }

    // Formato del caso (C5): RES- seguido de 4 dígitos, por ejemplo RES-0045
    public void setCodigo(String v) {
        if (v == null || !v.matches("RES-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato RES-0000 (ej: RES-0045)");
        }
        codigo = v;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione un cliente");
        }
        cliente = v;
    }

    public Deporte getDeporte() {
        return deporte;
    }

    public void setDeporte(Deporte v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione un deporte");
        }
        deporte = v;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int v) {
        if (v < 1 || v > 4) {
            throw new IllegalArgumentException("La duración debe ser entre 1 y 4 horas");
        }
        duracionHoras = v;
    }

    public Horario getHorario() {
        return horario;
    }

    public void setHorario(Horario v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione el horario");
        }
        horario = v;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione el estado de la reserva");
        }
        estado = v;
    }

    // Los estados avanzan en orden (C6): RESERVADA -> CONFIRMADA -> EN_USO -> FINALIZADA.
    // Se permite mantener el estado actual o avanzar, pero nunca retroceder.
    public void cambiarEstado(EstadoReserva nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("Seleccione el estado de la reserva");
        }
        if (nuevo.ordinal() < estado.ordinal()) {
            throw new IllegalArgumentException("No se puede volver de " + estado + " a " + nuevo
                    + ". Los estados solo avanzan.");
        }
        estado = nuevo;
    }

    public int getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(int v) {
        costoTotal = v;
    }

    protected int recargoNocturno() {
        return horario == Horario.NOCTURNO ? 5000 : 0;
    }

    private static final double PORCENTAJE_ABONO = 0.30;

    // El abono por defecto es el 30% del costo
    @Override
    public int calcularAbonoInicial() {
        return calcularAbonoInicial(PORCENTAJE_ABONO);
    }

    // Sobrecarga: mismo nombre, distinto parámetro (porcentaje entre 0 y 1)
    public int calcularAbonoInicial(double porcentaje) {
        if (porcentaje < 0 || porcentaje > 1) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 1");
        }
        return (int) Math.round(calcularCosto() * porcentaje);
    }

    @Override
    public String generarResumen() {
        return codigo + " | " + cliente.getNombreCompleto() + " | " + deporte + " | "
                + duracionHoras + " h | $" + calcularCosto()
                + " | Abono: $" + calcularAbonoInicial();
    }
}
