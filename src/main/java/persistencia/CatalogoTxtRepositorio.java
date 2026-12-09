package persistencia;

import excepciones.DatoInvalidoException;
import excepciones.ErrorArchivoException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import modelo.Alimento;
import modelo.FabricaAlimentos;

// Lee y escribe el .txt del catalogo.

public class CatalogoTxtRepositorio implements RepositorioCatalogo {

    private final Path archivo;

    public CatalogoTxtRepositorio(String rutaArchivo) {
        this.archivo = Path.of(rutaArchivo);
    }

    @Override
    public ArrayList<Alimento> cargar() throws ErrorArchivoException {
        if (!Files.isRegularFile(archivo)) {
            throw new ErrorArchivoException("No se encontro el catalogo en \"" + archivo + "\".");
        }

        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ErrorArchivoException("No se pudo leer \"" + archivo.getFileName() + "\": " + e.getMessage(), e);
        }

        ArrayList<Alimento> alimentos = new ArrayList<>();
        int numero = 0;
        for (String linea : lineas) {
            numero++;
            if (linea.trim().isEmpty()) {
                continue;
            }
            // la primera linea es el titulo de las columnas, no un alimento
            if (numero == 1 && linea.toLowerCase().startsWith("codigo|")) {
                continue;
            }
            try {
                alimentos.add(FabricaAlimentos.desdeLinea(linea, numero));
            } catch (DatoInvalidoException e) {
                throw new ErrorArchivoException("El catalogo tiene un error y no se cargo: " + e.getMessage(), e);
            }
        }
        return alimentos;
    }

    // Escribe primero un .tmp. Solo reemplaza el archivo real si la escritura termino bien.
    @Override
    public void guardar(ArrayList<Alimento> alimentos) throws ErrorArchivoException {
        if (alimentos == null) {
            throw new ErrorArchivoException("No hay alimentos para exportar.");
        }
        ArrayList<String> lineas = new ArrayList<>();
        lineas.add(FabricaAlimentos.ENCABEZADO);
        for (Alimento alimento : alimentos) {
            lineas.add(FabricaAlimentos.aLinea(alimento));
        }
        Path temp = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            Files.write(temp, lineas, StandardCharsets.UTF_8);
            Files.move(temp, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignorada) {
                // el archivo original sigue intacto
            }
            throw new ErrorArchivoException("No se pudo exportar el catalogo: " + e.getMessage(), e);
        }
    }
}
