package com.example;

import control.ControladorCatalogo;
import control.ControladorMenu;
import excepciones.ErrorArchivoException;
import java.util.Scanner;
import persistencia.CatalogoTxtRepositorio;
import persistencia.MenuBinRepositorio;
import vista.VistaCatalogo;
import vista.VistaDisenos;
import vista.VistaMenu;

public class Main {

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        try {
            ControladorCatalogo catalogo = ControladorCatalogo.cargar(
                    new CatalogoTxtRepositorio("datos/CatalogoNutricionalXX.txt"));
            MenuBinRepositorio menus = new MenuBinRepositorio("menus");
            ControladorMenu menu = new ControladorMenu(catalogo.getCatalogo(), menus);
            VistaCatalogo vistaCatalogo = new VistaCatalogo(catalogo, entrada, System.out);
            VistaMenu vistaMenu = new VistaMenu(menu, entrada, System.out);
            VistaDisenos vistaDisenos = new VistaDisenos(menus, entrada, System.out);

            System.out.println("Catalogo cargado: " + catalogo.cantidad() + " alimentos.");
            boolean seguir = true;
            while (seguir) {
                System.out.println();
                System.out.println("=== Planificador de menus ===");
                System.out.println("1) Catalogo");
                System.out.println("2) Menu del dia");
                System.out.println("3) Ver un diseno guardado");
                System.out.println("4) Comparar dos disenos");
                System.out.println("0) Salir");
                switch (leer(entrada)) {
                    case "1" -> vistaCatalogo.mostrar();
                    case "2" -> vistaMenu.mostrar();
                    case "3" -> vistaDisenos.mostrarDisenoGuardado();
                    case "4" -> vistaDisenos.compararDisenos();
                    case "0" -> seguir = false;
                    default -> System.out.println("Opcion no valida.");
                }
            }
        } catch (ErrorArchivoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static String leer(Scanner entrada) {
        if (!entrada.hasNextLine()) {
            return "0";
        }
        return entrada.nextLine().trim();
    }
}
