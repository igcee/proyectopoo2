package excepciones;

// se tira cuando dato mal formado, repe o fuera de rango (x ejemplo, para codigo de alimento duplicado en catalogo)

public class DatoInvalidoException extends Exception {

    public DatoInvalidoException(String msj) {
        super(msj);
    }
}