package interfaz.mobimedline_sistema.controllers;

import interfaz.mobimedline_sistema.Insumo;
import interfaz.mobimedline_sistema.ODC;
import interfaz.mobimedline_sistema.Producto;
import interfaz.mobimedline_sistema.service.ProductoService;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
/**
 *
 * @author engel
 */
public class NuevaODCController {
    @FXML
    private Button btnBorrar;

    @FXML
    private Button btnMas1;

    @FXML
    private Button btnSave;

    @FXML
    private ComboBox<Producto> cmbMobiliario;

    @FXML
    private Label lblCantidad;

    @FXML
    private Label lblFolio;

    @FXML
    private Label lblGenerar;

    @FXML
    private Label lblLista;

    @FXML
    private Label lblProducto;

    @FXML
    private TableView<Producto> tablevTabla;

    @FXML
    private TableColumn<Producto, String> tcAccion;

    @FXML
    private TableColumn<Producto, Integer> tcCantidad;

    @FXML
    private TableColumn<Producto, String> tcDescripcion;

    @FXML
    private TableColumn<Producto, String> tcId;

    @FXML
    private TextArea txtAreaEspecificaciones;

    @FXML
    private TextField txtFieldCantidad;

    @FXML
    void eliminarProducto(ActionEvent event) {
    }
    
    private ODC ordenActual = new ODC();
    
    @FXML
    public void initialize() {
        // 1. Indicarle al ComboBox que muestre únicamente el nombre del Producto
        cmbMobiliario.setConverter(new StringConverter<Producto>() {
            @Override
            public String toString(Producto producto) {
                return (producto != null) ? producto.getDescripcion() : "";
            }

            @Override
            public Producto fromString(String string) {
                return null;
            }
        });

        // 2. Pedir los productos al intermediario y cargarlos en el ComboBox
        List<Producto> listaProductos = ProductoService.obtenerProductos();
        if (listaProductos != null) {
            cmbMobiliario.setItems(FXCollections.observableArrayList(listaProductos));
        }
        
        cmbMobiliario.setPromptText("Seleccione un mobiliario...");
        
        cmbMobiliario.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                cargarEspecificacionesProducto(newValue);
            } else {
                txtAreaEspecificaciones.clear();
            }
        });
        
        txtFieldCantidad.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtFieldCantidad.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        
        tcId.setCellValueFactory(new PropertyValueFactory<>("sku"));
        tcDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        tcCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        
       tablevTabla.setItems(FXCollections.observableArrayList(ordenActual.getProductos()));
        
    }
    
    private void cargarEspecificacionesProducto(Producto productoSeleccionado) {
        // Limpiamos el área de texto antes de cargar los nuevos datos
        txtAreaEspecificaciones.clear();

        // Suponiendo que tu clase Producto tiene un método como getInsumos() o similar
        // que devuelve una lista de insumos o especificaciones:
        List<Insumo> listaInsumos = productoSeleccionado.getInsumos(); // Ajusta el nombre del método según tu clase Producto

        if (listaInsumos != null && !listaInsumos.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Insumo insumo : listaInsumos) {
                // Aquí adaptas los métodos de tu clase Insumo (ej. getNombre(), getCantidad(), etc.)
                sb.append("- ").append(insumo.getNombre())
                  .append(" (Cant: ").append(insumo.getCantidad()).append(")\n");
            }
            // Mostramos el resultado formateado en el TextArea
            txtAreaEspecificaciones.setText(sb.toString());
        } else {
            txtAreaEspecificaciones.setText("Este producto no cuenta con insumos especificados.");
        }
    }
    
    @FXML
    void agregarProductoATabla(ActionEvent event) {
        Producto productoSeleccionado = cmbMobiliario.getValue();
        String textoCantidad = txtFieldCantidad.getText();

        if (productoSeleccionado == null) {
            System.out.println("Por favor, seleccione un mobiliario.");
            return;
        }

        if (textoCantidad == null || textoCantidad.trim().isEmpty()) {
            System.out.println("Por favor, ingrese una cantidad válida.");
            return;
        }

        int cantidad = Integer.parseInt(textoCantidad);
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor a 0.");
            return;
        }

        // AQUÍ USAMOS TU PROPIO MÉTODO DE LA CLASE ODC:
        // Este método ya se encarga de verificar si existe, actualizar la cantidad o agregarlo como nuevo.
        ordenActual.actualizarOAgregarProducto(productoSeleccionado, cantidad);

        // Actualizamos la vista de la tabla refrescando los elementos desde la ODC
        tablevTabla.setItems(FXCollections.observableArrayList(ordenActual.getProductos()));
        tablevTabla.refresh();

        // Limpiamos campos para una nueva captura
        cmbMobiliario.getSelectionModel().clearSelection();
        txtFieldCantidad.clear();
        txtAreaEspecificaciones.clear();
        
        System.out.println("Producto agregado a la ODC actual.");
    }
    
    @FXML
    void limpiarLista(ActionEvent event) {
        // Vaciamos los productos de la ODC actual usando tu método en ODC
        ordenActual.vaciarOrden();
        
        // Refrescamos la tabla y limpiamos la interfaz
        tablevTabla.setItems(FXCollections.observableArrayList(ordenActual.getProductos()));
        tablevTabla.refresh();
        txtAreaEspecificaciones.clear();
        cmbMobiliario.getSelectionModel().clearSelection();
        txtFieldCantidad.clear();
        
        System.out.println("[UI] Lista de la orden limpiada.");
    }
    
    @FXML
    void generarRecibo(ActionEvent event) {
        // 1. Validar que la orden tenga al menos un producto antes de generarla
        if (ordenActual.getProductos() == null || ordenActual.getProductos().isEmpty()) {
            System.out.println("[Error] No se puede generar el recibo: La orden está vacía.");
            return;
        }

        // 2. Asignamos el estado correspondiente a la orden
        ordenActual.setEstado("Emitida"); 
        
        System.out.println("Productos antes de guardar: " + ordenActual.getProductos().size());

        // 3. Guardar la ODC utilizando el servicio (respetando el switch de datos)
        boolean guardadoExitoso = ProductoService.guardarODC(ordenActual);

        if (guardadoExitoso) {
            System.out.println("[Éxito] ODC generada y guardada correctamente con ID: " + ordenActual.getIdODC());
            /*
            // 4. Limpiamos la vista y preparamos una nueva ODC limpia
            limpiarLista(event);
            ordenActual = new ODC();
            */
            ordenActual = new ODC();
            tablevTabla.setItems(FXCollections.observableArrayList(ordenActual.getProductos()));
            tablevTabla.refresh();
            txtAreaEspecificaciones.clear();
            cmbMobiliario.getSelectionModel().clearSelection();
            txtFieldCantidad.clear();
            System.out.println("[UI] Vista limpiada para una nueva orden.");
        } else {
            System.out.println("[Error] No se pudo guardar la ODC.");
        }
    }
}
