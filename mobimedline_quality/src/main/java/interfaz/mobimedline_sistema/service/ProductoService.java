package interfaz.mobimedline_sistema.service;

import interfaz.mobimedline_sistema.ArchivoOdcBase;
import interfaz.mobimedline_sistema.Producto;
import interfaz.mobimedline_sistema.CatalogoProductosBase;
import interfaz.mobimedline_sistema.ODC;
import java.util.List;
/**
 *
 * @author engel
 */
public class ProductoService {

    private static final boolean USAR_BASE_DATOS = false; // Tu switch de simulación vs producción

    public static List<Producto> obtenerProductos() {
        if (USAR_BASE_DATOS) {
            System.out.println("[Modo Producción] Obteniendo productos desde Supabase...");
            // Aquí irá tu consulta SQL o llamada a la API de Supabase para productos
            return null; 
        } else {
            System.out.println("[Modo Simulación] Obteniendo productos de la base local.");
            // Retorna la lista simulada (similar a como lo haces con AgendaUsuariosBase)
            return CatalogoProductosBase.getProductosBase();
        }
    }
    //revizar esta mal el metodo
    public boolean guardarProducto(Producto nuevoProducto) {
        if (USAR_BASE_DATOS) {
            System.out.println("[Modo Producción] Guardando producto en Supabase...");
            return true;
        } else {
            System.out.println("[Modo Simulación] Producto guardado localmente.");
            CatalogoProductosBase.getProductosBase().add(nuevoProducto);
            return true;
        }
    }
    
    public static boolean guardarODC(ODC nuevaOdc) {
        if (USAR_BASE_DATOS) {
            System.out.println("[Modo Producción] Guardando ODC en Supabase...");
            // Aquí irá tu conexión a Supabase para guardar la ODC
            return true;
        } else {
            System.out.println("[Modo Simulación] Guardando ODC localmente en ArchivoOdcBase.");
            ArchivoOdcBase.agregarODC(nuevaOdc);
            return true;
        }
    }
}
