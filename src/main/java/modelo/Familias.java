package modelo;

import java.util.ArrayList;


// tiene todas las familias del catalogo
// lo hice en chunche aparte pq asi no hay q andar escribiendo estas cosas a cada rato por todo el codigo del programa y ESO SI q da mas pereza q hacer una clase nueva

public class Familias {
    public static final String LACTEOS = "LACTEOS";
    public static final String VEGETALES = "VEGETALES";
    public static final String FRUTAS = "FRUTAS";
    public static final String HARINAS = "HARINAS";
    public static final String GRASAS = "GRASAS";
    public static final String PROTEINA = "PROTEINA";
    public static final String COMPUESTOS = "COMPUESTOS";
    public static final String LIBRES = "LIBRES";
    public static final String BEBIDAS_Y_SUPLEMENTOS = "BEBIDAS_Y_SUPLEMENTOS";

    public static final ArrayList<String> GRUPOS_SIMPLES = new ArrayList<>();

    static { // pertenece a clase, no un obj
        GRUPOS_SIMPLES.add(LACTEOS);
        GRUPOS_SIMPLES.add(VEGETALES);
        GRUPOS_SIMPLES.add(FRUTAS);
        GRUPOS_SIMPLES.add(HARINAS);
        GRUPOS_SIMPLES.add(GRASAS);
        GRUPOS_SIMPLES.add(PROTEINA);
    }

    public static boolean esValida(String familia) {
        return GRUPOS_SIMPLES.contains(familia)|| COMPUESTOS.equals(familia)|| LIBRES.equals(familia)|| BEBIDAS_Y_SUPLEMENTOS.equals(familia);
    }
}
