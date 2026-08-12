import java.util.ArrayList;

public class Ruta {
    private ArrayList<Nodo> nodos;
    private int tiempoTotal;
    private int transbordosTotal;

    public Ruta(ArrayList<Nodo> nodos, int tiempoTotal, int transbordosTotal) {
        this.nodos = nodos;
        this.tiempoTotal = tiempoTotal;
        this.transbordosTotal = transbordosTotal;
    }

    public static Ruta sinRuta() {
        return new Ruta(new ArrayList<>(), 0, 0);
    }

    public boolean existe() {
        return !nodos.isEmpty();
    }

    public ArrayList<Nodo> obtenerNodos() {
        return nodos;
    }

    public int obtenerTiempoTotal() {
        return tiempoTotal;
    }

    public int obtenerTransbordosTotal() {
        return transbordosTotal;
    }

    @Override
    public String toString() {
        if (!existe()) {
            return "No existe ruta disponible.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Tiempo total: ").append(tiempoTotal).append(" minutos\n");
        sb.append("Transbordos: ").append(transbordosTotal).append("\n");
        sb.append("Ruta:\n");

        for (int i = 0; i < nodos.size(); i++) {
            sb.append(nodos.get(i));

            if (i < nodos.size() - 1) {
                sb.append(" -> ");
            }
        }

        return sb.toString();
    }
}
