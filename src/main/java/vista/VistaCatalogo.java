package vista;

import control.ControladorCatalogo;
import excepciones.DatoInvalidoException;
import excepciones.ErrorArchivoException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;
import modelo.Alimento;
import modelo.Familias;

public class VistaCatalogo {

    private static final String[] FAMILIAS = {
            Familias.LACTEOS,
            Familias.VEGETALES,
            Familias.FRUTAS,
            Familias.HARINAS,
            Familias.GRASAS,
            Familias.PROTEINA,
            Familias.COMPUESTOS,
            Familias.LIBRES,
            Familias.BEBIDAS_Y_SUPLEMENTOS
    };

    private final ControladorCatalogo controlador;
    private final Scanner entrada;
    private final PrintStream salida;

    public VistaCatalogo(ControladorCatalogo controlador, Scanner entrada, PrintStream salida) {
        this.controlador = controlador;
        this.entrada = entrada;
        this.salida = salida;
    }

    public void mostrar() {
        boolean seguir = true;
        while (seguir) {
            salida.println();
            salida.println("--- Catalogo ---");
            salida.println("1) Buscar por nombre");
            salida.println("2) Buscar por codigo");
            salida.println("3) Listar por familia");
            salida.println("4) Eliminar por codigo");
            salida.println("5) Exportar a texto");
            salida.println("0) Volver");
            switch (leer()) {
                case "1" -> buscarPorNombre();
                case "2" -> buscarPorCodigo();
                case "3" -> listarPorFamilia();
                case "4" -> eliminar();
                case "5" -> exportar();
                case "0" -> seguir = false;
                default -> salida.println("Opcion no valida.");
            }
        }
    }

    private void buscarPorNombre() {
        salida.println("Texto a buscar (por ejemplo prensadita):");
        ArrayList<Alimento> encontrados = controlador.buscarPorNombre(leer());
        if (encontrados.isEmpty()) {
            salida.println("No hay alimentos con ese texto.");
            return;
        }
        for (Alimento alimento : encontrados) {
            salida.println();
            salida.println(DetalleAlimento.formatear(alimento));
        }
    }

    private void buscarPorCodigo() {
        salida.println("Codigo:");
        Alimento alimento = controlador.buscarPorCodigo(leer());
        if (alimento == null) {
            salida.println("No hay alimento con ese codigo.");
            return;
        }
        salida.println();
        salida.println(DetalleAlimento.formatear(alimento));
    }

    private void listarPorFamilia() {
        salida.println("Familia:");
        for (int i = 0; i < FAMILIAS.length; i++) {
            salida.println("  " + (i + 1) + ") " + FAMILIAS[i]);
        }
        String respuesta = leer();
        String familia = respuesta;
        if (respuesta.matches("\\d+")) {
            int numero = Integer.parseInt(respuesta);
            if (numero < 1 || numero > FAMILIAS.length) {
                salida.println("Numero fuera de la lista.");
                return;
            }
            familia = FAMILIAS[numero - 1];
        }
        try {
            ArrayList<Alimento> lista = controlador.listarPorFamilia(familia);
            if (lista.isEmpty()) {
                salida.println("Esa familia no tiene alimentos.");
                return;
            }
            for (Alimento alimento : lista) {
                salida.println(alimento.getCodigo() + "  " + alimento.getNombre());
            }
        } catch (DatoInvalidoException e) {
            salida.println("Error: " + e.getMessage());
        }
    }

    private void eliminar() {
        salida.println("Codigo a eliminar:");
        String codigo = leer();
        salida.println("Confirme con S para borrar " + codigo + ":");
        if (!leer().equalsIgnoreCase("S")) {
            salida.println("No se elimino.");
            return;
        }
        try {
            controlador.eliminar(codigo);
            salida.println("Eliminado en memoria. Use exportar para guardarlo en el archivo.");
        } catch (DatoInvalidoException e) {
            salida.println("Error: " + e.getMessage());
        }
    }

    private void exportar() {
        try {
            controlador.exportar();
            salida.println("Catalogo exportado.");
        } catch (ErrorArchivoException e) {
            salida.println("Error: " + e.getMessage());
        }
    }

    private String leer() {
        if (!entrada.hasNextLine()) {
            return "";
        }
        return entrada.nextLine().trim();
    }
}
