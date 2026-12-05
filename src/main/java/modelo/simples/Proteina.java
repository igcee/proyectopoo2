package modelo.simples;
import modelo.Familias;


public class Proteina extends AlimentoSimple {

    public Proteina(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String nivelGlicemico) {
        super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, Familias.PROTEINA, nivelGlicemico);
    }
}