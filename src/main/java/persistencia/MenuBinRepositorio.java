package persistencia;

import excepciones.ErrorArchivoException;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import modelo.Menu;
import java.io.StreamCorruptedException; // le meti esto para q sepa cuando archivo esta corrupto o da;ado
// es mas q todo pq si el archivo no se lograba abrir, salia el mismo mensaje si es q estaba corrputo


// para menu en archivo .bin
// por ejemplo, el menu del lunes 15/11/2026 se llamaria "L15-11-2026.bin"
// primero escribe en un archivo temp y luego reemplaza si todo salio bien (para caso donde algo salga mal, no se joda un archivo bueno)

public class MenuBinRepositorio implements RepositorioMenu {
    private static final String EXTENSION = ".bin";

    private final Path carpeta;

    public MenuBinRepositorio(String carpeta) {
        this.carpeta = Paths.get(carpeta);
    }

    @Override
    public void guardar(Menu menu) throws ErrorArchivoException {
        if (menu == null) {
            throw new ErrorArchivoException("No hay un menu para guardar.");
        }
        if (vacio(menu.getDiaSemana()) || vacio(menu.getFecha())) {
            throw new ErrorArchivoException("El menu no tiene dia de la semana o fecha, asi que no se puede nombrar el archivo.");
        }
        String nombre = menu.getDiaSemana() + menu.getFecha();
        Path destino = rutaDe(nombre);
        Path temp = destino.resolveSibling(destino.getFileName() + ".tmp"); //resolveSibling es para ruta de un archivo desde dir padre

        try {
            Files.createDirectories(carpeta);
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temp))) {
                salida.writeObject(menu);
            }
            // solo si se escribio completo se reemplaza el archivo anterior
            // osea q no hubieron errores ni nada raro
            Files.move(temp, destino, StandardCopyOption.REPLACE_EXISTING);
        } 

        catch (NotSerializableException e) {
            borrartemp(temp);
            throw new ErrorArchivoException("El menu contiene datos que no se pueden guardar " + e.getMessage());
        } 

        catch (IOException e) {
            borrartemp(temp);
            throw new ErrorArchivoException("No se pudo guardar el menu \"" + nombre + "\": " + e.getMessage(), e);
        }
    }

    @Override
    public Menu recuperar(String nombre) throws ErrorArchivoException {
        Path ruta = rutaDe(nombre);
        if (!Files.isRegularFile(ruta)) {
            throw new ErrorArchivoException("No existe \"" + nombre + "\" en la carpeta " + carpeta + ".");
        }
        // leer, si falla archivo queda como estaba (osea no hace el cambio de temp)
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(ruta))) {
            Object leido = entrada.readObject();
            if (!(leido instanceof Menu)) {
                throw new ErrorArchivoException("El archivo \"" + ruta.getFileName() + "\" no contiene un menu valido. El archivo se conserva sin cambios.");
            }
            return (Menu) leido;
        } catch (StreamCorruptedException e) {
            throw new ErrorArchivoException("\"" + ruta.getFileName() + "\" esta posiblemente danado o corrupto. El archivo se conserva sin cambios.", e);
            // ^ con esto q le meti ahora si sale un buen msj cuando la razon de q no se abria es archivo corrupto o danado
            // este catch tiene q ir antes q el q esta aca abajo, pq sino mandaba un error al compilar bien raro
        } catch (IOException | ClassNotFoundException e) {
            throw new ErrorArchivoException("No se pudo leer \"" + ruta.getFileName() + "\": " + e.getMessage() + ". El archivo se conserva sin cambios.", e);
        }
    }

    @Override
    public ArrayList<String> listarDisenos() throws ErrorArchivoException {
        ArrayList<String> nombres = new ArrayList<>();

        if (!Files.isDirectory(carpeta)) {
            return nombres; // no archivos = lista vacia
        }

        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta, "*" + EXTENSION)) {
            for (Path archivo : archivos) {
                String nombre = archivo.getFileName().toString();
                nombres.add(nombre.substring(0, nombre.length() - EXTENSION.length()));
            }
        } 
        
        catch (IOException e) {
            throw new ErrorArchivoException("No se pudo leer la carpeta de disenos: " + e.getMessage(), e);
        }

        Collections.sort(nombres);
        return nombres;
    }

    // convierte "L15/11/2026", "L15-11-2026" o "L15-11-2026.bin" en ruta. 
    // daba problemas con las barras ya que se hacian carpetas o cosas raras cuando lo testee

    private Path rutaDe(String nombre) throws ErrorArchivoException {

        String limpio;
        // si nombre null, lo convierte en "", sino quita espacios al inicio y fin con .trim()
        if (nombre == null){
            limpio = "";
        }
        else{
            limpio = nombre.trim();
        }

        limpio = limpio.replace('/', '-');

        // si archivo termina con extension .bin (sin importar mayus o minus por el toLowerCase) le quita la extension con substring (es para q un archivo no ser termine llamando archivo.bin.bin o algo por el estilo)
        if (limpio.toLowerCase().endsWith(EXTENSION)) {
            limpio = limpio.substring(0, limpio.length() - EXTENSION.length());
        }
        // verifica q nombre archivo solo tenga letras de "abecedario normal" y nums
        if (!limpio.matches("[A-Za-z0-9_-]+")) {
            throw new ErrorArchivoException("Nombre de diseno no valido: \"" + nombre + "\". Use la letra del dia y la fecha, por ejemplo L15/11/2026.");
        }
        
        // al final, toma ruta de carpeta, le concatena el nombre ya limpio y le anade al final la extension .bin
        return carpeta.resolve(limpio + EXTENSION);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private static void borrartemp(Path temp) {
        try {
            Files.deleteIfExists(temp);
        } 
        
        catch (IOException ignorada) {
            // Si no se puede borrar el temp, no hay nada mas que hacer.
        }
    }
}