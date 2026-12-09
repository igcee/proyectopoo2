package modelo;

import excepciones.DatoInvalidoException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

// Lista de alimentos ya cargada.

public class Catalogo {

    private final ArrayList<Alimento> alimentos;

    public Catalogo(ArrayList<Alimento> alimentos) {
        this.alimentos = new ArrayList<>(alimentos);
    }

    public ArrayList<Alimento> getAlimentos() {
        return new ArrayList<>(alimentos);
    }

    // "prensadita" devuelve Prensadita de pollo y Prensadita de queso.
    // No distingue mayusculas.
    public ArrayList<Alimento> buscarPorNombre(String fragmento) {
        ArrayList<Alimento> coincidencias = new ArrayList<>();
        if (fragmento == null || fragmento.trim().isEmpty()) {
            return coincidencias;
        }
        String clave = fragmento.trim().toLowerCase(Locale.ROOT);
        for (Alimento alimento : alimentos) {
            if (alimento.getNombre().toLowerCase(Locale.ROOT).contains(clave)) {
                coincidencias.add(alimento);
            }
        }
        return coincidencias;
    }

    // "PROTEINA" devuelve solo esa familia, ordenada por nombre.
    public ArrayList<Alimento> listarPorFamilia(String familia) throws DatoInvalidoException {
        if (familia == null || !Familias.esValida(familia.trim())) {
            throw new DatoInvalidoException("Familia no valida: " + familia);
        }
        String clave = familia.trim();
        ArrayList<Alimento> lista = new ArrayList<>();
        for (Alimento alimento : alimentos) {
            if (alimento.getFamilia().equals(clave)) {
                lista.add(alimento);
            }
        }
        Collections.sort(lista, Comparator.comparing(a -> a.getNombre().toLowerCase(Locale.ROOT)));
        return lista;
    }

    // "COM21" devuelve ese alimento. null si el codigo no esta.
    public Alimento buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String clave = codigo.trim();
        for (Alimento alimento : alimentos) {
            if (alimento.getCodigo().equalsIgnoreCase(clave)) {
                return alimento;
            }
        }
        return null;
    }

    // Quita el alimento de la lista. Si el codigo no existe, avisa y no borra nada.
    public void eliminar(String codigo) throws DatoInvalidoException {
        Alimento alimento = buscarPorCodigo(codigo);
        if (alimento == null) {
            throw new DatoInvalidoException("No hay alimento con codigo " + codigo + ".");
        }
        alimentos.remove(alimento);
    }
}
