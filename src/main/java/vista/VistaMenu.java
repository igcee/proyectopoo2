package vista;

import control.ControladorMenu;
import excepciones.DatoInvalidoException;
import excepciones.ErrorArchivoException;
import excepciones.ErrorSustitucionException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;
import modelo.Alimento;
import modelo.DatosComidas;
import modelo.Familias;
import modelo.ItemMenu;
import modelo.Menu;
import modelo.TiempoComida;

public class VistaMenu {

    private static final String[] NOMBRES_BASE = {
            "Desayuno", "Almuerzo", "Cena", "Merienda 1", "Merienda 2", "Merienda 3"
    };

    private final ControladorMenu controlador;
    private final Scanner entrada;
    private final PrintStream salida;

    public VistaMenu(ControladorMenu controlador, Scanner entrada, PrintStream salida) {
        this.controlador = controlador;
        this.entrada = entrada;
        this.salida = salida;
    }

    public void mostrar() {
        if (controlador.getMenuActual() == null && !crear()) {
            return;
        }
        boolean seguir = true;
        while (seguir) {
            salida.println();
            salida.println(ResumenMenu.formatear(controlador.getMenuActual()));
            salida.println("1) Agregar alimento");
            salida.println("2) Sustituir alimento");
            salida.println("3) Guardar menu (.bin)");
            salida.println("4) Crear otro menu");
            salida.println("0) Volver");
            switch (leer()) {
                case "1" -> agregar();
                case "2" -> sustituir();
                case "3" -> guardar();
                case "4" -> crear();
                case "0" -> seguir = false;
                default -> salida.println("Opcion no valida.");
            }
        }
    }

    private boolean crear() {
        try {
            salida.println("Dia (L K M J V S D):");
            String dia = leer().toUpperCase();
            if (dia.length() != 1 || !"LKMJVSD".contains(dia)) {
                salida.println("El dia debe ser una de estas letras: L, K, M, J, V, S, D.");
                return false;
            }
            salida.println("Fecha DD/MM/YYYY (por ejemplo 08/12/2026):");
            String fecha = leer();
            if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}")) {
                salida.println("La fecha debe tener el formato DD/MM/YYYY.");
                return false;
            }
            int presupuesto = leerEntero("Presupuesto de kcal:");
            if (presupuesto <= 0) {
                salida.println("El presupuesto de kcal debe ser positivo.");
                return false;
            }
            ArrayList<DatosComidas> metas = new ArrayList<>();
            for (String grupo : Familias.GRUPOS_SIMPLES) {
                double porciones = leerDecimal("Porciones de " + grupo + ":");
                if (porciones < 0) {
                    salida.println("La meta no puede ser negativa.");
                    return false;
                }
                metas.add(new DatosComidas(grupo, porciones));
            }
            int cantidad = leerEntero("Cantidad de tiempos de comida (3 a 6):");
            if (cantidad < 3 || cantidad > 6) {
                salida.println("Deben ser entre 3 y 6 tiempos. No se creo el menu.");
                return false;
            }
            ArrayList<String> nombres = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                String sugerido = i < NOMBRES_BASE.length ? NOMBRES_BASE[i] : "Tiempo " + (i + 1);
                salida.println("Nombre del tiempo " + (i + 1) + " (enter = " + sugerido + "):");
                String nombre = leer();
                nombres.add(nombre.isEmpty() ? sugerido : nombre);
            }
            controlador.crearMenu(dia, fecha, presupuesto, metas, nombres);
            salida.println("Menu creado.");
            return true;
        } catch (DatoInvalidoException e) {
            salida.println("Error: " + e.getMessage());
            return false;
        }
    }

    private void agregar() {
        double cantidad = leerDecimal("Cuantas porciones de la porcion recomendada (enter = 1):", 1);
        ArrayList<Alimento> sugerencias = controlador.sugerencias(cantidad);
        if (sugerencias.isEmpty()) {
            salida.println("Ningun alimento cabe con esa cantidad.");
            salida.println(controlador.textoMetasPendientes());
            return;
        }
        salida.println("Alimentos que caben:");
        for (Alimento alimento : sugerencias) {
            salida.println("  " + alimento.getCodigo() + "  " + alimento.getNombre()
                    + "  " + alimento.getKcalPorPorcion() + " kcal  " + alimento.getFamilia());
        }
        salida.println("Codigo a agregar:");
        String codigo = leer();
        int tiempo = elegirTiempo();
        if (tiempo < 0) {
            return;
        }
        try {
            controlador.agregar(tiempo, codigo, cantidad);
            salida.println("Agregado.");
        } catch (DatoInvalidoException e) {
            salida.println("Error: " + e.getMessage());
            salida.println(controlador.textoMetasPendientes());
        }
    }

    private void sustituir() {
        Menu menu = controlador.getMenuActual();
        int tiempo = elegirTiempo();
        if (tiempo < 0) {
            return;
        }
        ArrayList<ItemMenu> items = menu.getTiempos().get(tiempo).getItems();
        if (items.isEmpty()) {
            salida.println("Ese tiempo no tiene alimentos.");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            salida.println("  " + (i + 1) + ") " + items.get(i));
        }
        int indice = leerEntero("Numero del alimento a reemplazar:") - 1;
        if (indice < 0 || indice >= items.size()) {
            salida.println("Numero fuera de la lista.");
            return;
        }
        salida.println("Codigo del reemplazo (misma equivalencia y dentro del presupuesto):");
        String codigo = leer();
        try {
            controlador.sustituir(tiempo, items.get(indice), codigo);
            salida.println("Sustitucion aceptada.");
        } catch (ErrorSustitucionException | DatoInvalidoException e) {
            salida.println("Sustitucion rechazada: " + e.getMessage());
        }
    }

    private void guardar() {
        try {
            controlador.guardar();
            Menu menu = controlador.getMenuActual();
            salida.println("Guardado como " + menu.getDiaSemana() + menu.getFecha() + ".bin");
        } catch (DatoInvalidoException | ErrorArchivoException e) {
            salida.println("Error: " + e.getMessage());
        }
    }

    private int elegirTiempo() {
        ArrayList<TiempoComida> tiempos = controlador.getMenuActual().getTiempos();
        for (int i = 0; i < tiempos.size(); i++) {
            salida.println("  " + (i + 1) + ") " + tiempos.get(i).getNombre());
        }
        int numero = leerEntero("Tiempo de comida:");
        if (numero < 1 || numero > tiempos.size()) {
            salida.println("Tiempo no valido.");
            return -1;
        }
        return numero - 1;
    }

    private int leerEntero(String prompt) {
        while (true) {
            salida.println(prompt);
            try {
                return Integer.parseInt(leer());
            } catch (NumberFormatException e) {
                salida.println("Escriba un numero entero.");
            }
        }
    }

    private double leerDecimal(String prompt) {
        while (true) {
            salida.println(prompt);
            try {
                return Double.parseDouble(leer());
            } catch (NumberFormatException e) {
                salida.println("Escriba un numero.");
            }
        }
    }

    private double leerDecimal(String prompt, double siVacio) {
        salida.println(prompt);
        String texto = leer();
        if (texto.isEmpty()) {
            return siVacio;
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            salida.println("Se usa " + siVacio + ".");
            return siVacio;
        }
    }

    private String leer() {
        if (!entrada.hasNextLine()) {
            return "";
        }
        return entrada.nextLine().trim();
    }
}
