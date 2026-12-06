package excepciones;

// para cuando no deja leer/escribir archivo (no existe, se jodio, no deja escribir ... etc)

public class ErrorArchivoException extends Exception {

    public ErrorArchivoException(String msj) {
        super(msj);
    }

    public ErrorArchivoException(String msj, Throwable causa) {
        super(msj, causa);
    }
}