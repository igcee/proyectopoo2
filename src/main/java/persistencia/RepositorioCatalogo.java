package persistencia;

import excepciones.ErrorArchivoException;
import java.util.ArrayList;
import modelo.Alimento;

// Contrato del catalogo. El control usa esto y no sabe si el archivo es .txt.

public interface RepositorioCatalogo {

    ArrayList<Alimento> cargar() throws ErrorArchivoException;

    void guardar(ArrayList<Alimento> alimentos) throws ErrorArchivoException;
}
