package vista;

import java.util.ArrayList;
import java.util.Locale;
import modelo.Alimento;
import modelo.Familias;
import modelo.ItemMenu;
import modelo.Menu;
import modelo.TiempoComida;

// compara 2 menus y devuelve el res como texto
// da totales con su dif, porciones x grupo y alimentos q difieren en cada tiempo de comida
// 2ndo menu - 1er menu

public class ComparadorMenus {

    private ComparadorMenus() {
    }

    public static String comparar(Menu menuA, Menu menuB) {

        // cods de menu (por ejemplo "L15/11/2026")
        String codigoA = ResumenMenu.codigo(menuA);
        String codigoB = ResumenMenu.codigo(menuB);
        StringBuilder sb = new StringBuilder();

        // cosas diferencias
        sb.append("COMPARACION DE DISENOS\n\n");
        sb.append(fila("", codigoA, codigoB, "Diferencia (B - A)"));
        sb.append(filaNumerica("Presupuesto (kcal)", LectorMenu.presupuesto(menuA), LectorMenu.presupuesto(menuB)));
        sb.append(filaNumerica("Kcal acumuladas", LectorMenu.kcalAcumuladas(menuA), LectorMenu.kcalAcumuladas(menuB)));
        sb.append(filaNumerica("Presupuesto restante", LectorMenu.kcalRestantes(menuA), LectorMenu.kcalRestantes(menuB)));
        sb.append(filaNumerica("Tiempos de comida", LectorMenu.tiempos(menuA).size(), LectorMenu.tiempos(menuB).size()));
        sb.append(filaNumerica("Porciones meta (total)", ResumenMenu.totalMetas(menuA), ResumenMenu.totalMetas(menuB)));

        // porciones x para grupo alimento 
        sb.append("\nPorciones por grupo (meta / aportadas / pendientes)\n");
        sb.append(String.format(Locale.ROOT, "%-12s %-22s %-22s\n", "Grupo", codigoA, codigoB));
        for (String grupo : Familias.GRUPOS_SIMPLES) {
            sb.append(String.format(Locale.ROOT, "%-12s %-22s %-22s\n", grupo, celdaGrupo(menuA, grupo), celdaGrupo(menuB, grupo)));
        }

        // comp alimento x alimento en cada tiempo de comida
        sb.append("\nAlimentos por tiempo de comida\n");
        sb.append(alimentosPorTiempo(menuA, menuB, codigoA, codigoB));

        return sb.toString();
    }

    // esto es para formatear fila de 4 columnas a la izq para tabla
    private static String fila(String etiqueta, String col1, String col2, String col3) {
        return String.format(Locale.ROOT, "%-24s %-14s %-14s %s\n", etiqueta, col1, col2, col3);
    }

    // hace diferencia valorb - valora y lo deja redondeado a 2 dec
    // devuelve fila formateada con lo de arriba
    private static String filaNumerica(String etiqueta, double valorA, double valorB) {
        double diferencia = Math.round((valorB - valorA) * 100) / 100.0;
        String textoDiferencia = ResumenMenu.num(diferencia);
        if (diferencia > 0) {
            textoDiferencia = "+" + textoDiferencia;
        }
        return fila(etiqueta, ResumenMenu.num(valorA), ResumenMenu.num(valorB), textoDiferencia);
    }

    // construye resumen de un grupo en formato "meta / aportadas / pendientes"
    private static String celdaGrupo(Menu menu, String grupo) {
        return ResumenMenu.num(LectorMenu.meta(menu, grupo)) + " / " + ResumenMenu.num(LectorMenu.aportadas(menu, grupo)) + " / " + ResumenMenu.num(LectorMenu.pendientes(menu, grupo));
    }


    // recorre tiempos de comida de 2 menus y clasifica alimentos por:
    // 1. los q estan en ambos
    // 2. alimentos solo en menu a
    // 3. alimentos solo en menu b
    private static String alimentosPorTiempo(Menu menuA, Menu menuB, String codigoA, String codigoB) {
        StringBuilder sb = new StringBuilder();
        ArrayList<TiempoComida> tiemposA = LectorMenu.tiempos(menuA);
        ArrayList<TiempoComida> tiemposB = LectorMenu.tiempos(menuB);
        boolean hayDiferencias = false; //bandera

        // toma max de tiempos para no omitir lo de meriendas opcionales en uno solo de los menus
        int totalTiempos = Math.max(tiemposA.size(), tiemposB.size());
        for (int i = 0; i < totalTiempos; i++) {
            boolean existeEnA = i < tiemposA.size();
            boolean existeEnB = i < tiemposB.size();

            // determina tiempo segun en q menu esta
            String nombreTiempo;
            if (existeEnB == false) {
                nombreTiempo = LectorMenu.nombre(tiemposA.get(i));
            } 
            else if (existeEnA == false) {
                nombreTiempo = LectorMenu.nombre(tiemposB.get(i));
            } 
            else {
                nombreTiempo = nombresJuntos(LectorMenu.nombre(tiemposA.get(i)), LectorMenu.nombre(tiemposB.get(i)));
            }
            sb.append(i + 1).append(". ").append(nombreTiempo).append("\n");

            // si menu no tiene este tiempo, entonces es una lista vacia de alimentos
            ArrayList<ItemMenu> itemsA;
            if (existeEnA) {
                itemsA = LectorMenu.items(tiemposA.get(i));
            } 
            else {
                itemsA = new ArrayList<>();
            }

            ArrayList<ItemMenu> itemsB;
            if (existeEnB) {
                itemsB = LectorMenu.items(tiemposB.get(i));
            } 
            else {
                itemsB = new ArrayList<>();
            }

            // x si tiempo de comida completo falta en alguno de los 2
            if (!existeEnA || !existeEnB) {
                String menuDondeExiste;
                if (existeEnA) {
                    menuDondeExiste = codigoA;
                } 
                else {
                    menuDondeExiste = codigoB;
                }
                sb.append("   Este tiempo de comida solo existe en ").append(menuDondeExiste).append(".\n");
                hayDiferencias = true;
            }
            // clasifica dependiendo de solo a, solo b o ambos
            ArrayList<String> enAmbos = new ArrayList<>();
            ArrayList<String> soloEnA = new ArrayList<>();
            ArrayList<String> soloEnB = new ArrayList<>();

            for (ItemMenu item : itemsA) {
                if (contiene(itemsB, item)) {
                    enAmbos.add(descripcion(item));
                } 
                else {
                    soloEnA.add(descripcion(item));
                }
            }

            for (ItemMenu item : itemsB) {
                if (!contiene(itemsA, item)) {
                    soloEnB.add(descripcion(item));
                }
            }

            // print res de tiempo de comida
            if (enAmbos.isEmpty() == false) {
                sb.append("   En ambos: ").append(String.join(", ", enAmbos)).append("\n");
            }
            if (soloEnA.isEmpty() == false) {
                sb.append("   Solo en ").append(codigoA).append(": ").append(String.join(", ", soloEnA)).append("\n");
                hayDiferencias = true;
            }
            if (soloEnB.isEmpty() == false) {
                sb.append("   Solo en ").append(codigoB).append(": ").append(String.join(", ", soloEnB)).append("\n");
                hayDiferencias = true;
            }
            if (enAmbos.isEmpty() && soloEnA.isEmpty() && soloEnB.isEmpty()) {
                sb.append("   (sin alimentos en ninguno de los dos)\n");
            }
        }

        if (hayDiferencias == false) {
            sb.append("\nLos alimentos coinciden en todos los tiempos de comida.\n");
        }
        return sb.toString();
    }

    // si ambos tiempos tienen nmbr igual, devuelve uno solo
    // sino, los une con un /
    private static String nombresJuntos(String nombreA, String nombreB) {
        if (nombreA.equals(nombreB)) {
            return nombreA;
        } else {
            return nombreA + " / " + nombreB;
        }
    }

    // 2 items son el mismo si tienen el mismo alimento (x cod) y misma cant
    private static String clave(ItemMenu item) {
        Alimento alimentillo = LectorMenu.alimento(item);
        return alimentillo.getCodigo() + "|" + ResumenMenu.num(LectorMenu.cantidad(item));
    }

    // ver si lista tiene item equiv (mismo cod y cant)
    private static boolean contiene(ArrayList<ItemMenu> lista, ItemMenu buscado) {
        for (ItemMenu itemcillo : lista) {
            if (clave(itemcillo).equals(clave(buscado))) {
                return true;
            }
        }
        return false;
    }
    
    // Arroz (2 porciones)
    private static String descripcion(ItemMenu item) {
        return LectorMenu.alimento(item).getNombre() + " (" + ResumenMenu.porciones(LectorMenu.cantidad(item)) + ")";
    }
}