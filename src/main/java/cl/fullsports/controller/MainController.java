package cl.fullsports.controller;

import cl.fullsports.dao.ClienteDAOImpl;
import cl.fullsports.dao.ReservaDAOImpl;
import cl.fullsports.model.Cliente;
import cl.fullsports.model.Reserva;
import cl.fullsports.model.TipoCliente;
import cl.fullsports.repository.ClienteRepository;
import cl.fullsports.repository.ReservaRepository;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    // ===================== CLIENTES =====================

    // Campos del formulario de clientes
    @FXML private TextField rut;
    @FXML private TextField nombre;
    @FXML private TextField telefono;
    @FXML private ComboBox<TipoCliente> tipoCliente;
    @FXML private TextField filtroClientes;

    // Tabla de clientes y sus columnas
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Number> colId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colTipo;

    // ===================== RESERVAS =====================

    @FXML private TextField filtroReservas;
    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, String> colResCodigo;
    @FXML private TableColumn<Reserva, String> colResCliente;
    @FXML private TableColumn<Reserva, String> colResTipo;
    @FXML private TableColumn<Reserva, String> colResDeporte;
    @FXML private TableColumn<Reserva, Number> colResHoras;
    @FXML private TableColumn<Reserva, String> colResHorario;
    @FXML private TableColumn<Reserva, String> colResEstado;
    @FXML private TableColumn<Reserva, String> colResDetalle;
    @FXML private TableColumn<Reserva, String> colResCosto;
    @FXML private TableColumn<Reserva, String> colResAbono;
    @FXML private Label lblTotalAbonos;

    // Mensaje en la barra inferior
    @FXML private Label estado;

    // El controlador solo conoce los Repository (no SQL ni conexiones)
    private final ClienteRepository clientes = new ClienteRepository(new ClienteDAOImpl());
    private final ReservaRepository reservas = new ReservaRepository(new ReservaDAOImpl());

    // Listas observables: al cambiarlas, la tabla se actualiza sola.
    // FilteredList muestra solo los elementos que cumplen el filtro de búsqueda.
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private final FilteredList<Cliente> clientesFiltrados = new FilteredList<>(listaClientes);
    private final ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();
    private final FilteredList<Reserva> reservasFiltradas = new FilteredList<>(listaReservas);

    @FXML
    public void initialize() {
        configurarTablaClientes();
        configurarTablaReservas();
        cargarClientes();
        cargarReservas();
    }

    // ===================== CONFIGURACIÓN DE TABLAS =====================

    private void configurarTablaClientes() {
        tipoCliente.getItems().setAll(TipoCliente.values());

        // Qué dato muestra cada columna
        colId.setCellValueFactory(x -> new SimpleLongProperty(x.getValue().getId()));
        colRut.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getRut()));
        colNombre.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getTelefono()));
        colTipo.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getTipo().name()));

        tablaClientes.setItems(clientesFiltrados);

        // Filtro en tiempo real: se aplica cada vez que cambia el texto
        filtroClientes.textProperty().addListener((obs, anterior, texto) ->
                clientesFiltrados.setPredicate(c -> coincide(texto,
                        c.getRut(), c.getNombreCompleto(), c.getTelefono(), c.getTipo().name())));

        // Al seleccionar una fila, se copian sus datos al formulario
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                rut.setText(nuevo.getRut());
                nombre.setText(nuevo.getNombreCompleto());
                telefono.setText(nuevo.getTelefono());
                tipoCliente.setValue(nuevo.getTipo());
            }
        });
    }

    private void configurarTablaReservas() {
        colResCodigo.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getCodigo()));
        colResCliente.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getCliente().getNombreCompleto()));
        colResTipo.setCellValueFactory(x -> new SimpleStringProperty(nombreTipo(x.getValue())));
        colResDeporte.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getDeporte().name()));
        colResHoras.setCellValueFactory(x -> new SimpleLongProperty(x.getValue().getDuracionHoras()));
        colResHorario.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getHorario().name()));
        colResEstado.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getEstado().name()));
        // Polimorfismo: getDetalle(), calcularCosto() y calcularAbonoInicial()
        // se ejecutan según la clase real de cada reserva (TiempoLibre o Clases)
        colResDetalle.setCellValueFactory(x -> new SimpleStringProperty(x.getValue().getDetalle()));
        colResCosto.setCellValueFactory(x -> new SimpleStringProperty(formatearPesos(x.getValue().calcularCosto())));
        colResAbono.setCellValueFactory(x -> new SimpleStringProperty(formatearPesos(x.getValue().calcularAbonoInicial())));

        tablaReservas.setItems(reservasFiltradas);

        filtroReservas.textProperty().addListener((obs, anterior, texto) ->
                reservasFiltradas.setPredicate(r -> coincide(texto,
                        r.getCodigo(), r.getCliente().getNombreCompleto(), nombreTipo(r),
                        r.getDeporte().name(), r.getEstado().name())));
    }

    // Devuelve true si algún campo contiene el texto buscado (sin importar mayúsculas)
    private boolean coincide(String texto, String... campos) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        for (String campo : campos) {
            if (campo != null && campo.toLowerCase().contains(buscado)) {
                return true;
            }
        }
        return false;
    }

    // ===================== ACCIONES DE CLIENTES =====================

    @FXML
    private void cargarClientes() {
        try {
            listaClientes.setAll(clientes.listar());
            mensaje("Clientes cargados: " + listaClientes.size());
        } catch (SQLException e) {
            mensajeError("No se pudo conectar a la base de datos. Revise que MySQL esté encendido.\n" + e.getMessage());
        }
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
            long id = (seleccionado == null) ? 0 : seleccionado.getId();

            // El constructor valida los datos y lanza IllegalArgumentException si algo está mal
            Cliente c = new Cliente(id, rut.getText(), nombre.getText(),
                    telefono.getText(), tipoCliente.getValue());
            clientes.guardar(c);

            limpiarCliente();
            cargarClientes();
            cargarReservas(); // por si cambió el nombre de un cliente con reservas
            mensaje("Cliente guardado correctamente");
        } catch (IllegalArgumentException e) {
            mensajeError(e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            mensajeError("Ya existe un cliente con el RUT " + rut.getText().trim());
        } catch (SQLException e) {
            mensajeError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente c = tablaClientes.getSelectionModel().getSelectedItem();
        if (c == null) {
            mensajeError("Seleccione un cliente de la tabla");
            return;
        }
        if (!confirmar("¿Eliminar al cliente " + c.getNombreCompleto() + "?")) {
            return;
        }

        try {
            clientes.eliminar(c.getId());
            limpiarCliente();
            cargarClientes();
            mensaje("Cliente eliminado");
        } catch (SQLIntegrityConstraintViolationException e) {
            // La clave foránea impide borrar un cliente que tiene reservas
            mensajeError("No se puede eliminar: el cliente tiene reservas asociadas. Elimine primero sus reservas.");
        } catch (SQLException e) {
            mensajeError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarCliente() {
        rut.clear();
        nombre.clear();
        telefono.clear();
        tipoCliente.setValue(null);
        tablaClientes.getSelectionModel().clearSelection();
    }

    // ===================== ACCIONES DE RESERVAS =====================

    @FXML
    private void cargarReservas() {
        try {
            listaReservas.setAll(reservas.listar());
            lblTotalAbonos.setText("Abonos de reservas activas: "
                    + formatearPesos(reservas.totalAbonosActivos(listaReservas)));
            mensaje("Reservas cargadas: " + listaReservas.size());
        } catch (SQLException e) {
            mensajeError("No se pudo conectar a la base de datos. Revise que MySQL esté encendido.\n" + e.getMessage());
        }
    }

    @FXML
    private void nuevaReserva() {
        abrirFormularioReserva(null);
    }

    @FXML
    private void editarReserva() {
        Reserva r = tablaReservas.getSelectionModel().getSelectedItem();
        if (r == null) {
            mensajeError("Seleccione una reserva de la tabla");
            return;
        }
        abrirFormularioReserva(r);
    }

    @FXML
    private void eliminarReserva() {
        Reserva r = tablaReservas.getSelectionModel().getSelectedItem();
        if (r == null) {
            mensajeError("Seleccione una reserva de la tabla");
            return;
        }
        if (!confirmar("¿Eliminar la reserva " + r.getCodigo() + "?")) {
            return;
        }

        try {
            reservas.eliminar(r.getId());
            cargarReservas();
            mensaje("Reserva " + r.getCodigo() + " eliminada");
        } catch (SQLException e) {
            mensajeError("Error de base de datos: " + e.getMessage());
        }
    }

    /**
     * Abre la ventana secundaria del formulario de reservas.
     * Envía los datos al ReservaFormController (setDatos), espera a que se cierre
     * y recibe la reserva creada (getResultado) para guardarla con el Repository.
     */
    private void abrirFormularioReserva(Reserva reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/fullsports/view/reserva-form.fxml"));
            Parent vista = loader.load();
            ReservaFormController formulario = loader.getController();

            String codigo = (reservaAEditar == null) ? reservas.siguienteCodigo() : reservaAEditar.getCodigo();
            formulario.setDatos(clientes.listar(), codigo, reservaAEditar);

            Stage ventana = new Stage();
            ventana.setTitle(reservaAEditar == null ? "Nueva reserva" : "Editar reserva " + codigo);
            ventana.initModality(Modality.APPLICATION_MODAL); // bloquea la ventana principal
            ventana.initOwner(tablaReservas.getScene().getWindow());
            ventana.setScene(new Scene(vista));
            ventana.showAndWait(); // espera hasta que el usuario guarde o cancele

            Reserva resultado = formulario.getResultado();
            if (resultado == null) {
                mensaje("Operación cancelada");
                return;
            }

            reservas.guardar(resultado);
            cargarReservas();
            mensaje("Reserva " + resultado.getCodigo() + " guardada. Costo: "
                    + formatearPesos(resultado.calcularCosto()));
        } catch (IllegalArgumentException e) {
            // Límites del negocio (máximo de reservas activas)
            mensajeError(e.getMessage());
        } catch (IOException e) {
            mensajeError("No se pudo abrir el formulario de reservas: " + e.getMessage());
        } catch (SQLException e) {
            mensajeError("Error de base de datos: " + e.getMessage());
        }
    }

    // ===================== MÉTODOS DE APOYO =====================

    private String nombreTipo(Reserva r) {
        return r.getTipoReserva().equals("TIEMPO_LIBRE") ? "Tiempo Libre" : "Clases";
    }

    // Formato de pesos chilenos: 38000 -> $38.000
    public static String formatearPesos(int monto) {
        return "$" + NumberFormat.getIntegerInstance(Locale.of("es", "CL")).format(monto);
    }

    private boolean confirmar(String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mensaje(String s) {
        estado.setText(s);
    }

    private void mensajeError(String texto) {
        estado.setText("Error: " + texto);
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto, ButtonType.OK);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
