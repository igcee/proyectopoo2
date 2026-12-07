package persistencia;

import excepciones.ErrorArchivoException;
import java.util.ArrayList;
import modelo.Menu;

// persistencia de disenos de menu, lo usa el control, quien no sabe si los archivos son .bin o otra cosa, esto no le importa

public interface RepositorioMenu {

    // guarda el menu asociado a su dia y fecha, y si ya habia uno a ese dia lo reemplaza
    void guardar(Menu menu) throws ErrorArchivoException;

    // recupera menu guardado x nombre (por ejemplo, "L15/11/2026")
    Menu recuperar(String nombre) throws ErrorArchivoException;

    // nombres de los disenos guardados, lista vacia si todavia no hay ninguno
    ArrayList<String> listarDisenos() throws ErrorArchivoException;
}