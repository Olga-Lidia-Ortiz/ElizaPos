package controlador;

import DAO.ClienteDAO;
import DAO.ProductoDAO;
import DAO.SesionDAO;
import DAO.VentaDAO;
import modelo.Cliente;
import modelo.Producto;
import modelo.Sesion;
import modelo.SesionActual;
import modelo.Usuario;
import modelo.Venta;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MenuPrincipalController {

    // --- CONTROLES DE INVENTARIO ---
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtStockActual;
    @FXML private TextField txtStockMinimo;
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, Double> colPrecioCompra;
    @FXML private TableColumn<Producto, Double> colPrecioVenta;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Integer> colStockMin;
    @FXML private DatePicker dpCaducidad;
    @FXML private TableColumn<Producto, String> colCaducidad;

    // --- CONTROLES DE CLIENTES ---
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private TextField txtClienteSaldo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colClienteId;
    @FXML private TableColumn<Cliente, String> colClienteNombre;
    @FXML private TableColumn<Cliente, String> colClienteTelefono;
    @FXML private TableColumn<Cliente, Double> colClienteSaldo;
    private int clienteSeleccionadoId = 0;

    // --- CONTROLES DE VENTAS ---
    @FXML private TextField txtVentaCodigo;
    @FXML private TextField txtVentaCantidad;
    @FXML private TableView<DetalleCarrito> tblCarrito;
    @FXML private TableColumn<DetalleCarrito, String> colCartCodigo;
    @FXML private TableColumn<DetalleCarrito, String> colCartNombre;
    @FXML private TableColumn<DetalleCarrito, Double> colCartPrecio;
    @FXML private TableColumn<DetalleCarrito, Integer> colCartCantidad;
    @FXML private TableColumn<DetalleCarrito, Double> colCartSubtotal;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private ComboBox<String> cmbMetodoPago;
    @FXML private Label lblTotalVenta;
    @FXML private TextField txtPagaCon;
    @FXML private Label lblCambio;
    private ObservableList<DetalleCarrito> listaCarrito = FXCollections.observableArrayList();

    // --- CONTROLES DE REPORTES ---
    @FXML private DatePicker dpFechaInicio;
    @FXML private DatePicker dpFechaFin;
    @FXML private Label lblReporteTotalVentas;
    @FXML private Label lblReporteNumVentas;
    @FXML private TableView<Venta> tblReporteVentas;
    @FXML private TableColumn<Venta, Integer> colRepIdVenta;
    @FXML private TableColumn<Venta, String> colRepFecha;
    @FXML private TableColumn<Venta, String> colRepCliente;
    @FXML private TableColumn<Venta, String> colRepPago;
    @FXML private TableColumn<Venta, Double> colRepTotal;
    @FXML private BarChart<String, Number> chartVentas;

    // --- BARRA DE SESIÓN ---
    @FXML private Label lblUsuarioSesion;
    @FXML private Label lblInicioSesion;
    @FXML private Label lblTiempoSesion;
    @FXML private Label lblCaducidadSesion;
    private Timeline relojSesion;

    // --- CONTROLES DE BITÁCORA DE SESIONES ---
    @FXML private DatePicker dpSesionInicio;
    @FXML private DatePicker dpSesionFin;
    @FXML private Label lblSesionesNum;
    @FXML private Label lblSesionesTiempoTotal;
    @FXML private TableView<Sesion> tblSesiones;
    @FXML private TableColumn<Sesion, String> colSesUsuario;
    @FXML private TableColumn<Sesion, String> colSesFechaInicio;
    @FXML private TableColumn<Sesion, String> colSesHoraInicio;
    @FXML private TableColumn<Sesion, String> colSesFechaSalida;
    @FXML private TableColumn<Sesion, String> colSesHoraSalida;
    @FXML private TableColumn<Sesion, String> colSesDuracion;
    @FXML private TableColumn<Sesion, String> colSesCaducidad;
    @FXML private TableColumn<Sesion, String> colSesEstado;

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Días de anticipación para avisar que un producto está por caducar. */
    private static final int DIAS_AVISO_CADUCIDAD = 7;

    // --- DAOs ---
    private SesionDAO sesionDAO = new SesionDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private VentaDAO ventaDAO = new VentaDAO();

    private double totalVentaActual = 0.0;

    @FXML
    public void initialize() {
        configurarTablas();
        cargarTablaProductos();
        cargarTablaClientes();
        cargarComboClientes();

        // Configurar Combo Método Pago
        cmbMetodoPago.setItems(FXCollections.observableArrayList("Efectivo", "Tarjeta", "Transferencia"));
        cmbMetodoPago.getSelectionModel().selectFirst();

        // Configurar Fechas Iniciales
        dpFechaInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dpFechaFin.setValue(LocalDate.now());
        dpSesionInicio.setValue(LocalDate.now());
        dpSesionFin.setValue(LocalDate.now());

        // Evento de selección en Tabla Productos
        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtCodigo.setText(newSel.getCodigo());
                txtNombre.setText(newSel.getNombre());
                txtDescripcion.setText(newSel.getDescripcion());
                txtPrecioCompra.setText(String.valueOf(newSel.getPrecioCompra()));
                txtPrecioVenta.setText(String.valueOf(newSel.getPrecioVenta()));
                txtStockActual.setText(String.valueOf(newSel.getStock()));
                txtStockMinimo.setText(String.valueOf(newSel.getStockMinimo()));
                dpCaducidad.setValue(newSel.getFechaCaducidad());
            }
        });

        // Evento de selección en Tabla Clientes
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                clienteSeleccionadoId = newSel.getId();
                txtClienteNombre.setText(newSel.getNombre());
                txtClienteTelefono.setText(newSel.getTelefono());
                txtClienteSaldo.setText(String.valueOf(newSel.getSaldo()));
            }
        });

        // Sesión: barra superior, bitácora y secuencia de inicio
        iniciarBarraSesion();
        consultarSesiones(null);
        Platform.runLater(this::mostrarSecuenciaInicio);
    }

    private void configurarTablas() {
        // Inventario
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colPrecioCompra.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrecioCompra()).asObject());
        colPrecioVenta.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrecioVenta()).asObject());
        colStock.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStock()).asObject());
        colStockMin.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockMinimo()).asObject());
        colCaducidad.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaCaducidad() != null ? d.getValue().getFechaCaducidad().format(FMT_FECHA) : "—"));
        // Colores: rojo = caducado, naranja = por caducar, amarillo = stock bajo
        tblProductos.setRowFactory(tv -> new TableRow<Producto>() {
            @Override
            protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setStyle(""); return; }
                LocalDate hoy = LocalDate.now();
                if (p.getFechaCaducidad() != null && p.getFechaCaducidad().isBefore(hoy)) {
                    setStyle("-fx-control-inner-background: #FFCDD2;");
                } else if (p.getFechaCaducidad() != null && !p.getFechaCaducidad().isAfter(hoy.plusDays(DIAS_AVISO_CADUCIDAD))) {
                    setStyle("-fx-control-inner-background: #FFE0B2;");
                } else if (p.getStock() <= p.getStockMinimo()) {
                    setStyle("-fx-control-inner-background: #FFF9C4;");
                } else {
                    setStyle("");
                }
            }
        });

        // Clientes
        colClienteId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());
        colClienteNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colClienteTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colClienteSaldo.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getSaldo()).asObject());

        // Carrito
        colCartCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colCartNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colCartPrecio.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrecio()).asObject());
        colCartCantidad.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCantidad()).asObject());
        colCartSubtotal.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getSubtotal()).asObject());
        tblCarrito.setItems(listaCarrito);

        // Reportes
        colRepIdVenta.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getIdVenta()).asObject());
        colRepFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFecha() != null ? d.getValue().getFecha().toString() : ""));
        colRepCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCliente()));
        colRepPago.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodoPago()));
        colRepTotal.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getTotal()).asObject());

        // Bitácora de sesiones
        colSesUsuario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreUsuario()));
        colSesFechaInicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaInicio().format(FMT_FECHA)));
        colSesHoraInicio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaInicio().format(FMT_HORA)));
        colSesFechaSalida.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaSalida() != null ? d.getValue().getFechaSalida().format(FMT_FECHA) : "En curso"));
        colSesHoraSalida.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaSalida() != null ? d.getValue().getFechaSalida().format(FMT_HORA) : "—"));
        colSesDuracion.setCellValueFactory(d -> new SimpleStringProperty(duracionDeSesion(d.getValue())));
        colSesCaducidad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaCaducidad().format(FMT_FECHA_HORA)));
        colSesEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
    }

    // ==========================================
    // --- MÓDULO CONTROL DE INVENTARIO ---
    // ==========================================

    @FXML
    private void guardarProducto(ActionEvent event) {
        try {
            Producto p = obtenerProductoFormulario();
            if (productoDAO.guardar(p)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Producto registrado correctamente.");
                limpiarCampos(null);
                cargarTablaProductos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo guardar el producto.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos inválidos", "Verifique los datos numéricos ingresados.");
        }
    }

    @FXML
    private void actualizarProducto(ActionEvent event) {
        try {
            Producto p = obtenerProductoFormulario();
            if (productoDAO.actualizar(p)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Producto actualizado correctamente.");
                limpiarCampos(null);
                cargarTablaProductos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el producto.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos inválidos", "Seleccione un producto válido.");
        }
    }

    @FXML
    private void eliminarProducto(ActionEvent event) {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Ingrese el código del producto a eliminar.");
            return;
        }
        if (productoDAO.eliminar(codigo)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Producto eliminado correctamente.");
            limpiarCampos(null);
            cargarTablaProductos();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el producto.");
        }
    }

    @FXML
    private void limpiarCampos(ActionEvent event) {
        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecioCompra.clear();
        txtPrecioVenta.clear();
        txtStockActual.clear();
        txtStockMinimo.clear();
        dpCaducidad.setValue(null);
        tblProductos.getSelectionModel().clearSelection();
    }

    private void cargarTablaProductos() {
        List<Producto> lista = productoDAO.listarProductos();
        tblProductos.setItems(FXCollections.observableArrayList(lista));
    }

    private Producto obtenerProductoFormulario() {
        Producto p = new Producto();
        p.setCodigo(txtCodigo.getText().trim());
        p.setNombre(txtNombre.getText().trim());
        p.setDescripcion(txtDescripcion.getText().trim());
        p.setPrecioCompra(Double.parseDouble(txtPrecioCompra.getText().trim()));
        p.setPrecioVenta(Double.parseDouble(txtPrecioVenta.getText().trim()));
        p.setStock(Integer.parseInt(txtStockActual.getText().trim()));
        p.setStockMinimo(Integer.parseInt(txtStockMinimo.getText().trim()));
        p.setFechaCaducidad(dpCaducidad.getValue());
        return p;
    }

    // ==========================================
    // --- MÓDULO CLIENTES ---
    // ==========================================

    @FXML
    private void guardarCliente(ActionEvent event) {
        try {
            Cliente c = new Cliente();
            c.setNombre(txtClienteNombre.getText().trim());
            c.setTelefono(txtClienteTelefono.getText().trim());
            c.setSaldo(Double.parseDouble(txtClienteSaldo.getText().trim()));

            if (clienteDAO.guardar(c)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente registrado exitosamente.");
                limpiarCamposCliente(null);
                cargarTablaClientes();
                cargarComboClientes();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo registrar el cliente.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Verifique que el saldo sea un número válido.");
        }
    }

    @FXML
    private void actualizarCliente(ActionEvent event) {
        if (clienteSeleccionadoId == 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un cliente de la tabla.");
            return;
        }
        try {
            Cliente c = new Cliente();
            c.setId(clienteSeleccionadoId);
            c.setNombre(txtClienteNombre.getText().trim());
            c.setTelefono(txtClienteTelefono.getText().trim());
            c.setSaldo(Double.parseDouble(txtClienteSaldo.getText().trim()));

            if (clienteDAO.actualizar(c)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente actualizado exitosamente.");
                limpiarCamposCliente(null);
                cargarTablaClientes();
                cargarComboClientes();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el cliente.");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Ingrese valores numéricos válidos.");
        }
    }

    @FXML
    private void eliminarCliente(ActionEvent event) {
        if (clienteSeleccionadoId == 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un cliente a eliminar.");
            return;
        }
        if (clienteDAO.eliminar(clienteSeleccionadoId)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente eliminado correctamente.");
            limpiarCamposCliente(null);
            cargarTablaClientes();
            cargarComboClientes();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el cliente.");
        }
    }

    @FXML
    private void limpiarCamposCliente(ActionEvent event) {
        txtClienteNombre.clear();
        txtClienteTelefono.clear();
        txtClienteSaldo.clear();
        clienteSeleccionadoId = 0;
        tblClientes.getSelectionModel().clearSelection();
    }

    private void cargarTablaClientes() {
        List<Cliente> lista = clienteDAO.listarClientes();
        tblClientes.setItems(FXCollections.observableArrayList(lista));
    }

    private void cargarComboClientes() {
        List<Cliente> lista = clienteDAO.listarClientes();
        cmbClientes.setItems(FXCollections.observableArrayList(lista));
    }

    // ==========================================
    // --- MÓDULO VENTAS & CARRITO ---
    // ==========================================

    @FXML
    private void agregarProductoCarrito(ActionEvent event) {
        String codigo = txtVentaCodigo.getText().trim();
        if (codigo.isEmpty()) return;

        Producto p = productoDAO.buscarPorCodigo(codigo);
        if (p == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "No encontrado", "Producto no registrado en inventario.");
            return;
        }

        if (p.getFechaCaducidad() != null && p.getFechaCaducidad().isBefore(LocalDate.now())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Producto caducado",
                    "«" + p.getNombre() + "» caducó el " + p.getFechaCaducidad().format(FMT_FECHA) + ". No se puede vender.");
            return;
        }

        int cantidad = 1;
        try {
            cantidad = Integer.parseInt(txtVentaCantidad.getText().trim());
        } catch (NumberFormatException ignored) {}

        if (p.getStock() < cantidad) {
            mostrarAlerta(Alert.AlertType.WARNING, "Stock Insuficiente", "Solo hay " + p.getStock() + " unidades disponibles.");
            return;
        }

        // Agregar o actualizar item en carrito
        boolean existe = false;
        for (DetalleCarrito item : listaCarrito) {
            if (item.getCodigo().equals(p.getCodigo())) {
                item.setCantidad(item.getCantidad() + cantidad);
                item.setSubtotal(item.getCantidad() * item.getPrecio());
                existe = true;
                break;
            }
        }

        if (!existe) {
            listaCarrito.add(new DetalleCarrito(p.getCodigo(), p.getNombre(), p.getPrecioVenta(), cantidad, p.getPrecioVenta() * cantidad));
        }

        tblCarrito.refresh();
        actualizarTotalVenta();
        txtVentaCodigo.clear();
        txtVentaCantidad.setText("1");
    }

    @FXML
    private void quitarProductoCarrito(ActionEvent event) {
        DetalleCarrito seleccionado = tblCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            listaCarrito.remove(seleccionado);
            actualizarTotalVenta();
        }
    }

    @FXML
    private void vaciarCarrito(ActionEvent event) {
        listaCarrito.clear();
        actualizarTotalVenta();
    }

    private void actualizarTotalVenta() {
        totalVentaActual = listaCarrito.stream().mapToDouble(DetalleCarrito::getSubtotal).sum();
        lblTotalVenta.setText(String.format("$%.2f", totalVentaActual));
        calcularCambio(null);
    }

    @FXML
    private void calcularCambio(KeyEvent event) {
        try {
            double pagaCon = Double.parseDouble(txtPagaCon.getText().trim());
            double cambio = pagaCon - totalVentaActual;
            lblCambio.setText(String.format("$%.2f", Math.max(0, cambio)));
        } catch (Exception e) {
            lblCambio.setText("$0.00");
        }
    }

    @FXML
    private void procesarVenta(ActionEvent event) {
        if (listaCarrito.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Carrito Vacío", "Agregue productos antes de realizar la venta.");
            return;
        }

        Venta venta = new Venta();
        venta.setUsuarioId(SesionActual.haySesion() ? SesionActual.getUsuario().getId() : 1);
        Cliente cliente = cmbClientes.getValue();
        if (cliente != null) venta.setClienteId(cliente.getId());
        venta.setTotal(totalVentaActual);
        venta.setMetodoPago(cmbMetodoPago.getValue());

        if (ventaDAO.registrarVenta(venta)) {
            // Descontar Stock
            for (DetalleCarrito item : listaCarrito) {
                productoDAO.descontarStock(item.getCodigo(), item.getCantidad());
            }

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Venta procesada con éxito.");
            vaciarCarrito(null);
            cargarTablaProductos();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al procesar la transacción.");
        }
    }

    // ==========================================
    // --- MÓDULO REPORTES & EXPORTACIÓN ---
    // ==========================================

    @FXML
    private void generarReporte(ActionEvent event) {
        LocalDate inicio = dpFechaInicio.getValue();
        LocalDate fin = dpFechaFin.getValue();

        if (inicio == null || fin == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione las fechas de inicio y fin.");
            return;
        }

        List<Venta> ventas = ventaDAO.obtenerVentasPorRango(inicio, fin);
        tblReporteVentas.setItems(FXCollections.observableArrayList(ventas));

        double totalMonto = ventas.stream().mapToDouble(Venta::getTotal).sum();
        lblReporteTotalVentas.setText(String.format("$%.2f", totalMonto));
        lblReporteNumVentas.setText(String.valueOf(ventas.size()));

        chartVentas.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Ventas acumuladas");

        Map<String, Double> ventasPorDia = new HashMap<>();
        for (Venta v : ventas) {
            String fechaStr = v.getFecha() != null ? v.getFecha().toLocalDateTime().toLocalDate().toString() : "Sin fecha";
            ventasPorDia.put(fechaStr, ventasPorDia.getOrDefault(fechaStr, 0.0) + v.getTotal());
        }

        for (Map.Entry<String, Double> entry : ventasPorDia.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        chartVentas.getData().add(series);
    }

    @FXML
    private void exportarPDF(ActionEvent event) {
        List<Venta> lista = tblReporteVentas.getItems();
        if (lista == null || lista.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin registros", "No existen datos cargados en la tabla.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte en PDF");
        fileChooser.setInitialFileName("Reporte_Ventas.pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos PDF", "*.pdf"));
        File file = fileChooser.showSaveDialog(tblReporteVentas.getScene().getWindow());

        if (file != null) {
            try {
                Document doc = new Document();
                PdfWriter.getInstance(doc, new FileOutputStream(file));
                doc.open();

                doc.add(new Paragraph("REPORTE DE VENTAS - PAPELERÍA ELIZABETH"));
                doc.add(new Paragraph("Periodo: " + dpFechaInicio.getValue() + " a " + dpFechaFin.getValue()));
                doc.add(new Paragraph("Total Vendido: " + lblReporteTotalVentas.getText()));
                doc.add(new Paragraph(" "));

                PdfPTable tabla = new PdfPTable(5);
                tabla.addCell("ID Venta");
                tabla.addCell("Fecha");
                tabla.addCell("Cliente");
                tabla.addCell("Método Pago");
                tabla.addCell("Total ($)");

                for (Venta v : lista) {
                    tabla.addCell(String.valueOf(v.getIdVenta()));
                    tabla.addCell(v.getFecha() != null ? v.getFecha().toString() : "");
                    tabla.addCell(v.getNombreCliente());
                    tabla.addCell(v.getMetodoPago());
                    tabla.addCell(String.format("%.2f", v.getTotal()));
                }

                doc.add(tabla);
                doc.close();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Reporte PDF guardado correctamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo generar el documento PDF: " + e.getMessage());
            }
        }
    }

    @FXML
    private void exportarExcel(ActionEvent event) {
        List<Venta> lista = tblReporteVentas.getItems();
        if (lista == null || lista.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin registros", "No existen datos cargados en la tabla.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte en Excel");
        fileChooser.setInitialFileName("Reporte_Ventas.xlsx");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos Excel", "*.xlsx"));
        File file = fileChooser.showSaveDialog(tblReporteVentas.getScene().getWindow());

        if (file != null) {
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Ventas");

                Row headerRow = sheet.createRow(0);
                String[] columnas = {"ID Venta", "Fecha", "Cliente", "Método Pago", "Total ($)"};
                for (int i = 0; i < columnas.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(columnas[i]);
                }

                int rowIdx = 1;
                for (Venta v : lista) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(v.getIdVenta());
                    row.createCell(1).setCellValue(v.getFecha() != null ? v.getFecha().toString() : "");
                    row.createCell(2).setCellValue(v.getNombreCliente());
                    row.createCell(3).setCellValue(v.getMetodoPago());
                    row.createCell(4).setCellValue(v.getTotal());
                }

                try (FileOutputStream fileOut = new FileOutputStream(file)) {
                    workbook.write(fileOut);
                }
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Archivo Excel generado correctamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo generar la hoja Excel: " + e.getMessage());
            }
        }
    }

    // ==========================================
    // --- MÓDULO SESIONES (inicio / salida / duración / caducidad) ---
    // ==========================================

    /** Arranca el reloj de la barra superior: tiempo en el sistema y control de caducidad de la sesión. */
    private void iniciarBarraSesion() {
        if (!SesionActual.haySesion()) return;
        Usuario u = SesionActual.getUsuario();
        lblUsuarioSesion.setText("👤 " + u.getNombre() + (u.getRol() != null ? " (" + u.getRol() + ")" : ""));
        lblInicioSesion.setText("Inicio: " + SesionActual.getInicio().format(FMT_FECHA_HORA));
        lblCaducidadSesion.setText("Sesión vigente hasta: " + SesionActual.getCaducidad().format(FMT_FECHA_HORA));

        relojSesion = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> actualizarRelojSesion()));
        relojSesion.setCycleCount(Timeline.INDEFINITE);
        relojSesion.play();
        actualizarRelojSesion();
    }

    private void actualizarRelojSesion() {
        if (!SesionActual.haySesion()) return;
        LocalDateTime ahora = LocalDateTime.now();
        long seg = ChronoUnit.SECONDS.between(SesionActual.getInicio(), ahora);
        lblTiempoSesion.setText("⏱ En el sistema: " + Sesion.formatoDuracion(seg));

        if (!ahora.isBefore(SesionActual.getCaducidad())) {
            // La sesión caducó: se registra la salida y se regresa al login
            finalizarSesion("CADUCADA");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sesión caducada",
                    "Su sesión caducó. Vuelva a iniciar sesión.");
            volverAlLogin();
        }
    }

    /** Registra fecha/hora de salida y duración. Se puede llamar varias veces: solo la primera surte efecto. */
    public void finalizarSesion(String estado) {
        if (relojSesion != null) relojSesion.stop();
        if (!SesionActual.haySesion()) return;
        sesionDAO.cerrarSesion(SesionActual.getSesionId(), LocalDateTime.now(), estado);
        SesionActual.limpiar();
    }

    @FXML
    private void cerrarSesion(ActionEvent event) {
        finalizarSesion("CERRADA");
        volverAlLogin();
    }

    private void volverAlLogin() {
        try {
            Stage actual = (Stage) tblProductos.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));
            Stage login = new Stage();
            login.setTitle("Papelería Elizabeth - Punto de Venta");
            login.setScene(new Scene(root, 800, 500));
            login.setResizable(false);
            login.show();
            actual.close();
        } catch (Exception e) {
            e.printStackTrace();
            Platform.exit();
        }
    }

    private String duracionDeSesion(Sesion s) {
        if (s.getDuracionSegundos() != null) return Sesion.formatoDuracion(s.getDuracionSegundos());
        // Sesión abierta: tiempo transcurrido hasta ahora
        return Sesion.formatoDuracion(ChronoUnit.SECONDS.between(s.getFechaInicio(), LocalDateTime.now())) + " (en curso)";
    }

    @FXML
    private void consultarSesiones(ActionEvent event) {
        LocalDate desde = dpSesionInicio.getValue();
        LocalDate hasta = dpSesionFin.getValue();
        if (desde == null || hasta == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione las fechas de inicio y fin.");
            return;
        }
        // El administrador ve a todos; los empleados solo sus propias sesiones
        Integer filtroUsuario = SesionActual.esAdmin() || !SesionActual.haySesion() ? null : SesionActual.getUsuario().getId();
        List<Sesion> sesiones = sesionDAO.listarPorRango(desde, hasta, filtroUsuario);
        tblSesiones.setItems(FXCollections.observableArrayList(sesiones));

        long total = sesiones.stream()
                .filter(x -> x.getDuracionSegundos() != null)
                .mapToLong(Sesion::getDuracionSegundos).sum();
        lblSesionesNum.setText(String.valueOf(sesiones.size()));
        lblSesionesTiempoTotal.setText(Sesion.formatoDuracion(total));
    }

    /** "Secuencia de inicio": resumen paso a paso al entrar (sesión, último acceso, alertas de inventario). */
    private void mostrarSecuenciaInicio() {
        if (!SesionActual.haySesion()) return;
        Usuario u = SesionActual.getUsuario();
        Sesion ultima = sesionDAO.ultimaSesionCerrada(u.getId(), SesionActual.getSesionId());
        long totalSeg = sesionDAO.tiempoTotalUsuario(u.getId());

        LocalDate hoy = LocalDate.now();
        long stockBajo = 0, porCaducar = 0, caducados = 0;
        for (Producto p : productoDAO.listarProductos()) {
            if (p.getStock() <= p.getStockMinimo()) stockBajo++;
            if (p.getFechaCaducidad() != null) {
                if (p.getFechaCaducidad().isBefore(hoy)) caducados++;
                else if (!p.getFechaCaducidad().isAfter(hoy.plusDays(DIAS_AVISO_CADUCIDAD))) porCaducar++;
            }
        }

        List<String> pasos = new ArrayList<>();
        pasos.add("✔ Conexión con la base de datos establecida");
        pasos.add("✔ Bienvenido(a), " + u.getNombre());
        pasos.add("✔ Sesión iniciada: " + SesionActual.getInicio().format(FMT_FECHA) + " a las " + SesionActual.getInicio().format(FMT_HORA));
        pasos.add("✔ Sesión vigente hasta: " + SesionActual.getCaducidad().format(FMT_FECHA_HORA));
        if (ultima == null) {
            pasos.add("✔ Primer acceso registrado para este usuario");
        } else {
            pasos.add("✔ Última salida: " + ultima.getFechaSalida().format(FMT_FECHA_HORA)
                    + " (duró " + Sesion.formatoDuracion(ultima.getDuracionSegundos() != null ? ultima.getDuracionSegundos() : 0) + ")");
        }
        pasos.add("✔ Tiempo total acumulado en el sistema: " + Sesion.formatoDuracion(totalSeg));
        pasos.add(stockBajo > 0 ? "⚠ " + stockBajo + " producto(s) con stock bajo" : "✔ Inventario sin faltantes");
        pasos.add(caducados + porCaducar > 0
                ? "⚠ " + caducados + " caducado(s) y " + porCaducar + " por caducar en " + DIAS_AVISO_CADUCIDAD + " días"
                : "✔ Sin productos caducados ni por caducar");

        VBox caja = new VBox(8);
        caja.setPadding(new Insets(20));
        caja.setMinWidth(460);
        List<Label> etiquetas = new ArrayList<>();
        for (String paso : pasos) {
            Label l = new Label(paso);
            l.setVisible(false);
            l.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (paso.startsWith("⚠") ? "#B71C1C" : "#3A2B5B") + ";");
            etiquetas.add(l);
            caja.getChildren().add(l);
        }

        Dialog<Void> dialogo = new Dialog<>();
        dialogo.setTitle("Secuencia de inicio");
        dialogo.setHeaderText("Iniciando Punto de Venta - Papelería Elizabeth");
        if (tblProductos.getScene() != null) dialogo.initOwner(tblProductos.getScene().getWindow());
        dialogo.getDialogPane().setContent(caja);
        dialogo.getDialogPane().getButtonTypes().add(new ButtonType("Continuar", ButtonBar.ButtonData.OK_DONE));

        // Cada paso aparece uno tras otro
        Timeline secuencia = new Timeline();
        for (int i = 0; i < etiquetas.size(); i++) {
            Label l = etiquetas.get(i);
            secuencia.getKeyFrames().add(new KeyFrame(javafx.util.Duration.millis(350L * (i + 1)), e -> l.setVisible(true)));
        }
        secuencia.play();
        dialogo.setOnHidden(e -> secuencia.stop());
        dialogo.showAndWait();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // --- CLASE AUXILIAR PARA CARRITO DE VENTAS ---
    public static class DetalleCarrito {
        private String codigo;
        private String nombre;
        private double precio;
        private int cantidad;
        private double subtotal;

        public DetalleCarrito(String codigo, String nombre, double precio, int cantidad, double subtotal) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.precio = precio;
            this.cantidad = cantidad;
            this.subtotal = subtotal;
        }

        public String getCodigo() { return codigo; }
        public String getNombre() { return nombre; }
        public double getPrecio() { return precio; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    }
}