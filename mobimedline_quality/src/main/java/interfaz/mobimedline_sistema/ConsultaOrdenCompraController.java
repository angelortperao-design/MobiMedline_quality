/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package interfaz.mobimedline_sistema;

import interfaz.mobimedline_sistema.model.Usuarios;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.cell.ComboBoxTableCell;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import java.io.InputStream;


/**
 * FXML Controller class
 *
 * @author Mike
 */
public class ConsultaOrdenCompraController implements Initializable {
    
    @FXML
    private AnchorPane apContenedorCentro;

    @FXML
    private Button btnBuscar;

    @FXML
    private Button btnLimpiar;

    @FXML
    private Button btnVerdetalle;

    @FXML
    private ComboBox<String> cbEstado;

    @FXML
    private DatePicker dpFechaEmision;

    @FXML
    private Label lblAgregarUsuarioTitulo;

    @FXML
    private TextField tfIdOrden;

    @FXML
    private TableColumn<ODC, String> tlcEmision;

    @FXML
    private TableColumn<ODC, String> tlcEstatus;

    @FXML
    private TableColumn<ODC, String> tlcIdOrden;

    @FXML
    private TableColumn<ODC, String> tlcResponsable;

    @FXML
    private TableView<ODC> tlvLista;
    
    private ObservableList<ODC> listaOriginal = FXCollections.observableArrayList();
    private FilteredList<ODC> listaFiltrada;
   
    @FXML
    private void handleVerDetalles(ActionEvent event) {
        /*
        ODC seleccion = tlvLista.getSelectionModel().getSelectedItem();

        if (seleccion == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selección vacía");
            alert.setHeaderText(null);
            alert.setContentText("Por favor, seleccione una orden de la lista para ver sus detalles.");
            alert.showAndWait();
            return;
        }

        try {
            InputStream reportStream = getClass().getResourceAsStream("/reporte.jrxml");
            if (reportStream == null) {
                System.out.println("[Error Jasper] No se encontró el archivo 'reporte.jrxml'.");
                return;
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("ID_ODC", seleccion.getIdODC());
            parametros.put("FECHA_ODC", seleccion.getFechaODC());
            parametros.put("TIPO_ESPECIAL", seleccion.getTipoEspecial() ? "Sí (Especial)" : "No (Normal)");

            String nombreResponsable = (seleccion.getResponsable() != null) ? seleccion.getResponsable().getNombre() : "Almacén General";
            parametros.put("RESPONSABLE", nombreResponsable);

            // AQUÍ CONSTRUIMOS EL TEXTO CON LOS INSUMOS MULTIPLICADOS Y CONSOLIDADOS
            StringBuilder sbInsumos = new StringBuilder();
            for (Insumo insumo : seleccion.obtenerTotalesPorId()) {
                sbInsumos.append("• ")
                         .append(insumo.getNombre())
                         .append(": ")
                         .append(insumo.getCantidadPorUnidad()) // Ya incluye el cálculo cruzado por la cantidad del producto
                         .append(" un.\n");
            }
            parametros.put("TEXTO_INSUMOS", sbInsumos.toString());

            // DataSource principal con los productos de la ODC
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(seleccion.getProductos());

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, dataSource);
            JasperViewer.viewReport(jasperPrint, false);

            System.out.println("[Éxito] Ticket generado correctamente para la ODC: " + seleccion.getIdODC());

        } catch (JRException e) {
            e.printStackTrace();
            System.out.println("[Error Jasper] Ocurrió un error al generar el reporte: " + e.getMessage());
        }
        */
        ODC seleccion = tlvLista.getSelectionModel().getSelectedItem();

        if (seleccion == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Selección vacía");
            alert.setHeaderText(null);
            alert.setContentText("Por favor, seleccione una orden de la lista para ver sus detalles.");
            alert.showAndWait();
            return;
        }

        List<Producto> productos = seleccion.getProductos();
        if (productos == null || productos.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Sin productos");
            alert.setHeaderText(null);
            alert.setContentText("La orden seleccionada no cuenta con productos para mostrar en el ticket.");
            alert.showAndWait();
            return;
        }

        try {
            InputStream reportStream = getClass().getResourceAsStream("/reporte.jrxml");
            if (reportStream == null) {
                System.out.println("[Error Jasper] No se encontró el archivo 'reporte.jrxml'.");
                return;
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("ID_ODC", seleccion.getIdODC());
            parametros.put("FECHA_ODC", seleccion.getFechaODC());
            parametros.put("TIPO_ESPECIAL", seleccion.getTipoEspecial() ? "Sí (Especial)" : "No (Normal)");

            String nombreResponsable = (seleccion.getResponsable() != null)
                    ? seleccion.getResponsable().getNombre()
                    : "Almacén General";
            parametros.put("RESPONSABLE", nombreResponsable);

            // Ya usa tu método consolidado y multiplicado
            StringBuilder sbInsumos = new StringBuilder();
            for (Insumo insumo : seleccion.obtenerTotalesPorId()) {
                sbInsumos.append("• ")
                         .append(insumo.getNombre())
                         .append(": ")
                         .append(insumo.getCantidadPorUnidad())
                         .append(" un.\n");
            }
            parametros.put("TEXTO_INSUMOS", sbInsumos.toString());

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(productos);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, dataSource);

            if (jasperPrint.getPages().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Reporte vacío");
                alert.setHeaderText(null);
                alert.setContentText("El reporte no generó páginas.");
                alert.showAndWait();
                return;
            }

            JasperViewer.viewReport(jasperPrint, false);
            System.out.println("[Éxito] Ticket generado correctamente para la ODC: " + seleccion.getIdODC());

        } catch (JRException e) {
            e.printStackTrace();
            System.out.println("[Error Jasper] Ocurrió un error al generar el reporte: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleBuscar(ActionEvent event) {
        String idBusqueda = tfIdOrden.getText().trim().toLowerCase();
        Object estadoObj = cbEstado.getValue();
        String estadoBusqueda = (estadoObj != null) ? estadoObj.toString() : "";

        // 1. Obtener la fecha del DatePicker
        LocalDate fechaSeleccionada = dpFechaEmision.getValue();

        // Validación de campos vacíos
        if (idBusqueda.isEmpty() && fechaSeleccionada == null && estadoBusqueda.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Por favor, ingrese un criterio de búsqueda.");
            alert.showAndWait();
            return;
        }

        listaFiltrada.setPredicate(orden -> {
            // Filtro por ID y Estado
            boolean matchId = idBusqueda.isEmpty() || 
                             orden.getIdODC().toLowerCase().contains(idBusqueda);
            boolean matchEstado = estadoBusqueda.isEmpty() || 
                                 orden.getEstado().equalsIgnoreCase(estadoBusqueda);

            // 2. Filtro por Fecha con NORMALIZACIÓN
            boolean matchFecha = true;
            if (fechaSeleccionada != null) {
                /* Si tu ODC guarda la fecha como "2026-04-25", 
                   fechaSeleccionada.toString() devolverá exactamente "2026-04-25".
                   Usamos .trim() para evitar errores por espacios invisibles.
                */
                String fechaAComparar = fechaSeleccionada.toString(); 
                matchFecha = orden.getFechaODC().contains(fechaSeleccionada.toString());
            }

            return matchId && matchEstado && matchFecha;
        });

        // 3. Forzar actualización de la tabla (opcional pero recomendado)
        tlvLista.refresh();
    }
    
    @FXML
    private void handleLimpiar(ActionEvent event) {
        // 1. Limpiar componentes de entrada
        tfIdOrden.clear();
        dpFechaEmision.setValue(null);
        dpFechaEmision.getEditor().clear();
        cbEstado.getSelectionModel().clearSelection();

        // 2. Restaurar el predicado para mostrar todos los datos
        listaFiltrada.setPredicate(ODC -> true);

        // Opcional: Solicitar el foco en el primer campo de búsqueda
        tfIdOrden.requestFocus();
    }
    
    private void actualizarFiltro() {
        String idBusqueda = tfIdOrden.getText().trim().toLowerCase();
        String estadoBusqueda = (cbEstado.getValue() != null) ? cbEstado.getValue() : "";

        // Obtenemos el valor del calendario
        LocalDate fechaCalendario = dpFechaEmision.getValue();
        // Obtenemos lo que el usuario escribe manualmente (por si acaso)
        String textoFechaManual = dpFechaEmision.getEditor().getText().trim();

        listaFiltrada.setPredicate(orden -> {
            // 1. Lógica de ID
            boolean matchId = idBusqueda.isEmpty() || 
                             orden.getIdODC().toLowerCase().contains(idBusqueda);

            // 2. Lógica de Estado
            boolean matchEstado = estadoBusqueda.isEmpty() || 
                                 orden.getEstado().equalsIgnoreCase(estadoBusqueda);

            // 3. Lógica de Fecha (EL PUNTO CRÍTICO)
            boolean matchFecha = true;
            
            // Si el usuario seleccionó una fecha en el calendario
            if (fechaCalendario != null) {
                /* IMPORTANTE: Comparamos el String almacenado en la ODC 
                   con el String generado por el DatePicker (ISO_LOCAL_DATE: yyyy-MM-dd).
                */
                matchFecha = orden.getFechaODC().equals(fechaCalendario.toString());
            } 
            // Si no hay fecha en el calendario pero hay texto manual (ej. el usuario borró o escribió)
            else if (!textoFechaManual.isEmpty()) {
                matchFecha = orden.getFechaODC().contains(textoFechaManual);
            }

            return matchId && matchEstado && matchFecha;
        });
    }
    
    private void configurarColumnas() {
        // Configuración de celdas existente
        tlcIdOrden.setCellValueFactory(new PropertyValueFactory<>("idODC"));
        tlcEmision.setCellValueFactory(new PropertyValueFactory<>("fechaODC"));
        tlcEstatus.setCellValueFactory(new PropertyValueFactory<>("estado"));
        
        //columna editablo
        tlcEstatus.setCellFactory(
            ComboBoxTableCell.forTableColumn("Emitida", "Pendiente")
        );
        
        tlcEstatus.setEditable(true);
        
        //guarda cambios
        tlcEstatus.setOnEditCommit(event -> {
            ODC orden = event.getRowValue();
            orden.setEstado(event.getNewValue());
            
            ArchivoOdcBase.actualizarODC(orden);
           
            tlvLista.refresh(); //actualiza visualmente
        });

        // --- AGREGAR ESTO PARA CENTRAR ---
        tlcIdOrden.setStyle("-fx-alignment: CENTER;");
        tlcEmision.setStyle("-fx-alignment: CENTER;");
        tlcEstatus.setStyle("-fx-alignment: CENTER;");
        tlcResponsable.setStyle("-fx-alignment: CENTER;");

        // Tu lógica existente para el responsable
        tlcResponsable.setCellValueFactory(cellData -> {
            Usuarios resp = cellData.getValue().getResponsable();
            return new javafx.beans.property.SimpleStringProperty(resp != null ? resp.getUsuario() : "N/A");
        });
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // 1. Cargar datos desde la base
        listaOriginal.addAll(ArchivoOdcBase.getOdcBase());
        
        //filtro
        listaFiltrada = new FilteredList<>(listaOriginal, p -> true);
        
        // 3. Asignar a la tabla
        tlvLista.setItems(listaFiltrada);
        
        // 4. Configurar columnas (Responsable, etc.)
        tlvLista.setEditable(true);
        configurarColumnas();
    }
        // IMPORTANTE: Aquí NO agregues listeners a tfIdOrden ni a dpFechaEmision.
        // Al no tener listeners, la tabla no se moverá hasta que presiones el botón.
    }

