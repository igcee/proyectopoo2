package modelo;

import java.io.Serializable;
import java.util.ArrayList;

public class ItemMenu implements Serializable {

    private final Alimento alimento;
    private final double cantidad;

    public ItemMenu(Alimento alimento, double cantidad) {
        this.alimento = alimento;
        this.cantidad = cantidad;
    }

    public double kcal() {
        return alimento.calcularKcal(cantidad);
    }

    //cada tipo de alimento calcula sus aportes a su forma
    public ArrayList<DatosComidas> aportes() {
        return alimento.calcularEquivalencias(cantidad);
    }

    public Alimento getAlimento() {
        return alimento;
    }

    public double getCantidad() {
        return cantidad;
    }


    @Override
    public String toString() {
        return cantidad + " x " + alimento.getNombre() + " (" + alimento.getPorcionRecomendada() + ") = " + kcal() + " kcal";
    }
}
