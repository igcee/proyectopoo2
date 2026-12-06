package excepciones;

// cuando sustitucion de alimentos esta mal (equivalencias distintas, otro tiempo de comida, presupuesto q se sale del estadio)

public class ErrorSustitucionException extends Exception {

    public ErrorSustitucionException(String motivo) {
        super(motivo);
    }
}