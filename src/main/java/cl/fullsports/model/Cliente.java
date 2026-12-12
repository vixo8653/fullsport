package cl.fullsports.model;

public class Cliente {

    private long id;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private TipoCliente tipo;

    public Cliente(long id, String rut, String nombreCompleto, String telefono, TipoCliente tipo) {
        this.id = id;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setTipo(tipo);
    }

    public Cliente(String rut, String nombreCompleto, String telefono, TipoCliente tipo) {
        this(0, rut, nombreCompleto, telefono, tipo);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String v) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("El RUT es obligatorio");
        }
        // Se guarda sin puntos y con K mayúscula: 12345678-5
        String limpio = v.trim().replace(".", "").toUpperCase();
        if (!esRutValido(limpio)) {
            throw new IllegalArgumentException("El RUT no es válido. Use el formato 12345678-5");
        }
        rut = limpio;
    }

    // Revisa el formato y calcula el dígito verificador (módulo 11)
    public static boolean esRutValido(String rut) {
        if (rut == null || !rut.matches("\\d{7,8}-[\\dK]")) {
            return false;
        }
        String numero = rut.substring(0, rut.indexOf('-'));
        char dvIngresado = rut.charAt(rut.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado;
        if (resto == 11) {
            dvCalculado = '0';
        } else if (resto == 10) {
            dvCalculado = 'K';
        } else {
            dvCalculado = (char) ('0' + resto);
        }
        return dvIngresado == dvCalculado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String v) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (v.trim().length() > 120) {
            throw new IllegalArgumentException("El nombre no puede superar los 120 caracteres");
        }
        nombreCompleto = v.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String v) {
        if (v == null || !v.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos, sin espacios ni +56");
        }
        telefono = v.trim();
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente v) {
        if (v == null) {
            throw new IllegalArgumentException("Seleccione el tipo de cliente");
        }
        tipo = v;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
