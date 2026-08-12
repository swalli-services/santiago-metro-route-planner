import java.util.Objects;

public class Nodo {
    String linea;
    String estacion;

    public Nodo(String linea, String estacion) {
        this.linea = linea;
        this.estacion = estacion;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Nodo)) return false;

        Nodo otro = (Nodo) obj;

        return linea.equals(otro.linea) &&
               estacion.equals(otro.estacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(linea, estacion);
    }

    @Override
    public String toString() {
        return "(" + linea + ", " + estacion + ")";
    }
}