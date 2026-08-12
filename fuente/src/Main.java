import java.io.IOException;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Grafo grafo = new Grafo();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Sistema de rutas Metro Santiago");
        System.out.println();

        Nodo origen = leerNodo(scanner, grafo, "origen");
        Nodo destino = leerNodo(scanner, grafo, "destino");

        System.out.println();
        System.out.println("Seleccione algoritmo:");
        System.out.println("1. Menor tiempo");
        System.out.println("2. Menos transbordos");
        System.out.print("Opcion: ");

        String opcion = scanner.nextLine().trim();
        Ruta ruta;

        if (opcion.equals("2")) {
            ruta = grafo.rutaMenosTransbordos(origen, destino);
        } else {
            ruta = grafo.rutaMenorTiempo(origen, destino);
        }

        System.out.println();
        System.out.println(ruta);
        scanner.close();
    }

    private static Nodo leerNodo(Scanner scanner, Grafo grafo, String tipo) {
        while (true) {
            System.out.println("Ingrese estacion de " + tipo);
            System.out.print("Linea (ej: L1): ");
            String linea = scanner.nextLine().trim().toUpperCase(Locale.ROOT);

            System.out.print("Estacion (ej: BAQUEDANO): ");
            String estacion = scanner.nextLine().trim().toUpperCase(Locale.ROOT);

            Nodo nodo = grafo.obtenerNodo(linea, estacion);

            if (nodo != null) {
                return nodo;
            }

            System.out.println("No se encontro la estacion " + estacion + " en la linea " + linea + ".");
            System.out.println();
        }
    }
}
