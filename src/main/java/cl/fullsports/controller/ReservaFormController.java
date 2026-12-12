package cl.fullsports.controller;

import cl.fullsports.model.Clases;
import cl.fullsports.model.Cliente;
import cl.fullsports.model.Deporte;
import cl.fullsports.model.EstadoReserva;
import cl.fullsports.model.Horario;
import cl.fullsports.model.NivelClase;
import cl.fullsports.model.Reserva;
import cl.fullsports.model.TiempoLibre;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controlador de la ventana secundaria "Nueva / Editar reserva".
 * Recibe los datos desde MainController (setDatos) y devuelve la reserva
 * construida (getResultado). No guarda en la base de datos: eso lo hace
 * MainController a través del Repository.
 */
public class ReservaFormController {

    private static final String TIEMPO_LIBRE = "Tiempo Libre";
    private static final String CLASES = "Clases";

    @FXML private Label lblCodigo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Deporte> cbDeporte;
    @FXML private Spinner<Integer> spHoras;
    @FXML private ComboBox<Horario> cbHorario;
    @FXML private ComboBox<EstadoReserva> cbEstado;

    // Datos solo de Tiempo Libre
    @FXML private VBox panelTiempoLibre;
    @FXML private Spinner<Integer> spJugadores;
    @FXML private CheckBox chkImplementos;

    // Datos solo de Clases
    @FXML private VBox panelClases;
    @FXML private TextField txtEntrenador;
    @FXML private ComboBox<NivelClase> cbNivel;

    @FXML private Label lblCosto;
    @FXML private Label lblError;

    private long idReserva = 0;      // 0 = reserva nueva
    private EstadoReserva estadoOriginal = EstadoReserva.RESERVADA;
    private Reserva resultado = null; // queda en null si el usuario cancela

    @FXML
    public void initialize() {
        cbTipo.getItems().setAll(TIEMPO_LIBRE, CLASES);
        cbDeporte.getItems().setAll(Deporte.values());
        cbHorario.getItems().setAll(Horario.values());
        cbEstado.getItems().setAll(EstadoReserva.values());
        cbNivel.getItems().setAll(NivelClase.values());

        // Los spinners solo permiten valores dentro de las reglas del negocio
        spHoras.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 4, 1));
        spJugadores.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(4, 14, 4));

        cbEstado.setValue(EstadoReserva.RESERVADA);
        cbEstado.setDisable(true); // una reserva nueva siempre parte como RESERVADA

        // Mostrar solo el panel que corresponde al tipo elegido
        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarPanelSegunTipo());
        mostrarPanelSegunTipo();

        // Cada cambio en el formulario recalcula el costo
        cbCliente.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        cbTipo.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        cbDeporte.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        spHoras.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        cbHorario.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        spJugadores.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        chkImplementos.selectedProperty().addListener((obs, a, b) -> actualizarCosto());
        txtEntrenador.textProperty().addListener((obs, a, b) -> actualizarCosto());
        cbNivel.valueProperty().addListener((obs, a, b) -> actualizarCosto());
        actualizarCosto();
    }

    /**
     * Recibe los datos desde la ventana principal.
     * Si reserva es null, el formulario queda en modo "nueva"; si no, en modo "editar".
     */
    public void setDatos(List<Cliente> clientes, String codigo, Reserva reserva) {
        cbCliente.getItems().setAll(clientes);
        lblCodigo.setText(codigo);

        if (reserva == null) {
            return;
        }

        idReserva = reserva.getId();
        estadoOriginal = reserva.getEstado();
        cbEstado.setDisable(false); // al editar sí se puede cambiar el estado

        // Solo se ofrecen el estado actual y los siguientes (los estados no retroceden)
        cbEstado.getItems().clear();
        for (EstadoReserva e : EstadoReserva.values()) {
            if (e.ordinal() >= estadoOriginal.ordinal()) {
                cbEstado.getItems().add(e);
            }
        }

        // Buscar en la lista el cliente con el mismo id
        for (Cliente c : clientes) {
            if (c.getId() == reserva.getCliente().getId()) {
                cbCliente.setValue(c);
            }
        }

        cbDeporte.setValue(reserva.getDeporte());
        spHoras.getValueFactory().setValue(reserva.getDuracionHoras());
        cbHorario.setValue(reserva.getHorario());
        cbEstado.setValue(reserva.getEstado());

        if (reserva instanceof TiempoLibre t) {
            cbTipo.setValue(TIEMPO_LIBRE);
            spJugadores.getValueFactory().setValue(t.getCantidadJugadores());
            chkImplementos.setSelected(t.isArriendaImplementos());
        } else if (reserva instanceof Clases cl) {
            cbTipo.setValue(CLASES);
            txtEntrenador.setText(cl.getEntrenador());
            cbNivel.setValue(cl.getNivel());
        }
    }

    public Reserva getResultado() {
        return resultado;
    }

    @FXML
    private void guardar() {
        try {
            resultado = construirReserva();
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            // Mensaje de validación del modelo: se muestra en el formulario
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        resultado = null;
        cerrarVentana();
    }

    // Crea un TiempoLibre o una Clase con lo ingresado.
    // Si falta algo, el modelo lanza IllegalArgumentException con un mensaje claro.
    private Reserva construirReserva() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de reserva");
        }

        // Se crea con el estado original y luego se cambia con la regla de orden
        Reserva r;
        if (tipo.equals(TIEMPO_LIBRE)) {
            r = new TiempoLibre(idReserva, lblCodigo.getText(), cbCliente.getValue(),
                    cbDeporte.getValue(), spHoras.getValue(), cbHorario.getValue(), estadoOriginal,
                    spJugadores.getValue(), chkImplementos.isSelected());
        } else {
            r = new Clases(idReserva, lblCodigo.getText(), cbCliente.getValue(),
                    cbDeporte.getValue(), spHoras.getValue(), cbHorario.getValue(), estadoOriginal,
                    txtEntrenador.getText(), cbNivel.getValue());
        }
        r.cambiarEstado(cbEstado.getValue());
        return r;
    }

    private void mostrarPanelSegunTipo() {
        boolean esTiempoLibre = TIEMPO_LIBRE.equals(cbTipo.getValue());
        boolean esClases = CLASES.equals(cbTipo.getValue());

        panelTiempoLibre.setVisible(esTiempoLibre);
        panelTiempoLibre.setManaged(esTiempoLibre);
        panelClases.setVisible(esClases);
        panelClases.setManaged(esClases);
    }

    // Vista previa del costo: usa calcularCosto() de la subclase real (polimorfismo)
    private void actualizarCosto() {
        lblError.setText("");
        try {
            Reserva r = construirReserva();
            lblCosto.setText("Costo total: " + MainController.formatearPesos(r.calcularCosto())
                    + "   |   Abono inicial (30%): " + MainController.formatearPesos(r.calcularAbonoInicial()));
        } catch (IllegalArgumentException e) {
            lblCosto.setText("Complete los datos para ver el costo");
        }
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) lblCodigo.getScene().getWindow();
        ventana.close();
    }
}
