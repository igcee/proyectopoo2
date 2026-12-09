package vista;

import java.util.ArrayList;
import java.util.Locale;
import modelo.Alimento;
import modelo.Familias;
import modelo.ItemMenu;
import modelo.Menu;
import modelo.TiempoComida;

import modelo.DatosComidas;
// convierte menu en lo de resumen (de RF-04)
// tiene fecha, presupuesto, tiempos, alimentos x tiempo, kcal y porciones x grupo
// esto no imprime en consola, solo devuelve el txt ya formateado y bonito 

public class ResumenMenu {

    private ResumenMenu() {
    }

    // hace resumen de un menu formateado en txt
    public static String formatear(Menu menu) {
        StringBuilder sb = new StringBuilder();
        ArrayList<TiempoComida> tiempos = LectorMenu.tiempos(menu);

        // encabezados
        sb.append("Fecha: ").append(codigo(menu)).append("\n");
        sb.append("Presupuesto calorico: ").append(LectorMenu.presupuesto(menu)).append(" kcal.\n");
        sb.append("Tiempos de comida: ").append(tiempos.size()).append("\n");
        sb.append("Cantidad de porciones totales durante el dia: ").append(num(totalMetas(menu))).append("\n\n");

        // detalles alimentos y sub calorico x tiempo de comida
        for (int i = 0; i < tiempos.size(); i++) {
            TiempoComida tiempo = tiempos.get(i);
            ArrayList<ItemMenu> items = LectorMenu.items(tiempo);
            sb.append(i + 1).append(". ").append(LectorMenu.nombre(tiempo)).append("\n");

            if (items.isEmpty()) {
                sb.append("   (sin alimentos)\n");
            } 
            else {
                double subtotal = 0;
                for (ItemMenu itemcillos : items) {
                    Alimento alimento = LectorMenu.alimento(itemcillos);
                    double cantidad = LectorMenu.cantidad(itemcillos);
                    double kcal = alimento.calcularKcal(cantidad);
                    subtotal += kcal;

                    //sb.append("   - ").append(alimento.getNombre()).append(": ").append(porciones(cantidad)).append(" de ").append(alimento.getPorcionRecomendada()).append(" = ").append(num(kcal)).append(" kcal\n");
                    sb.append("   - ").append(alimento.getNombre()).append(": ").append(porciones(cantidad)).append(" de ").append(alimento.getPorcionRecomendada()).append(" = ").append(num(kcal)).append(" kcal").append(aportesTexto(itemcillos)).append("\n");
                    // ^ le meti para q muestre aportes, q me habia saltado del enunciado
                }
                sb.append("   Subtotal: ").append(num(subtotal)).append(" kcal\n");
            }
        }

        // calorico diario
        sb.append("\nKcal acumuladas: ").append(num(LectorMenu.kcalAcumuladas(menu))).append(" kcal.\n");
        sb.append("Presupuesto restante: ").append(num(LectorMenu.kcalRestantes(menu))).append(" kcal.\n\n");

        // tabla para cumplimiento de metas por grupo alim
        sb.append(String.format(Locale.ROOT, "%-12s %8s %11s %12s\n", "Grupo", "Meta", "Aportadas", "Pendientes"));
        for (String grupo : Familias.GRUPOS_SIMPLES) {
            sb.append(String.format(Locale.ROOT, "%-12s %8s %11s %12s\n", grupo, num(LectorMenu.meta(menu, grupo)), num(LectorMenu.aportadas(menu, grupo)), num(LectorMenu.pendientes(menu, grupo))));
        }
        return sb.toString();
    }

    // formato "L15/11/2026": letra del dia seguida de la fecha.
    static String codigo(Menu menu) {
        return LectorMenu.dia(menu) + LectorMenu.fecha(menu);
    }

    // suma porciones meta de todos los grupos simples
    static double totalMetas(Menu menu) {
        double total = 0;
        for (String grupo : Familias.GRUPOS_SIMPLES) {
            total += LectorMenu.meta(menu, grupo);
        }
        return total;
    }

    // formatea nums eliminando decimales q no se ocupan (2.0 -> "2", 1.5 -> "1.5") 
    // para q la salida no se vea bien cochina
    static String num(double valor) {
        valor = Math.round(valor * 100) / 100.0;
        // ^ estuve haciendo algunos tests con unos archivos temporales en mi maquina
        // y habia un error que ocurrio aveces con decimales, donde salian resultados rarisimos
        // esto lo arregla, pq era problema de redondeo
        if (valor == Math.rint(valor)) {
            return String.format(Locale.ROOT, "%d", (long) valor);
        } else {
            String texto = String.format(Locale.ROOT, "%.2f", valor);
            while (texto.endsWith("0")) {
                texto = texto.substring(0, texto.length() - 1);
            }
            if (texto.endsWith(".")) {
                texto = texto.substring(0, texto.length() - 1);
            }
            return texto;
        }
    }

    // hace q salga "porcion" o "porciones" dependiendo de, diay, LA PORCION
    static String porciones(double cantidad) {
        if (cantidad == 1) {
            return num(cantidad) + " porción";
        } else {
            return num(cantidad) + " porciones";
        }
    }

    private static String aportesTexto(ItemMenu item) {
        ArrayList<DatosComidas> aportes = LectorMenu.aportes(item);
        if (aportes.isEmpty()) {
            return "";
        }

        ArrayList<String> partes = new ArrayList<>();
        for (DatosComidas a : aportes) {
            partes.add(num(a.getPorciones()) + " " + a.getGrupo());
        }
        
        return " [aporta: " + String.join(", ", partes) + "]";
}


}