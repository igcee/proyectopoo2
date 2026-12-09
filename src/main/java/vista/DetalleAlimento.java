package vista;

import java.util.ArrayList;
import modelo.Alimento;
import modelo.BebidaOSuplemento;
import modelo.Compuesto;
import modelo.DatosComidas;

final class DetalleAlimento {

    private DetalleAlimento() {
    }

    static String formatear(Alimento alimento) {
        StringBuilder sb = new StringBuilder();
        sb.append("Codigo: ").append(alimento.getCodigo()).append('\n');
        sb.append("Familia: ").append(alimento.getFamilia()).append('\n');
        sb.append("Nombre: ").append(alimento.getNombre()).append('\n');
        sb.append("Porcion recomendada: ").append(alimento.getPorcionRecomendada()).append('\n');
        sb.append("Kcal por porcion: ").append(alimento.getKcalPorPorcion()).append('\n');
        sb.append("Nivel glicemico: ").append(alimento.getNivelGlicemico()).append('\n');
        sb.append("Gluten o derivados: ").append(siNo(alimento.isGluten())).append('\n');
        sb.append("Alto en fibra: ").append(siNo(alimento.isAltoFibra())).append('\n');
        sb.append("Alto en sodio: ").append(siNo(alimento.isAltoSodio())).append('\n');
        sb.append("Alto en antioxidantes: ").append(siNo(alimento.isAltoAntiox())).append('\n');
        ArrayList<DatosComidas> equivalencias = equivalenciasDe(alimento);
        if (equivalencias.isEmpty()) {
            sb.append("Equivalencias: ninguna");
        } else {
            sb.append("Equivalencias: ");
            for (int i = 0; i < equivalencias.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                DatosComidas d = equivalencias.get(i);
                sb.append(d.getGrupo()).append('=').append(ResumenMenu.num(d.getPorciones()));
                // ^ lo cambie para q use lo de porciones de ResumenMenu
            }
        }
        return sb.toString();
    }

    private static ArrayList<DatosComidas> equivalenciasDe(Alimento alimento) {
        if (alimento instanceof Compuesto) {
            return ((Compuesto) alimento).getEquivalencias();
        }
        if (alimento instanceof BebidaOSuplemento) {
            return ((BebidaOSuplemento) alimento).getEquivalencias();
        }
        return alimento.calcularEquivalencias(1);
    }

    private static String siNo(boolean valor) {
        return valor ? "Si" : "No";
    }
}
