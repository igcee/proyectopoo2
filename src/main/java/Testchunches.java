import java.util.ArrayList;
import modelo.*;
import modelo.simples.Frutas;

// temp, solo para probar chunches de lo q vengo de hacer
public class Testchunches {
    public static void main(String[] args) {
        ArrayList<DatosComidas> gallo = new ArrayList<>();
        gallo.add(new DatosComidas(Familias.HARINAS, 1));
        gallo.add(new DatosComidas(Familias.PROTEINA, 1));

        ArrayList<DatosComidas> aloe = new ArrayList<>();
        aloe.add(new DatosComidas(Familias.FRUTAS, 1.5));
        aloe.add(new DatosComidas(Familias.GRASAS, 1));

        //  altoFibra, altoSodio, altoAntiox, gluten
        ArrayList<Alimento> alimentos = new ArrayList<>();
        alimentos.add(new Frutas("FRU01", "Manzana con cáscara", "1 unidad mediana", 95, false, false, false, false, "MEDIO"));
        alimentos.add(new Compuesto("COM01", "Gallo pinto con frijoles negros", "1 taza", 240, true, false, false, false, "MEDIO", gallo));
        alimentos.add(new Libre("LIB01", "Agua natural", "1 vaso", 0, false, false, false, false, "BAJO"));
        alimentos.add(new BebidaOSuplemento("BEB01", "Aloe Beta", "1 medida del catálogo", 150, false, false, false, false, "MEDIO", aloe));

        double cantidad = 2;
        for (Alimento OscarArias : alimentos) {
            System.out.println(OscarArias);
            System.out.println("   x" + cantidad + " porciones -> " + OscarArias.calcularKcal(cantidad)  + " kcal, aporta: " + OscarArias.calcularEquivalencias(cantidad));
        }
    }
}