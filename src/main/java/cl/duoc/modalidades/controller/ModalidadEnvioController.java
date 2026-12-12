//Controlador que captura los eventos (botones/ componentes de la tabla y componentes visuales)
package cl.duoc.modalidades.controller;

import cl.duoc.modalidades.dao.PersistenciaException;
import cl.duoc.modalidades.model.Estandar;
import cl.duoc.modalidades.model.Expres;
import cl.duoc.modalidades.model.ModalidadEnvio;
import cl.duoc.modalidades.repository.ModalidadEnvioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class ModalidadEnvioController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<ModalidadEnvio> tblModalidades;
    @FXML private TableColumn<ModalidadEnvio, String> colCodigo;
    @FXML private TableColumn<ModalidadEnvio, String> colNombre;
    @FXML private TableColumn<ModalidadEnvio, String> colTipo;
    @FXML private TableColumn<ModalidadEnvio, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private VBox boxCamposTipo;
    @FXML private Label lblTituloCamposTipo;
    @FXML private TextField txtTarifaBase;
    @FXML private Label lblDetalleCalculo;

    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;

    @FXML private VBox boxConfirmacionEliminar;
    @FXML private Label lblConfirmacion;
    @FXML private Button btnConfirmarEliminar;
    @FXML private Button btnCancelarEliminar;

    @FXML private Label lblMensaje;

    private final ModalidadEnvioRepository repository = new ModalidadEnvioRepository();
    private final ObservableList<ModalidadEnvio> listaModalidades = FXCollections.observableArrayList();
    private final DecimalFormat formatoMoneda = crearFormatoMoneda();

    private ModalidadEnvio modalidadSeleccionada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        configurarEventos();
        cargarModalidades();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        colTipo.setCellValueFactory(cellData -> {
            ModalidadEnvio m = cellData.getValue();
            String tipo = (m instanceof Expres) ? "Expres" : "Estandar";
            return new SimpleStringProperty(tipo);
        });

        colResultado.setCellValueFactory(cellData -> {
            BigDecimal resultado = cellData.getValue().calcularResultado();
            return new SimpleStringProperty(formatoMoneda.format(resultado));
        });

        tblModalidades.setItems(listaModalidades);
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList("Estandar", "Expres"));
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Estandar", "Expres"));
        cmbFiltroTipo.setValue("Todos");
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarModalidades());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> filtrarModalidades());

        cmbTipo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));
        txtTarifaBase.textProperty().addListener((obs, anterior, nuevoValor) -> actualizarVistaPreviaCalculo());

        tblModalidades.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada != null) {
                cargarEnFormulario(seleccionada);
            }
        });
    }

    private void actualizarCamposPorTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            boxCamposTipo.setVisible(false);
            boxCamposTipo.setManaged(false);
            return;
        }

        boxCamposTipo.setVisible(true);
        boxCamposTipo.setManaged(true);

        if ("Estandar".equalsIgnoreCase(tipo)) {
            lblTituloCamposTipo.setText("Tarifa base Estándar ($):");
        } else {
            lblTituloCamposTipo.setText("Tarifa base Exprés ($):");
        }
        actualizarVistaPreviaCalculo();
    }

    private void actualizarVistaPreviaCalculo() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            return;
        }

        String textoTarifa = txtTarifaBase.getText() == null ? "" : txtTarifaBase.getText().trim();
        if (textoTarifa.isEmpty()) {
            lblDetalleCalculo.setText(
                    "Estandar".equalsIgnoreCase(tipo)
                            ? "Se mantiene el valor exacto de la tarifa base."
                            : "Se suma un 40% adicional a la tarifa base."
            );
            return;
        }

        try {
            BigDecimal base = new BigDecimal(textoTarifa);
            if (base.compareTo(BigDecimal.ZERO) <= 0) {
                lblDetalleCalculo.setText("Ingresa un monto mayor a 0.");
                return;
            }

            BigDecimal finalCalculado = "Expres".equalsIgnoreCase(tipo)
                    ? base.multiply(new BigDecimal("1.40"))
                    : base;

            lblDetalleCalculo.setText("Resultado final: " + formatoMoneda.format(finalCalculado));
        } catch (NumberFormatException e) {
            lblDetalleCalculo.setText("Ingresa un número válido sin puntos ni signos.");
        }
    }

    private void cargarModalidades() {
        try {
            List<ModalidadEnvio> todas = repository.listarTodas();
            listaModalidades.setAll(todas);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void filtrarModalidades() {
        String texto = txtBuscar.getText();
        String tipo = cmbFiltroTipo.getValue();

        try {
            List<ModalidadEnvio> filtradas = repository.buscar(texto, tipo);
            listaModalidades.setAll(filtradas);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void cargarEnFormulario(ModalidadEnvio modalidad) {
        modalidadSeleccionada = modalidad;
        ocultarConfirmacionEliminar();
        limpiarMensaje();

        txtCodigo.setText(modalidad.getCodigo());
        txtNombre.setText(modalidad.getNombre());

        if (modalidad instanceof Estandar estandar) {
            cmbTipo.setValue("Estandar");
            txtTarifaBase.setText(estandar.getTarifaBase().stripTrailingZeros().toPlainString());
        } else if (modalidad instanceof Expres expres) {
            cmbTipo.setValue("Expres");
            txtTarifaBase.setText(expres.getTarifaBase().stripTrailingZeros().toPlainString());
        }
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        txtCodigo.requestFocus();
        mostrarMensaje("Completa los datos para registrar una nueva modalidad.", false);
    }

    @FXML
    private void onGuardar() {
        ocultarConfirmacionEliminar();

        try {
            ModalidadEnvio modalidad = construirDesdeFormulario();

            if (modalidadSeleccionada == null) {
                repository.guardar(modalidad);
                mostrarMensaje("Modalidad " + modalidad.getCodigo() + " registrada correctamente.", false);
            } else {
                modalidad.setId(modalidadSeleccionada.getId());
                repository.actualizar(modalidad);
                mostrarMensaje("Modalidad " + modalidad.getCodigo() + " actualizada correctamente.", false);
            }

            limpiarFormulario();
            filtrarModalidades();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        limpiarMensaje();
    }

    @FXML
    private void onEliminar() {
        if (modalidadSeleccionada == null) {
            mostrarMensaje("Selecciona una modalidad de la tabla antes de eliminar.", true);
            return;
        }

        lblConfirmacion.setText("¿Eliminar \"" + modalidadSeleccionada.getCodigo() + " - "
                + modalidadSeleccionada.getNombre() + "\"?");
        boxConfirmacionEliminar.setVisible(true);
        boxConfirmacionEliminar.setManaged(true);
    }

    @FXML
    private void onConfirmarEliminar() {
        if (modalidadSeleccionada == null) {
            ocultarConfirmacionEliminar();
            return;
        }

        try {
            String codigoEliminado = modalidadSeleccionada.getCodigo();
            repository.eliminar(modalidadSeleccionada.getId());

            limpiarFormulario();
            filtrarModalidades();
            mostrarMensaje("Modalidad " + codigoEliminado + " eliminada.", false);
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelarEliminar() {
        ocultarConfirmacionEliminar();
    }

    private ModalidadEnvio construirDesdeFormulario() {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        String tipo = cmbTipo.getValue();
        String tarifaTexto = txtTarifaBase.getText() == null ? "" : txtTarifaBase.getText().trim();

        if (codigo.isEmpty()) {
            throw new IllegalArgumentException("Debes ingresar un código.");
        }
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("Debes ingresar un nombre descriptivo.");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Selecciona si la modalidad es Estándar o Exprés.");
        }
        if (tarifaTexto.isEmpty()) {
            throw new IllegalArgumentException("Debes ingresar la tarifa base.");
        }

        BigDecimal tarifaBase;
        try {
            tarifaBase = new BigDecimal(tarifaTexto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La tarifa base debe ser un valor numérico válido.");
        }

        if (tarifaBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La tarifa base debe ser mayor a 0.");
        }

        if ("Estandar".equalsIgnoreCase(tipo)) {
            return new Estandar(codigo, nombre, tarifaBase);
        }
        return new Expres(codigo, nombre, tarifaBase);
    }

    private void limpiarFormulario() {
        modalidadSeleccionada = null;
        tblModalidades.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.setValue(null);
        txtTarifaBase.clear();
        ocultarConfirmacionEliminar();
    }

    private void ocultarConfirmacionEliminar() {
        boxConfirmacionEliminar.setVisible(false);
        boxConfirmacionEliminar.setManaged(false);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError
                ? "-fx-font-size: 12px; -fx-text-fill: #c53030; -fx-font-weight: bold;"
                : "-fx-font-size: 12px; -fx-text-fill: #2f855a; -fx-font-weight: bold;");
    }

    private void limpiarMensaje() {
        lblMensaje.setText("");
    }

    private DecimalFormat crearFormatoMoneda() {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        return new DecimalFormat("$#,##0", simbolos);
    }
}