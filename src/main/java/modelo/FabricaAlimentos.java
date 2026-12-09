package modelo;

import excepciones.DatoInvalidoException;
import java.util.ArrayList;
import modelo.simples.Frutas;
import modelo.simples.Grasas;
import modelo.simples.Harinas;
import modelo.simples.Lacteos;
import modelo.simples.Proteina;
import modelo.simples.Vegetales;

// Toma UNA linea del catalogo y devuelve el Alimento concreto (Lacteos, Compuesto, etc.).

public final class FabricaAlimentos {

    public static final String ENCABEZADO =
            "codigo|familia|nombre|porcion_recomendada|kcal_por_porcion|nivel_glicemico_familia|"
                    + "gluten_o_derivados|alto_en_fibra|alto_en_sodio|alto_en_antioxidantes|equivalencias";

    private FabricaAlimentos() {
    }

    // El camino inverso de desdeLinea: un Alimento vuelve a ser una linea del .txt.
    public static String aLinea(Alimento alimento) {
        return String.join("|",
                alimento.getCodigo(),
                alimento.getFamilia(),
                alimento.getNombre(),
                alimento.getPorcionRecomendada(),
                Integer.toString(alimento.getKcalPorPorcion()),
                alimento.getNivelGlicemico(),
                siNo(alimento.isGluten()),
                siNo(alimento.isAltoFibra()),
                siNo(alimento.isAltoSodio()),
                siNo(alimento.isAltoAntiox()),
                textoEquivalencias(alimento));
    }

    public static Alimento desdeLinea(String linea, int numeroLinea) throws DatoInvalidoException {
        String[] campos = linea.split("\\|", -1);
        if (campos.length < 11) {
            throw new DatoInvalidoException(
                    "Linea " + numeroLinea + ": se esperaban 11 campos separados por |.");
        }

        String codigo = campos[0].trim();
        String familia = campos[1].trim();
        String nombre = campos[2].trim();
        String porcion = campos[3].trim();
        int kcal = entero(campos[4].trim(), numeroLinea);
        String nivel = campos[5].trim();
        boolean gluten = flag(campos[6], numeroLinea);
        boolean fibra = flag(campos[7], numeroLinea);
        boolean sodio = flag(campos[8], numeroLinea);
        boolean antiox = flag(campos[9], numeroLinea);
        ArrayList<DatosComidas> equivalencias = equivalencias(campos[10].trim(), numeroLinea);

        switch (familia) {
            case Familias.LACTEOS:
                return new Lacteos(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.VEGETALES:
                return new Vegetales(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.FRUTAS:
                return new Frutas(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.HARINAS:
                return new Harinas(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.GRASAS:
                return new Grasas(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.PROTEINA:
                return new Proteina(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.COMPUESTOS:
                return new Compuesto(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel, equivalencias);
            case Familias.LIBRES:
                return new Libre(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel);
            case Familias.BEBIDAS_Y_SUPLEMENTOS:
                return new BebidaOSuplemento(codigo, nombre, porcion, kcal, fibra, sodio, antiox, gluten, nivel, equivalencias);
            default:
                throw new DatoInvalidoException("Linea " + numeroLinea + ": familia desconocida \"" + familia + "\".");
        }
    }

    // "HARINAS=1,PROTEINA=1" -> dos DatosComidas. Vacio si el campo viene vacio.
    private static ArrayList<DatosComidas> equivalencias(String texto, int numeroLinea) throws DatoInvalidoException {
        ArrayList<DatosComidas> lista = new ArrayList<>();
        if (texto.isEmpty()) {
            return lista;
        }
        for (String parte : texto.split(",")) {
            String[] par = parte.trim().split("=");
            if (par.length != 2) {
                throw new DatoInvalidoException("Linea " + numeroLinea + ": equivalencia invalida \"" + parte + "\".");
            }
            try {
                lista.add(new DatosComidas(par[0].trim(), Double.parseDouble(par[1].trim())));
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("Linea " + numeroLinea + ": cantidad de equivalencia invalida.");
            }
        }
        return lista;
    }

    private static String textoEquivalencias(Alimento alimento) {
        ArrayList<DatosComidas> lista;
        if (alimento instanceof Compuesto) {
            lista = ((Compuesto) alimento).getEquivalencias();
        } else if (alimento instanceof BebidaOSuplemento) {
            lista = ((BebidaOSuplemento) alimento).getEquivalencias();
        } else {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            DatosComidas d = lista.get(i);
            sb.append(d.getGrupo()).append('=').append(numero(d.getPorciones()));
        }
        return sb.toString();
    }

    private static String siNo(boolean valor) {
        return valor ? "S" : "N";
    }

    private static String numero(double valor) {
        if (valor == Math.rint(valor)) {
            return Long.toString((long) valor);
        }
        return Double.toString(valor);
    }

    private static boolean flag(String valor, int numeroLinea) throws DatoInvalidoException {
        if (valor.trim().equalsIgnoreCase("S")) {
            return true;
        }
        if (valor.trim().equalsIgnoreCase("N")) {
            return false;
        }
        throw new DatoInvalidoException("Linea " + numeroLinea + ": se esperaba S o N.");
    }

    private static int entero(String texto, int numeroLinea) throws DatoInvalidoException {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Linea " + numeroLinea + ": las kcal no son un numero.");
        }
    }
}
