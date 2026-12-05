package modelo;

import java.util.ArrayList;

// libre tiene kcal pero no aporta porciones

public class Libre extends Alimento {

    public Libre(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String nivelGlicemico) {
        super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, Familias.LIBRES, nivelGlicemico);
    }

    @Override
    public ArrayList<DatosComidas> calcularEquivalencias(double cantidad) {
        return new ArrayList<>(); // no aporta a ningun grupo
    }
}