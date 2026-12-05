package modelo;

import java.util.ArrayList;

// compuesto aporta a varios grupos a la vez, aporte x porcion vienend e catalogo

public class Compuesto extends Alimento {

    private final ArrayList<DatosComidas> equivalencias;

    public Compuesto(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String nivelGlicemico, ArrayList<DatosComidas> equivalencias) {
        super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, Familias.COMPUESTOS, nivelGlicemico);
        this.equivalencias = new ArrayList<>(equivalencias);
    }

    @Override
    public ArrayList<DatosComidas> calcularEquivalencias(double cantidad) {
        ArrayList<DatosComidas> aportes = new ArrayList<>();
        for (DatosComidas equivalencita : equivalencias) {
            aportes.add(new DatosComidas(equivalencita.getGrupo(), equivalencita.getPorciones() * cantidad));
        }
        return aportes;
    }

    public ArrayList<DatosComidas> getEquivalencias() {
        return new ArrayList<>(equivalencias);
    }
}