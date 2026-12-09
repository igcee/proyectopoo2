package control;

import excepciones.DatoInvalidoException;
import excepciones.ErrorArchivoException;
import excepciones.ErrorSustitucionException;
import java.util.ArrayList;
import modelo.Alimento;
import modelo.Catalogo;
import modelo.DatosComidas;
import modelo.Familias;
import modelo.ItemMenu;
import modelo.Menu;
import persistencia.RepositorioMenu;

public class ControladorMenu {

    private final Catalogo catalogo;
    private final RepositorioMenu repositorioMenu;
    private Menu menuActual;

    public ControladorMenu(Catalogo catalogo, RepositorioMenu repositorioMenu) {
        this.catalogo = catalogo;
        this.repositorioMenu = repositorioMenu;
    }

    public Menu getMenuActual() {
        return menuActual;
    }

    public void crearMenu(String diaSemana, String fecha, int presupuestoKcal,
            ArrayList<DatosComidas> metas, ArrayList<String> nombresTiempos) throws DatoInvalidoException {
        menuActual = new Menu(diaSemana, fecha, presupuestoKcal, metas, nombresTiempos);
    }

    public ArrayList<Alimento> sugerencias(double cantidad) {
        ArrayList<Alimento> lista = new ArrayList<>();
        if (menuActual == null || cantidad <= 0) {
            return lista;
        }
        for (Alimento alimento : catalogo.getAlimentos()) {
            if (menuActual.puedeAgregar(alimento, cantidad)) {
                lista.add(alimento);
            }
        }
        return lista;
    }

    public String textoMetasPendientes() {
        if (menuActual == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String grupo : Familias.GRUPOS_SIMPLES) {
            sb.append(grupo).append(": ").append(menuActual.porcionesPendientes(grupo)).append('\n');
        }
        sb.append("Kcal restantes: ").append(menuActual.kcalRestantes());
        return sb.toString();
    }

    public void agregar(int indiceTiempo, String codigo, double cantidad) throws DatoInvalidoException {
        if (menuActual == null) {
            throw new DatoInvalidoException("Primero debe crear un menu del dia.");
        }
        Alimento alimento = catalogo.buscarPorCodigo(codigo);
        if (alimento == null) {
            throw new DatoInvalidoException("No hay alimento con codigo " + codigo + ".");
        }
        menuActual.agregarItem(indiceTiempo, alimento, cantidad);
    }

    public void sustituir(int indiceTiempo, ItemMenu viejo, String codigoNuevo)
            throws ErrorSustitucionException, DatoInvalidoException {
        if (menuActual == null) {
            throw new DatoInvalidoException("Primero debe crear un menu del dia.");
        }
        Alimento nuevo = catalogo.buscarPorCodigo(codigoNuevo);
        if (nuevo == null) {
            throw new DatoInvalidoException("No hay alimento con codigo " + codigoNuevo + ".");
        }
        menuActual.sustituir(indiceTiempo, viejo, nuevo);
    }

    public void guardar() throws ErrorArchivoException, DatoInvalidoException {
        if (menuActual == null) {
            throw new DatoInvalidoException("No hay menu para guardar.");
        }
        repositorioMenu.guardar(menuActual);
    }
}
