package vista;

import excepciones.ErrorArchivoException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;
import modelo.Menu;
import persistencia.RepositorioMenu;

// recuperar disenos guardados en archivos bin, visualizar resumen (de RF-06) y comp 2 disenos entre si

public class VistaDisenos {
    private final RepositorioMenu repositorio;
    private final Scanner entrada;
    private final PrintStream salida;

    public VistaDisenos(RepositorioMenu repositorio, Scanner entrada, PrintStream salida) {
        this.repositorio = repositorio;
        this.entrada = entrada;
        this.salida = salida;
    }
    // pide a usuario diseno guardado y muestra resumen
    public void mostrarDisenoGuardado() {
        Menu menu = elegirDiseno("Diseno a mostrar");
        if (menu == null) {
            return;
        }
        salida.println();
        salida.println(ResumenMenu.formatear(menu));
    }

    // pide a usuario 2 disenos guardados y muestra tabla de comparacion
    public void compararDisenos() {
        Menu primero = elegirDiseno("Primer diseño");
        if (primero == null) {
            return;
        }
        Menu segundo = elegirDiseno("Segundo diseño");
        if (segundo == null) {
            return;
        }
        salida.println();
        salida.println(ComparadorMenus.comparar(primero, segundo));
    }

    // lista disenos disponibles, permite elegir uno por num de lista o por nmbr de archivo (ej "L15/11/2026")
    // da null si cancela o error
    private Menu elegirDiseno(String titulo) {
        // obtener archivos .bin disponibles
        ArrayList<String> nombres;
        try {
            nombres = repositorio.listarDisenos();
        } 
        catch (ErrorArchivoException e) {
            salida.println("Error: " + e.getMessage());
            return null;
        }

        // muestra opciones a usuario
        salida.println();
        salida.println(titulo + ":");
        if (nombres.isEmpty()) {
            salida.println("  Todavia no hay disenos guardados.");
        }
        for (int i = 0; i < nombres.size(); i++) {
            salida.println("  " + (i + 1) + ") " + nombres.get(i));
        }
        salida.println("Elija un numero, escriba el nombre de un archivo (por ejemplo L15/11/2026)" + " o deje vacio para volver:");

        // leer y validar eleccion de usuario
        String respuesta = leerLinea();
        if (respuesta.isEmpty()) {
            salida.println("Operacion cancelada.");
            return null;
        }


        String nombreArchivo = respuesta;
        if (respuesta.matches("\\d+")) { // num ent
            int numero = Integer.parseInt(respuesta);
            if (numero < 1 || numero > nombres.size()) {
                salida.println("Error: el numero " + respuesta + " no esta en la lista.");
                return null;
            }
            // ajusta indice
            nombreArchivo = nombres.get(numero - 1);
        }
        // devolver menu
        try {
            return repositorio.recuperar(nombreArchivo);
        }

        catch (ErrorArchivoException e) {
            salida.println("Error: " + e.getMessage());
            return null;
        }
    }

    // lee una linea, devuelve "" si no hay mas lineas disponibles
    private String leerLinea() {
        if (entrada.hasNextLine() == false) {
            return "";
        }
        return entrada.nextLine().trim();
    }
}