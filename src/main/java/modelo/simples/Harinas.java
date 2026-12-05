package modelo.simples;
import modelo.Familias;


public class Harinas extends AlimentoSimple {

    public Harinas(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String nivelGlicemico) {
        super(codigo, nombre, porcionRecomendada, kcalPorPorcion, altoFibra, altoSodio, altoAntiox, gluten, Familias.HARINAS, nivelGlicemico);
    }
}