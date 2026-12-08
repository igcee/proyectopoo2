package modelo;

import java.io.Serializable;
import java.util.ArrayList;

public class TiempoComida implements Serializable {

    private final String nombre;
    private final ArrayList<ItemMenu> items = new ArrayList<>();

    public TiempoComida(String nombre) {
        this.nombre = nombre;
    }

    public void agregar(ItemMenu item) {
        items.add(item);
    }

    // cambia un item por otro en la misma posicion
    public void reemplazar(ItemMenu viejo, ItemMenu nuevo) {
        int i = items.indexOf(viejo);
        if (i >= 0) {
            items.set(i, nuevo);
        }
    }

    public double kcal() {
        double total = 0;
        for (ItemMenu item : items) {
            total += item.kcal();
        }
        return total;
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<ItemMenu> getItems() {
        return new ArrayList<>(items);
    }

    @Override
    public String toString() {
        return "TiempoComida [nombre=" + nombre + ", items=" + items + "]";
    }
    
}

