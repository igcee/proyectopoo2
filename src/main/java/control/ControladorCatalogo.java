package control;

import excepciones.DatoInvalidoException;
import excepciones.ErrorArchivoException;
import java.util.ArrayList;
import modelo.Alimento;
import modelo.Catalogo;
import persistencia.RepositorioCatalogo;

public class ControladorCatalogo {

    private final RepositorioCatalogo repositorio;
    private final Catalogo catalogo;

    public ControladorCatalogo(RepositorioCatalogo repositorio, Catalogo catalogo) {
        this.repositorio = repositorio;
        this.catalogo = catalogo;
    }

    public static ControladorCatalogo cargar(RepositorioCatalogo repositorio) throws ErrorArchivoException {
        return new ControladorCatalogo(repositorio, new Catalogo(repositorio.cargar()));
    }

    public Catalogo getCatalogo() {
        return catalogo;
    }

    public int cantidad() {
        return catalogo.getAlimentos().size();
    }

    public ArrayList<Alimento> buscarPorNombre(String fragmento) {
        return catalogo.buscarPorNombre(fragmento);
    }

    public Alimento buscarPorCodigo(String codigo) {
        return catalogo.buscarPorCodigo(codigo);
    }

    public ArrayList<Alimento> listarPorFamilia(String familia) throws DatoInvalidoException {
        return catalogo.listarPorFamilia(familia);
    }

    public void eliminar(String codigo) throws DatoInvalidoException {
        catalogo.eliminar(codigo);
    }

    public void exportar() throws ErrorArchivoException {
        repositorio.guardar(catalogo.getAlimentos());
    }
}
