package modelo;

import java.util.ArrayList;

// bebida puede aportar a grupo o a ninguno segun equivalencia

public class BebidaOSuplemento extends Alimento {

    private final ArrayList<DatosComidas> equivalencias;

    public BebidaOSuplemento(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio,  boolean altoAntiox, boolean gluten, String nivelGlicemico, ArrayList<DatosComidas> equivalencias) {
        super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, Familias.BEBIDAS_Y_SUPLEMENTOS, nivelGlicemico);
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