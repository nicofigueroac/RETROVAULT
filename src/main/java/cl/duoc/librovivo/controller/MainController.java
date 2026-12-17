package cl.duoc.librovivo.controller;

import cl.duoc.librovivo.dao.MaterialDAO;
import cl.duoc.librovivo.dao.MaterialDAOImpl;
import cl.duoc.librovivo.dao.PersistenciaException;
import cl.duoc.librovivo.model.ArticuloRetro;
import cl.duoc.librovivo.model.JuegoCD;
import cl.duoc.librovivo.model.JuegoCaset;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

public class MainController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCopias;
    @FXML private TextField txtAutor;
    @FXML private CheckBox chkBuenEstado;
    @FXML private CheckBox chkVendido;
    @FXML private TextField txtPesoGb;

    @FXML private TableView<ArticuloRetro> tblMateriales;
    @FXML private TableColumn<ArticuloRetro, Integer> colId;
    @FXML private TableColumn<ArticuloRetro, String> colTipo;
    @FXML private TableColumn<ArticuloRetro, String> colTitulo;
    @FXML private TableColumn<ArticuloRetro, Integer> colAnio;
    @FXML private TableColumn<ArticuloRetro, Integer> colCopias;
    @FXML private TableColumn<ArticuloRetro, String> colDetalle;
    @FXML private TableColumn<ArticuloRetro, String> colVendido;
    @FXML private TableColumn<ArticuloRetro, Double> colPrecioVenta;

    @FXML private Label lblMensaje;

    private final MaterialDAO materialDAO = new MaterialDAOImpl();
    private final ObservableList<ArticuloRetro> listaMateriales = FXCollections.observableArrayList();
    private ArticuloRetro seleccionadoEdicion;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(JuegoCaset.TIPO, JuegoCD.TIPO));
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));
        cmbTipo.getSelectionModel().selectFirst();

        configurarColumnas();
        configurarSeleccionTabla();
        cargarTabla();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()).asObject());
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colTitulo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitulo()));
        colAnio.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getAnioPublicacion()).asObject());
        colCopias.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCopiasDisponibles()).asObject());
        colVendido.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isVendido() ? "Sí" : "No"));
        colPrecioVenta.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().calcularPrecioVenta()).asObject());

        colDetalle.setCellValueFactory(cell -> {
            ArticuloRetro art = cell.getValue();
            if (art instanceof JuegoCaset caset) {
                String estado = caset.isBuenEstado() ? "Buen estado" : "Mal estado (+20%)";
                return new SimpleStringProperty("Autor: " + caset.getAutor() + " | " + estado);
            } else if (art instanceof JuegoCD cd) {
                return new SimpleStringProperty(String.format("Peso: %.2f GB", cd.getPesoGb()));
            }
            return new SimpleStringProperty("");
        });

        tblMateriales.setItems(listaMateriales);
    }

    private void configurarSeleccionTabla() {
        tblMateriales.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarFormularioDesdeArticulo(newSel);
            }
        });
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esCaset = JuegoCaset.TIPO.equals(tipo);
        boolean esCd = JuegoCD.TIPO.equals(tipo);

        if (txtAutor != null) {
            txtAutor.setDisable(!esCaset);
            if (!esCaset) txtAutor.clear();
        }
        if (chkBuenEstado != null) {
            chkBuenEstado.setDisable(!esCaset);
            if (!esCaset) chkBuenEstado.setSelected(false);
        }
        if (txtPesoGb != null) {
            txtPesoGb.setDisable(!esCd);
            if (!esCd) txtPesoGb.clear();
        }
    }

    private void cargarFormularioDesdeArticulo(ArticuloRetro seleccionada) {
        seleccionadoEdicion = seleccionada;
        cmbTipo.setValue(seleccionada.getTipo());
        txtTitulo.setText(seleccionada.getTitulo());
        txtAnio.setText(String.valueOf(seleccionada.getAnioPublicacion()));
        txtCopias.setText(String.valueOf(seleccionada.getCopiasDisponibles()));
        if (chkVendido != null) {
            chkVendido.setSelected(seleccionada.isVendido());
        }

        if (seleccionada instanceof JuegoCaset caset) {
            if (txtAutor != null) txtAutor.setText(caset.getAutor());
            if (chkBuenEstado != null) chkBuenEstado.setSelected(caset.isBuenEstado());
            if (txtPesoGb != null) txtPesoGb.clear();
        } else if (seleccionada instanceof JuegoCD cd) {
            if (txtPesoGb != null) txtPesoGb.setText(String.valueOf(cd.getPesoGb()));
            if (txtAutor != null) txtAutor.clear();
            if (chkBuenEstado != null) chkBuenEstado.setSelected(false);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            ArticuloRetro nuevo = construirArticuloDesdeFormulario();
            materialDAO.insertar(nuevo);
            cargarTabla();
            onLimpiar();
            mostrarMensaje("Material registrado correctamente.");
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarMensaje(ex.getMensajeParaVentana());
        }
    }

    @FXML
    private void onActualizar() {
        ArticuloRetro base = (seleccionadoEdicion != null)
                ? seleccionadoEdicion
                : tblMateriales.getSelectionModel().getSelectedItem();

        if (base == null) {
            mostrarMensaje("Selecciona un material de la tabla para actualizar.");
            return;
        }

        try {
            ArticuloRetro actualizado = construirArticuloDesdeFormulario();
            actualizado.setId(base.getId());
            materialDAO.actualizar(actualizado);
            cargarTabla();
            onLimpiar();
            mostrarMensaje("Material actualizado correctamente.");
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarMensaje(ex.getMensajeParaVentana());
        }
    }

    @FXML
    private void onEliminar() {
        ArticuloRetro seleccionada = tblMateriales.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona un material de la tabla para eliminar.");
            return;
        }

        try {
            materialDAO.eliminar(seleccionada.getId());
            cargarTabla();
            onLimpiar();
            mostrarMensaje("Material eliminado correctamente.");
        } catch (PersistenciaException ex) {
            mostrarMensaje(ex.getMensajeParaVentana());
        }
    }

    @FXML
    private void onVender() {
        ArticuloRetro seleccionada = tblMateriales.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Selecciona un material de la tabla para vender.");
            return;
        }

        try {
            double total = seleccionada.vender(1);
            materialDAO.actualizar(seleccionada);
            cargarTabla();
            mostrarMensaje(String.format("Venta realizada por \"%s\". Total: $%.0f", seleccionada.getTitulo(), total));
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarMensaje(ex.getMensajeParaVentana());
        }
    }

    @FXML
    private void onLimpiar() {
        seleccionadoEdicion = null;
        tblMateriales.getSelectionModel().clearSelection();
        txtTitulo.clear();
        txtAnio.clear();
        txtCopias.clear();
        if (txtAutor != null) txtAutor.clear();
        if (chkBuenEstado != null) chkBuenEstado.setSelected(false);
        if (chkVendido != null) chkVendido.setSelected(false);
        if (txtPesoGb != null) txtPesoGb.clear();
        cmbTipo.getSelectionModel().selectFirst();
        actualizarCamposPorTipo(cmbTipo.getValue());
        mostrarMensaje("");
    }

    private ArticuloRetro construirArticuloDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        String titulo = txtTitulo.getText();
        int anioPublicacion = leerEntero(txtAnio.getText(), "Año de publicación: debe ser un número entero válido.");
        int copiasDisponibles = leerEntero(txtCopias.getText(), "Copias disponibles: debe ser un número entero válido.");
        boolean vendido = (chkVendido != null) && chkVendido.isSelected();

        if (JuegoCaset.TIPO.equals(tipo)) {
            String autor = (txtAutor != null) ? txtAutor.getText() : "";
            boolean buenEstado = (chkBuenEstado != null) && chkBuenEstado.isSelected();
            return new JuegoCaset(titulo, anioPublicacion, copiasDisponibles, autor, buenEstado, vendido);
        } else if (JuegoCD.TIPO.equals(tipo)) {
            String textoPeso = (txtPesoGb != null) ? txtPesoGb.getText() : "";
            double pesoGb = leerDecimal(textoPeso, "Peso en GB: debe ser un número válido.");
            return new JuegoCD(titulo, anioPublicacion, copiasDisponibles, pesoGb, vendido, ArticuloRetro.VALOR_MINIMO_JUEGO);
        }

        throw new IllegalArgumentException("Debes seleccionar un tipo de material válido.");
    }

    private void cargarTabla() {
        try {
            List<ArticuloRetro> datos = materialDAO.obtenerTodos();
            listaMateriales.setAll(datos);
        } catch (PersistenciaException ex) {
            mostrarMensaje(ex.getMensajeParaVentana());
        }
    }

    private int leerEntero(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Double.parseDouble(valor.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarMensaje(String mensaje) {
        if (lblMensaje != null) {
            lblMensaje.setText(mensaje);
        }
    }
}