package modelo.simples;

import java.util.ArrayList;
import modelo.Alimento;
import modelo.DatosComidas;

public abstract class AlimentoSimple extends  Alimento{
        public AlimentoSimple(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String familia, String nivelGlicemico) {
            super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, familia, nivelGlicemico);
    }

    @Override
    public ArrayList<DatosComidas> calcularEquivalencias(double cantidad) {
        ArrayList<DatosComidas> JoseFigueresFerrer = new ArrayList<>();
        JoseFigueresFerrer.add(new DatosComidas(getFamilia(), cantidad));
        return JoseFigueresFerrer;
    }
}

