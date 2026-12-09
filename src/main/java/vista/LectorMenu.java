package vista;

import java.util.ArrayList;
import modelo.Alimento;
import modelo.DatosComidas;
import modelo.ItemMenu;
import modelo.Menu;
import modelo.TiempoComida;

// lo de vista encargado de leer menu/tiempocomida/itemmenu

final class LectorMenu {

    private LectorMenu() {
    }

    static String dia(Menu m) {
        return m.getDiaSemana();
    }

    static String fecha(Menu m) {
        return m.getFecha();
    }

    static int presupuesto(Menu m) {
        return m.getPresupuestoKcal();
    }

    static double kcalAcumuladas(Menu m) {
        return m.kcalAcumuladas();
    }

    static double kcalRestantes(Menu m) {
        return m.kcalRestantes();
    }

    static double aportadas(Menu m, String grupo) {
        return m.porcionesAportadas(grupo);
    }

    static double pendientes(Menu m, String grupo) {
        return m.porcionesPendientes(grupo);
    }

    // meta de porciones de un grupo, 0 si el menu no tiene meta para ese
    static double meta(Menu m, String grupo) {
        for (DatosComidas porcioncilas : m.getMetas()) {
            if (porcioncilas.getGrupo().equals(grupo)) {
                return porcioncilas.getPorciones();
            }
        }
        return 0;
    }

    static ArrayList<TiempoComida> tiempos(Menu m) {
        return m.getTiempos();
    }

    static String nombre(TiempoComida t) {
        return t.getNombre();
    }

    static ArrayList<ItemMenu> items(TiempoComida t) {
        return t.getItems();
    }

    static Alimento alimento(ItemMenu i) {
        return i.getAlimento();
    }

    static double cantidad(ItemMenu i) {
        return i.getCantidad();
    }

    // viendo lo del enunciado, me fije q faltaba mostrar de alimento las porciones, kcal Y LAS EQUIVALENCIAS
    static ArrayList<DatosComidas> aportes(ItemMenu i) {
        return i.aportes();
}
}