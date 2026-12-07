package modelo;
import java.io.Serializable;
// esto es para las equivalencias, que seria par de grupo y porciones
// sirve para decir cuantas porciones aporta un alimento a un grupo (y tambien para meta en las porciones del menu)

// estaba pensando en usar map en lugar de arrays, que en teoria lo dejaria hacer mas sencillo
// pero no ando muy bien familiarizado con esos y no estoy a alturas de la fecha de entrega como para ponerme a buscar ¯\_(ツ)_/¯

public class DatosComidas implements Serializable{
    // ^ lo mismo de serializable de alimento
    
    private final String grupo;
    private final double porciones;


    public DatosComidas(String grupo, double porciones) {
        this.grupo = grupo;
        this.porciones = porciones;
    }

    public String getGrupo() {
        return grupo;
    }

    public double getPorciones() {
        return porciones;
    }

    @Override
    public String toString() {
        return "DatosComidas [grupo=" + grupo + ", porciones=" + porciones + "]";
    }

}
