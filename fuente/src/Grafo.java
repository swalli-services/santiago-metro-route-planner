import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.PriorityQueue;
import java.util.TreeSet;

public class Grafo {
    private static final String NOMBRE_ESTACIONES = "estaciones.txt";
    private static final String NOMBRE_VIAS = "vias.txt";

    HashMap<Nodo, ArrayList<Arista>> adyacencias;
    HashMap<String, Nodo> nodos;
    ArrayList<Nodo> nodosOrdenados;
    HashSet<Nodo> nodosDeshabilitados;
    HashSet<String> tramosDeshabilitados;

    private static class EstadoBusqueda {
        Nodo nodo;
        int costo;

        EstadoBusqueda(Nodo nodo, int costo) {
            this.nodo = nodo;
            this.costo = costo;
        }
    }

    private static class EstadoRuta {
        Nodo nodo;
        int transbordos;
        int tiempo;

        EstadoRuta(Nodo nodo, int transbordos, int tiempo) {
            this.nodo = nodo;
            this.transbordos = transbordos;
            this.tiempo = tiempo;
        }
    }

    public Grafo() throws IOException {
        this(true);
    }

    private Grafo(boolean cargarArchivos) throws IOException {
        adyacencias = new HashMap<>();
        nodos = new HashMap<>();
        nodosOrdenados = new ArrayList<>();
        nodosDeshabilitados = new HashSet<>();
        tramosDeshabilitados = new HashSet<>();

        if (cargarArchivos) {
            leerEstaciones(NOMBRE_ESTACIONES);
            leerVias(NOMBRE_VIAS);
            crearTransbordos();
        }
    }

    private String clave(String linea, String estacion) {
        return linea.trim().toUpperCase(Locale.ROOT) + "-" +
               estacion.trim().toUpperCase(Locale.ROOT);
    }

    private String claveTramo(Nodo origen, Nodo destino) {
        String claveOrigen = clave(origen.linea, origen.estacion);
        String claveDestino = clave(destino.linea, destino.estacion);

        if (claveOrigen.compareTo(claveDestino) <= 0) {
            return claveOrigen + "|" + claveDestino;
        }

        return claveDestino + "|" + claveOrigen;
    }

    private String[] separarCampos(String lineaTexto) {
        String separador = lineaTexto.contains(";") ? ";" : ",";
        return lineaTexto.split(separador);
    }

    private String limpiarCampo(String campo) {
        String texto = campo.trim();

        if (texto.length() >= 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
            return texto.substring(1, texto.length() - 1);
        }

        return texto;
    }

    public void agregarNodo(Nodo nodo) {
        if (!adyacencias.containsKey(nodo)) {
            nodosOrdenados.add(nodo);
        }

        adyacencias.putIfAbsent(nodo, new ArrayList<>());
        nodos.put(clave(nodo.linea, nodo.estacion), nodo);
    }

    public void agregarArista(Nodo origen, Nodo destino, int wt, int wc, String tipo) {
        adyacencias.get(origen).add(new Arista(destino, wt, wc, tipo));
    }

    public void agregarAristaBidireccional(Nodo origen, Nodo destino, int wt, int wc, String tipo) {
        agregarArista(origen, destino, wt, wc, tipo);
        agregarArista(destino, origen, wt, wc, tipo);
    }

    private void leerEstaciones(String archivo) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(archivo));
        String lineaTexto;

        while ((lineaTexto = br.readLine()) != null) {
            if (lineaTexto.trim().isEmpty()) continue;

            String[] partes = separarCampos(lineaTexto);

            if (partes.length < 2) {
                System.out.println("Error en estaciones.txt, linea incompleta: " + lineaTexto);
                continue;
            }

            String linea = limpiarCampo(partes[0]);
            String estacion = limpiarCampo(partes[1]);

            Nodo nodo = new Nodo(linea, estacion);
            agregarNodo(nodo);
        }

        br.close();
    }

    private void leerVias(String archivo) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(archivo));
        String lineaTexto;

        while ((lineaTexto = br.readLine()) != null) {
            if (lineaTexto.trim().isEmpty()) continue;

            String[] partes = separarCampos(lineaTexto);

            if (partes.length < 4) {
                System.out.println("Error en vias.txt, linea incompleta: " + lineaTexto);
                continue;
            }

            String linea = limpiarCampo(partes[0]);
            String estacionA = limpiarCampo(partes[1]);
            String estacionB = limpiarCampo(partes[2]);
            int tiempo = Integer.parseInt(limpiarCampo(partes[3]));

            if (linea.contains("-")) {
                continue;
            }

            Nodo nodoA = nodos.get(clave(linea, estacionA));
            Nodo nodoB = nodos.get(clave(linea, estacionB));

            if (nodoA == null || nodoB == null) {
                System.out.println("Error en vias.txt, estación no encontrada: " + lineaTexto);
                continue;
            }

            agregarAristaBidireccional(nodoA, nodoB, tiempo, 0, "tramo");
        }

        br.close();
    }

    private void crearTransbordos() {
        ArrayList<Nodo> listaNodos = new ArrayList<>(adyacencias.keySet());

        for (int i = 0; i < listaNodos.size(); i++) {
            for (int j = i + 1; j < listaNodos.size(); j++) {
                Nodo a = listaNodos.get(i);
                Nodo b = listaNodos.get(j);

                boolean mismaEstacion = a.estacion.equals(b.estacion);
                boolean distintaLinea = !a.linea.equals(b.linea);

                if (mismaEstacion && distintaLinea) {
                    agregarAristaBidireccional(a, b, 6, 1, "transbordo");
                }
            }
        }
    }

    public Nodo obtenerNodo(String linea, String estacion) {
        return nodos.get(clave(linea, estacion));
    }

    public ArrayList<Nodo> obtenerNodos() {
        return new ArrayList<>(nodosOrdenados);
    }

    public ArrayList<Nodo> obtenerTodosLosNodos() {
        return obtenerNodos();
    }

    public Grafo copiar() {
        try {
            Grafo copia = new Grafo(false);
            HashMap<Nodo, Nodo> nodosCopiados = new HashMap<>();

            for (Nodo nodo : nodosOrdenados) {
                Nodo nodoCopia = new Nodo(nodo.linea, nodo.estacion);
                copia.agregarNodo(nodoCopia);
                nodosCopiados.put(nodo, nodoCopia);
            }

            for (Nodo origen : nodosOrdenados) {
                Nodo origenCopia = nodosCopiados.get(origen);

                for (Arista arista : obtenerVecinos(origen)) {
                    Nodo destinoCopia = nodosCopiados.get(arista.destino);

                    if (destinoCopia != null) {
                        copia.agregarArista(origenCopia, destinoCopia, arista.wt, arista.wc, arista.tipo);
                    }
                }
            }

            return copia;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo copiar el grafo.", e);
        }
    }

    public ArrayList<String> obtenerLineas() {
        TreeSet<String> lineas = new TreeSet<>();

        for (Nodo nodo : nodosOrdenados) {
            lineas.add(nodo.linea);
        }

        return new ArrayList<>(lineas);
    }

    public ArrayList<Nodo> obtenerNodosPorLinea(String linea) {
        ArrayList<Nodo> nodosLinea = new ArrayList<>();

        for (Nodo nodo : nodosOrdenados) {
            if (nodo.linea.equalsIgnoreCase(linea.trim())) {
                nodosLinea.add(nodo);
            }
        }

        return nodosLinea;
    }

    public ArrayList<Arista> obtenerVecinos(Nodo nodo) {
        return adyacencias.getOrDefault(nodo, new ArrayList<>());
    }

    public boolean nodoDeshabilitado(Nodo nodo) {
        return nodosDeshabilitados.contains(nodo);
    }

    public boolean deshabilitarNodo(String linea, String estacion) {
        Nodo nodo = obtenerNodo(linea, estacion);

        if (nodo == null) {
            return false;
        }

        nodosDeshabilitados.add(nodo);
        return true;
    }

    public boolean deshabilitarLinea(String linea) {
        boolean encontroLinea = false;

        for (Nodo nodo : nodos.values()) {
            if (nodo.linea.equalsIgnoreCase(linea.trim())) {
                nodosDeshabilitados.add(nodo);
                encontroLinea = true;
            }
        }

        return encontroLinea;
    }

    public boolean habilitarLinea(String linea) {
        boolean encontroLinea = false;

        for (Nodo nodo : nodos.values()) {
            if (nodo.linea.equalsIgnoreCase(linea.trim())) {
                nodosDeshabilitados.remove(nodo);
                encontroLinea = true;
            }
        }

        return encontroLinea;
    }

    public boolean habilitarNodo(String linea, String estacion) {
        Nodo nodo = obtenerNodo(linea, estacion);

        if (nodo == null) {
            return false;
        }

        nodosDeshabilitados.remove(nodo);
        return true;
    }

    public void eliminarEstacionFisica(String estacion) {
        ArrayList<Nodo> nodosAEliminar = new ArrayList<>();

        for (Nodo nodo : nodosOrdenados) {
            if (nodo.estacion.equalsIgnoreCase(estacion.trim())) {
                nodosAEliminar.add(nodo);
            }
        }

        for (Nodo nodo : nodosAEliminar) {
            adyacencias.remove(nodo);
            nodos.remove(clave(nodo.linea, nodo.estacion));
            nodosOrdenados.remove(nodo);
            nodosDeshabilitados.remove(nodo);
        }

        for (ArrayList<Arista> aristas : adyacencias.values()) {
            aristas.removeIf(arista -> nodosAEliminar.contains(arista.destino));
        }
    }

    public boolean deshabilitarTramo(String linea, String estacionA, String estacionB) {
        Nodo nodoA = obtenerNodo(linea, estacionA);
        Nodo nodoB = obtenerNodo(linea, estacionB);

        if (nodoA == null || nodoB == null || !existeArista(nodoA, nodoB)) {
            return false;
        }

        tramosDeshabilitados.add(claveTramo(nodoA, nodoB));
        return true;
    }

    public boolean habilitarTramo(String linea, String estacionA, String estacionB) {
        Nodo nodoA = obtenerNodo(linea, estacionA);
        Nodo nodoB = obtenerNodo(linea, estacionB);

        if (nodoA == null || nodoB == null) {
            return false;
        }

        tramosDeshabilitados.remove(claveTramo(nodoA, nodoB));
        return true;
    }

    public void limpiarDeshabilitados() {
        nodosDeshabilitados.clear();
        tramosDeshabilitados.clear();
    }

    private boolean existeArista(Nodo origen, Nodo destino) {
        for (Arista arista : obtenerVecinos(origen)) {
            if (arista.destino.equals(destino)) {
                return true;
            }
        }

        return false;
    }

    private boolean nodoHabilitado(Nodo nodo) {
        return !nodosDeshabilitados.contains(nodo);
    }

    private boolean aristaHabilitada(Nodo origen, Arista arista) {
        return nodoHabilitado(origen) &&
               nodoHabilitado(arista.destino) &&
               !tramosDeshabilitados.contains(claveTramo(origen, arista.destino));
    }

    public Ruta rutaMenorTiempo(Nodo origen, Nodo destino) {
        if (origen == null || destino == null ||
            !nodoHabilitado(origen) || !nodoHabilitado(destino)) {
            return Ruta.sinRuta();
        }

        HashMap<Nodo, Integer> distancia = new HashMap<>();
        HashMap<Nodo, Nodo> anterior = new HashMap<>();
        PriorityQueue<EstadoBusqueda> cola = new PriorityQueue<>(
            (a, b) -> Integer.compare(a.costo, b.costo)
        );

        for (Nodo nodo : adyacencias.keySet()) {
            distancia.put(nodo, Integer.MAX_VALUE);
        }

        distancia.put(origen, 0);
        cola.add(new EstadoBusqueda(origen, 0));

        while (!cola.isEmpty()) {
            EstadoBusqueda actual = cola.poll();

            if (actual.costo != distancia.get(actual.nodo)) {
                continue;
            }

            if (actual.nodo.equals(destino)) {
                break;
            }

            for (Arista arista : obtenerVecinos(actual.nodo)) {
                if (!aristaHabilitada(actual.nodo, arista)) {
                    continue;
                }

                int nuevoCosto = actual.costo + arista.wt;

                if (nuevoCosto < distancia.getOrDefault(arista.destino, Integer.MAX_VALUE)) {
                    distancia.put(arista.destino, nuevoCosto);
                    anterior.put(arista.destino, actual.nodo);
                    cola.add(new EstadoBusqueda(arista.destino, nuevoCosto));
                }
            }
        }

        return construirRuta(origen, destino, anterior);
    }

    public Ruta rutaMenosTransbordos(Nodo origen, Nodo destino) {
        if (origen == null || destino == null ||
            !nodoHabilitado(origen) || !nodoHabilitado(destino)) {
            return Ruta.sinRuta();
        }

        HashMap<Nodo, Integer> transbordos = new HashMap<>();
        HashMap<Nodo, Integer> tiempos = new HashMap<>();
        HashMap<Nodo, Nodo> anterior = new HashMap<>();
        PriorityQueue<EstadoRuta> cola = new PriorityQueue<>((a, b) -> {
            if (a.transbordos != b.transbordos) {
                return Integer.compare(a.transbordos, b.transbordos);
            }

            return Integer.compare(a.tiempo, b.tiempo);
        });

        for (Nodo nodo : adyacencias.keySet()) {
            transbordos.put(nodo, Integer.MAX_VALUE);
            tiempos.put(nodo, Integer.MAX_VALUE);
        }

        transbordos.put(origen, 0);
        tiempos.put(origen, 0);
        cola.add(new EstadoRuta(origen, 0, 0));

        while (!cola.isEmpty()) {
            EstadoRuta actual = cola.poll();

            if (actual.transbordos != transbordos.get(actual.nodo) ||
                actual.tiempo != tiempos.get(actual.nodo)) {
                continue;
            }

            if (actual.nodo.equals(destino)) {
                break;
            }

            for (Arista arista : obtenerVecinos(actual.nodo)) {
                if (!aristaHabilitada(actual.nodo, arista)) {
                    continue;
                }

                int nuevosTransbordos = actual.transbordos + arista.wc;
                int nuevoTiempo = actual.tiempo + arista.wt;

                boolean mejoraTransbordos = nuevosTransbordos < transbordos.getOrDefault(arista.destino, Integer.MAX_VALUE);
                boolean empataTransbordos = nuevosTransbordos == transbordos.getOrDefault(arista.destino, Integer.MAX_VALUE);
                boolean mejoraTiempo = nuevoTiempo < tiempos.getOrDefault(arista.destino, Integer.MAX_VALUE);

                if (mejoraTransbordos || (empataTransbordos && mejoraTiempo)) {
                    transbordos.put(arista.destino, nuevosTransbordos);
                    tiempos.put(arista.destino, nuevoTiempo);
                    anterior.put(arista.destino, actual.nodo);
                    cola.add(new EstadoRuta(arista.destino, nuevosTransbordos, nuevoTiempo));
                }
            }
        }

        return construirRuta(origen, destino, anterior);
    }

    private Ruta construirRuta(Nodo origen, Nodo destino, HashMap<Nodo, Nodo> anterior) {
        if (origen.equals(destino)) {
            ArrayList<Nodo> ruta = new ArrayList<>();
            ruta.add(origen);
            return new Ruta(ruta, 0, 0);
        }

        if (!anterior.containsKey(destino)) {
            return Ruta.sinRuta();
        }

        ArrayList<Nodo> ruta = new ArrayList<>();
        Nodo actual = destino;

        while (actual != null) {
            ruta.add(actual);

            if (actual.equals(origen)) {
                break;
            }

            actual = anterior.get(actual);
        }

        Collections.reverse(ruta);
        return crearRutaConCostos(ruta);
    }

    private Ruta crearRutaConCostos(ArrayList<Nodo> ruta) {
        int tiempoTotal = 0;
        int transbordosTotal = 0;

        for (int i = 0; i < ruta.size() - 1; i++) {
            Nodo actual = ruta.get(i);
            Nodo siguiente = ruta.get(i + 1);

            for (Arista arista : obtenerVecinos(actual)) {
                if (arista.destino.equals(siguiente)) {
                    tiempoTotal += arista.wt;
                    transbordosTotal += arista.wc;
                    break;
                }
            }
        }

        return new Ruta(ruta, tiempoTotal, transbordosTotal);
    }

    public void mostrarGrafo() {
        for (Nodo nodo : adyacencias.keySet()) {
            System.out.println(nodo + " conecta con:");

            for (Arista arista : adyacencias.get(nodo)) {
                System.out.println("   " + arista);
            }

            System.out.println();
        }
    }
}
