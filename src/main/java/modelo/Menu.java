package modelo;

import excepciones.DatoInvalidoException;
import excepciones.ErrorSustitucionException;
import java.io.Serializable;
import java.util.ArrayList;

// el menu de un dia fecha, presupuesto, metas por grupo y los tiempos de comida
public class Menu implements Serializable {

    private static final double MARGEN = 0.0001;

    private final String diaSemana;   // L K M J V S D
    private final String fecha;
    private final int presupuestoKcal;
    private final ArrayList<DatosComidas> metas;       // una por grupo simple
    private final ArrayList<TiempoComida> tiempos = new ArrayList<>();

    public Menu(String diaSemana, String fecha, int presupuestoKcal,
                ArrayList<DatosComidas> metas, ArrayList<String> nombresTiempos) throws DatoInvalidoException {
        if (diaSemana == null || !"LKMJVSD".contains(diaSemana) || diaSemana.length() != 1) {
            throw new DatoInvalidoException("El dia debe ser una de estas letras: L, K, M, J, V, S, D.");
        }
        if (fecha == null || !fecha.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new DatoInvalidoException("La fecha debe tener el formato DD/MM/YYYY.");
        }
        if (presupuestoKcal <= 0) {
            throw new DatoInvalidoException("El presupuesto de kcal debe ser positivo.");
        }
        for (DatosComidas meta : metas) {
            if (meta.getPorciones() < 0) {
                throw new DatoInvalidoException("La meta de " + meta.getGrupo() + " no puede ser negativa.");
            }
        }
        if (nombresTiempos.size() < 3 || nombresTiempos.size() > 6) {
            throw new DatoInvalidoException("Debe haber entre 3 y 6 tiempos de comida.");
        }
        this.diaSemana = diaSemana;
        this.fecha = fecha;
        this.presupuestoKcal = presupuestoKcal;
        this.metas = new ArrayList<>(metas);
        for (String nombre : nombresTiempos) {
            tiempos.add(new TiempoComida(nombre));
        }
    }

    // calculos
    public double kcalAcumuladas() {
        double total = 0;
        for (TiempoComida t : tiempos) {
            total += t.kcal();
        }
        return total;
    }

    public double kcalRestantes() {
        return presupuestoKcal - kcalAcumuladas();
    }

    public double meta(String grupo) {
        for (DatosComidas m : metas) {
            if (m.getGrupo().equals(grupo)) {
                return m.getPorciones();
            }
        }
        return 0;
    }

    public double porcionesAportadas(String grupo) {
        double total = 0;
        for (TiempoComida t : tiempos) {
            for (ItemMenu item : t.getItems()) {
                for (DatosComidas aporte : item.aportes()) {
                    if (aporte.getGrupo().equals(grupo)) {
                        total += aporte.getPorciones();
                    }
                }
            }
        }
        return total;
    }

    public double porcionesPendientes(String grupo) {
        return meta(grupo) - porcionesAportadas(grupo);
    }

    // RF-04 cabe en las kcal que quedan y no se pasa de ninguna meta pendiente
    public boolean puedeAgregar(Alimento alimento, double cantidad) {
        if (alimento.calcularKcal(cantidad) > kcalRestantes() + MARGEN) {
            return false;
        }
        for (DatosComidas aporte : alimento.calcularEquivalencias(cantidad)) {
            if (aporte.getPorciones() > porcionesPendientes(aporte.getGrupo()) + MARGEN) {
                return false;
            }
        }
        return true;
    }

    //cambios
    public void agregarItem(int indiceTiempo, Alimento alimento, double cantidad) throws DatoInvalidoException {
        if (indiceTiempo < 0 || indiceTiempo >= tiempos.size()) {
            throw new DatoInvalidoException("Ese tiempo de comida no existe.");
        }
        if (cantidad <= 0) {
            throw new DatoInvalidoException("La cantidad de porciones debe ser positiva.");
        }
        if (!puedeAgregar(alimento, cantidad)) {
            throw new DatoInvalidoException(alimento.getNombre() + " se pasa del presupuesto o de alguna meta.");
        }
        tiempos.get(indiceTiempo).agregar(new ItemMenu(alimento, cantidad));
    }

    // RF-05cambia un item por otro alimento con las mismas equivalencias, en el mismo tiempo
    public void sustituir(int indiceTiempo, ItemMenu viejo, Alimento nuevo) throws ErrorSustitucionException {
        if (indiceTiempo < 0 || indiceTiempo >= tiempos.size()) {
            throw new ErrorSustitucionException("Ese tiempo de comida no existe.");
        }
        TiempoComida tiempo = tiempos.get(indiceTiempo);
        if (!tiempo.getItems().contains(viejo)) {
            throw new ErrorSustitucionException("Ese alimento no esta en " + tiempo.getNombre() + ".");
        }
        ItemMenu candidato = new ItemMenu(nuevo, viejo.getCantidad());

        if (viejo.aportes().isEmpty() || candidato.aportes().isEmpty()) {
            throw new ErrorSustitucionException("Los dos alimentos deben tener al menos una equivalencia.");
        }
        if (!mismasEquivalencias(viejo.aportes(), candidato.aportes())) {
            throw new ErrorSustitucionException("Las equivalencias son distintas: " + viejo.getAlimento().getNombre() + " aporta " + textoAportes(viejo.aportes()) + " y " + nuevo.getNombre() + " aporta " + textoAportes(candidato.aportes()) + ".");
        }
        double nuevoTotal = kcalAcumuladas() - viejo.kcal() + candidato.kcal();
        if (nuevoTotal > presupuestoKcal + MARGEN) {
            throw new ErrorSustitucionException("El nuevo total seria " + nuevoTotal
                    + " kcal y el presupuesto es " + presupuestoKcal + " kcal.");
        }
        tiempo.reemplazar(viejo, candidato);
    }

    // mismos grupos con las mismas porciones, sin importar el orden
    private boolean mismasEquivalencias(ArrayList<DatosComidas> a, ArrayList<DatosComidas> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (DatosComidas da : a) {
            boolean encontrado = false;
            for (DatosComidas db : b) {
                if (da.getGrupo().equals(db.getGrupo())
                        && Math.abs(da.getPorciones() - db.getPorciones()) < MARGEN) {
                    encontrado = true;
                }
            }
            if (!encontrado) {
                return false;
            }
        }
        return true;
    }

    // esto lo meti para q se vea mas bonita la salida, en lugar de "aporta [DatosComidas [grupo=HARINAS, porciones=1.0], DatosComidas [grupo=PROTEINA, ...]]"
    private String textoAportes(ArrayList<DatosComidas> aportes) {
        ArrayList<String> partes = new ArrayList<>();

        for (DatosComidas aportecillos : aportes) {
            double porciones = aportecillos.getPorciones();
            String valorFormateado;

            // si num no tiene decimales, se muestra como entero y ya (x ejemplo 2.0 se muestra como 2)
            if (porciones == Math.rint(porciones)) {
                valorFormateado = String.valueOf((long) porciones);
            } 
            else {
                valorFormateado = String.valueOf(porciones);
            }

            partes.add(valorFormateado + " de " + aportecillos.getGrupo());
        }

        return String.join(" y ", partes);
    }





    @Override
    public String toString() {
        return "Menu [diaSemana=" + diaSemana + ", fecha=" + fecha + ", presupuestoKcal=" + presupuestoKcal + ", metas="
                + metas + ", tiempos=" + tiempos + "]";
    }

    //setters getters
    public static double getMargen() {
        return MARGEN;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public String getFecha() {
        return fecha;
    }

    public int getPresupuestoKcal() {
        return presupuestoKcal;
    }

    public ArrayList<DatosComidas> getMetas() {
        return new ArrayList<>(metas);
    }

    public ArrayList<TiempoComida> getTiempos() {
        return new ArrayList<>(tiempos);
    }

    
    
}
