package modelo;

import java.util.ArrayList;
import java.io.Serializable;


// en Alimento, estan los datos q comparten todos los alimentos del catalogo

public abstract class Alimento implements Serializable {
    // ^ serializable para decir q obj de una clase se pueden convertir en secuencias de bytes (osae binario )para guardarse
    // el codigo se me jodia a cada rato, y x lo q investigue esto se ocupaba 100%
    // pq sino manda NotSerializableException

    private final String codigo;
    private final String nombre;
    private final String porcionRecomendada;
    private final int kcalPorPorcion;
    private final boolean altoFibra;
    private final boolean altoSodio;
    private final boolean altoAntiox;
    private final boolean gluten;
    private final String familia;
    private final String nivelGlicemico;

    public Alimento(String codigo, String nombre, String porcionRecomendada, int kcalPorPorcion, boolean altoFibra, boolean altoSodio, boolean altoAntiox, boolean gluten, String familia, String nivelGlicemico) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.porcionRecomendada = porcionRecomendada;
        this.kcalPorPorcion = kcalPorPorcion;
        this.altoFibra = altoFibra;
        this.altoSodio = altoSodio;
        this.altoAntiox = altoAntiox;
        this.gluten = gluten;
        this.familia = familia;
        this.nivelGlicemico = nivelGlicemico;
    }

    public abstract ArrayList<DatosComidas> calcularEquivalencias(double cantidad);

    public double calcularKcal(double cantidad) {
        return kcalPorPorcion * cantidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPorcionRecomendada() {
        return porcionRecomendada;
    }

    public int getKcalPorPorcion() {
        return kcalPorPorcion;
    }

    public boolean isAltoFibra() {
        return altoFibra;
    }

    public boolean isAltoSodio() {
        return altoSodio;
    }

    public boolean isAltoAntiox() {
        return altoAntiox;
    }

    public boolean isGluten() {
        return gluten;
    }

    public String getFamilia() {
        return familia;
    }

    public String getNivelGlicemico() {
        return nivelGlicemico;
    }

    @Override
    public String toString() {
        return "Alimento [codigo=" + codigo + ", nombre=" + nombre + ", porcionRecomendada=" + porcionRecomendada + ", kcalPorPorcion=" + kcalPorPorcion + ", altoFibra=" + altoFibra + ", altoSodio=" + altoSodio + ", altoAntiox=" + altoAntiox + ", gluten=" + gluten + ", familia=" + familia + ", nivelGlicemico=" + nivelGlicemico + "]";
    }






















    



}
