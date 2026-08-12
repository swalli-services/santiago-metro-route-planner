public class Arista {
    Nodo destino;
    int wt; 
    int wc; 
    String tipo;

    public Arista(Nodo destino, int wt, int wc, String tipo) {
        this.destino = destino;
        this.wt = wt;
        this.wc = wc;
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "-> " + destino +
               " | wt=" + wt +
               " | wc=" + wc +
               " | tipo=" + tipo;
    }
}
