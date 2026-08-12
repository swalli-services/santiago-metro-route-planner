import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

public class InterfazMetro extends JFrame {
    private static final String RUTA_MAPA = "metro.png";
    private static final String RUTA_POSICIONES = "posiciones.txt";
    private static final int ANCHO_MAPA = 1100;
    private static final int ALTO_MAPA = 760;
    private static final int TAMANO_BOTON_ESTACION = 16;
    private static final double ZOOM_MINIMO = 0.35;
    private static final double ZOOM_MAXIMO = 2.50;
    private static final double PASO_ZOOM = 0.15;
    private static final boolean HABILITAR_MODO_EDICION = false;

    private Grafo grafoOriginal;
    private JComboBox<Nodo> comboOrigen;
    private JComboBox<Nodo> comboDestino;
    private JTextArea areaAvisos;
    private JTextArea areaResultado;
    private JLabel etiquetaEdicion;
    private JLabel etiquetaZoom;
    private JLayeredPane panelMapa;
    private JScrollPane scrollMapa;
    private JLabel fondoMapa;
    private ImageIcon imagenMapaOriginal;
    private int anchoBaseMapa;
    private int altoBaseMapa;

    private HashSet<String> estacionesDeshabilitadas;
    private Map<String, JButton> botonesEstaciones;
    private Map<String, Point> coordenadasEstaciones;
    private Map<String, List<String>> estacionesPorLinea;
    private Map<String, String> lineaPrincipalPorEstacion;
    private Map<String, Color> coloresLinea;
    private HashSet<String> estacionesTerminales;
    private Map<String, Timer> temporizadoresClick;

    private String lineaInicioTramo;
    private String estacionInicioTramo;
    private boolean modoEdicion;
    private Point puntoInicioArrastre;
    private double escalaMapa;

    public InterfazMetro() throws IOException {
        grafoOriginal = new Grafo();
        estacionesDeshabilitadas = new HashSet<>();
        botonesEstaciones = new HashMap<>();
        coordenadasEstaciones = new HashMap<>();
        estacionesPorLinea = new HashMap<>();
        lineaPrincipalPorEstacion = new HashMap<>();
        coloresLinea = new HashMap<>();
        estacionesTerminales = new HashSet<>();
        temporizadoresClick = new HashMap<>();
        modoEdicion = false;
        puntoInicioArrastre = null;
        escalaMapa = 1.0;
        anchoBaseMapa = ANCHO_MAPA;
        altoBaseMapa = ALTO_MAPA;

        cargarColoresLinea();
        cargarEstacionesPorLinea();
        inicializarImagenMapa();
        cargarCoordenadasEjemplo();
        cargarCoordenadasInicialesSiExisten();
        generarCoordenadasFaltantes();
        ToolTipManager.sharedInstance().setInitialDelay(150);
        ToolTipManager.sharedInstance().setDismissDelay(5000);

        setTitle("Rutas optimas Metro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1260, 820));
        setLayout(new BorderLayout(10, 10));

        add(crearPanelControles(), BorderLayout.NORTH);
        add(crearPanelMapa(), BorderLayout.CENTER);
        add(crearPanelResultado(), BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboOrigen = new JComboBox<>(new DefaultComboBoxModel<>(grafoOriginal.obtenerTodosLosNodos().toArray(new Nodo[0])));
        comboDestino = new JComboBox<>(new DefaultComboBoxModel<>(grafoOriginal.obtenerTodosLosNodos().toArray(new Nodo[0])));

        JButton btnMenorTiempo = new JButton("Calcular menor tiempo");
        JButton btnMenosTransbordos = new JButton("Calcular menos transbordos");
        JButton btnRestablecer = new JButton("Restablecer fallas");
        JButton btnModoEdicion = new JButton("Activar modo edicion");
        JButton btnGuardarCoordenadas = new JButton("Guardar coordenadas");
        JButton btnCargarCoordenadas = new JButton("Cargar coordenadas");
        JButton btnZoomMenos = new JButton("-");
        JButton btnZoomMas = new JButton("+");
        JButton btnZoomNormal = new JButton("100%");

        btnMenorTiempo.addActionListener(e -> calcularMenorTiempo());
        btnMenosTransbordos.addActionListener(e -> calcularMenosTransbordos());
        btnRestablecer.addActionListener(e -> restablecerFallas());
        btnModoEdicion.addActionListener(e -> activarModoEdicion(btnModoEdicion));
        btnGuardarCoordenadas.addActionListener(e -> guardarCoordenadas());
        btnCargarCoordenadas.addActionListener(e -> cargarCoordenadas());
        btnZoomMenos.addActionListener(e -> cambiarZoom(escalaMapa - PASO_ZOOM));
        btnZoomMas.addActionListener(e -> cambiarZoom(escalaMapa + PASO_ZOOM));
        btnZoomNormal.addActionListener(e -> cambiarZoom(1.0));

        etiquetaEdicion = new JLabel("Pasa el cursor sobre una estacion");
        etiquetaZoom = new JLabel("Zoom: 100%");

        panel.add(new JLabel("Origen: "));
        panel.add(comboOrigen);
        panel.add(Box.createHorizontalStrut(12));
        panel.add(new JLabel("Destino: "));
        panel.add(comboDestino);
        panel.add(Box.createHorizontalStrut(12));
        panel.add(btnMenorTiempo);
        panel.add(Box.createHorizontalStrut(8));
        panel.add(btnMenosTransbordos);
        panel.add(Box.createHorizontalStrut(8));
        panel.add(btnRestablecer);
        panel.add(Box.createHorizontalStrut(12));
        if (HABILITAR_MODO_EDICION) {
            panel.add(btnModoEdicion);
            panel.add(Box.createHorizontalStrut(8));
            panel.add(btnGuardarCoordenadas);
            panel.add(Box.createHorizontalStrut(8));
            panel.add(btnCargarCoordenadas);
            panel.add(Box.createHorizontalStrut(12));
        }
        panel.add(new JLabel("Zoom: "));
        panel.add(btnZoomMenos);
        panel.add(Box.createHorizontalStrut(4));
        panel.add(btnZoomNormal);
        panel.add(Box.createHorizontalStrut(4));
        panel.add(btnZoomMas);
        panel.add(Box.createHorizontalStrut(8));
        panel.add(etiquetaZoom);
        panel.add(Box.createHorizontalStrut(12));
        panel.add(etiquetaEdicion);

        return panel;
    }

    private JScrollPane crearPanelMapa() {
        panelMapa = new JLayeredPane();
        panelMapa.setLayout(null);
        panelMapa.setPreferredSize(new Dimension(anchoMapaEscalado(), altoMapaEscalado()));
        panelMapa.setSize(new Dimension(anchoMapaEscalado(), altoMapaEscalado()));

        fondoMapa = crearFondoMapa();
        panelMapa.add(fondoMapa, JLayeredPane.DEFAULT_LAYER);

        crearBotonesEstaciones();
        aplicarZoomMapa();

        scrollMapa = new JScrollPane(panelMapa);
        scrollMapa.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollMapa.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollMapa.getHorizontalScrollBar().setUnitIncrement(18);
        scrollMapa.getVerticalScrollBar().setUnitIncrement(18);
        scrollMapa.getHorizontalScrollBar().setBlockIncrement(120);
        scrollMapa.getVerticalScrollBar().setBlockIncrement(120);
        return scrollMapa;
    }

    private JLabel crearFondoMapa() {
        if (imagenMapaOriginal != null) {
            return new JLabel();
        }

        JLabel placeholder = new JLabel("Agrega metro.png en la carpeta del proyecto para usarlo como mapa de fondo.");
        placeholder.setOpaque(true);
        placeholder.setBackground(new Color(235, 238, 242));
        placeholder.setForeground(new Color(70, 78, 90));
        placeholder.setHorizontalAlignment(JLabel.CENTER);
        placeholder.setVerticalAlignment(JLabel.CENTER);
        return placeholder;
    }

    private void inicializarImagenMapa() {
        File archivo = new File(RUTA_MAPA);

        if (archivo.exists()) {
            imagenMapaOriginal = new ImageIcon(RUTA_MAPA);
            anchoBaseMapa = imagenMapaOriginal.getIconWidth();
            altoBaseMapa = imagenMapaOriginal.getIconHeight();
            return;
        }

        imagenMapaOriginal = null;
        anchoBaseMapa = ANCHO_MAPA;
        altoBaseMapa = ALTO_MAPA;
    }

    private JPanel crearPanelResultado() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(390, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        areaAvisos = crearAreaTexto();
        areaResultado = crearAreaTexto();

        JPanel panelAvisos = crearSeccionTexto("Avisos", areaAvisos, 260);
        JPanel panelResultados = crearSeccionTexto("Resultados", areaResultado, 420);

        panel.add(panelAvisos);
        panel.add(Box.createVerticalStrut(10));
        panel.add(panelResultados);

        areaResultado.setText("Seleccione origen y destino, luego calcule una ruta.");
        actualizarAvisos();
        return panel;
    }

    private JTextArea crearAreaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }

    private JPanel crearSeccionTexto(String titulo, JTextArea area, int alto) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(titulo),
            BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        panel.setPreferredSize(new Dimension(360, alto));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private void cargarEstacionesPorLinea() {
        for (String linea : grafoOriginal.obtenerLineas()) {
            ArrayList<Nodo> nodosLinea = grafoOriginal.obtenerNodosPorLinea(linea);
            ArrayList<String> estaciones = new ArrayList<>();

            for (Nodo nodo : nodosLinea) {
                estaciones.add(nodo.estacion);
                lineaPrincipalPorEstacion.putIfAbsent(nodo.estacion, nodo.linea);
            }

            estacionesPorLinea.put(linea, estaciones);

            if (!estaciones.isEmpty()) {
                estacionesTerminales.add(linea + "|" + estaciones.get(0));
                estacionesTerminales.add(linea + "|" + estaciones.get(estaciones.size() - 1));
            }
        }
    }

    private void cargarColoresLinea() {
        coloresLinea.put("L1", new Color(210, 35, 42));
        coloresLinea.put("L2", new Color(245, 196, 0));
        coloresLinea.put("L3", new Color(124, 74, 36));
        coloresLinea.put("L4", new Color(0, 102, 204));
        coloresLinea.put("L4A", new Color(0, 188, 212));
        coloresLinea.put("L5", new Color(0, 145, 80));
        coloresLinea.put("L6", new Color(132, 67, 162));
    }

    private void cargarCoordenadasEjemplo() {
        // Reemplaza estas coordenadas por las posiciones reales sobre metro.png.
        // La clave debe ser el nombre fisico de la estacion, sin linea.
        // Por defecto no se cargan ejemplos para que todas las estaciones
        // aparezcan centradas y repartidas en una grilla inicial.
        // coordenadasEstaciones.put("LOS HEROES", new Point(430, 280));
    }

    private void cargarCoordenadasInicialesSiExisten() {
        File archivo = new File(RUTA_POSICIONES);

        if (!archivo.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String lineaTexto;

            while ((lineaTexto = br.readLine()) != null) {
                String[] partes = lineaTexto.split(";");

                if (partes.length < 4) {
                    continue;
                }

                String estacion = partes[1].trim();
                int x = Integer.parseInt(partes[2].trim());
                int y = Integer.parseInt(partes[3].trim());

                x = limitar(x, 0, anchoBaseMapa - TAMANO_BOTON_ESTACION);
                y = limitar(y, 0, altoBaseMapa - TAMANO_BOTON_ESTACION);
                coordenadasEstaciones.put(estacion, new Point(x, y));
            }
        } catch (IOException | NumberFormatException e) {
            coordenadasEstaciones.clear();
        }
    }

    private void generarCoordenadasFaltantes() {
        ArrayList<String> estacionesUnicas = new ArrayList<>();
        HashSet<String> vistas = new HashSet<>();

        for (Nodo nodo : grafoOriginal.obtenerTodosLosNodos()) {
            if (!vistas.contains(nodo.estacion)) {
                vistas.add(nodo.estacion);
                estacionesUnicas.add(nodo.estacion);
            }
        }

        int columnas = (int) Math.ceil(Math.sqrt(estacionesUnicas.size()));
        int filas = (int) Math.ceil((double) estacionesUnicas.size() / columnas);
        int margenX = Math.max(40, anchoBaseMapa / 12);
        int margenY = Math.max(40, altoBaseMapa / 12);
        int anchoDisponible = Math.max(1, anchoBaseMapa - margenX * 2);
        int altoDisponible = Math.max(1, altoBaseMapa - margenY * 2);
        int separacionX = columnas <= 1 ? 0 : anchoDisponible / (columnas - 1);
        int separacionY = filas <= 1 ? 0 : altoDisponible / (filas - 1);

        for (int i = 0; i < estacionesUnicas.size(); i++) {
            String estacion = estacionesUnicas.get(i);

            if (coordenadasEstaciones.containsKey(estacion)) {
                continue;
            }

            int columna = i % columnas;
            int fila = i / columnas;
            int x = margenX + columna * separacionX;
            int y = margenY + fila * separacionY;

            coordenadasEstaciones.put(estacion, new Point(x, y));
        }
    }

    private void crearBotonesEstaciones() {
        for (String estacion : coordenadasEstaciones.keySet()) {
            JButton boton = crearBotonEstacion(estacion);

            aplicarBoundsBoton(estacion, boton);

            botonesEstaciones.put(estacion, boton);
            panelMapa.add(boton, JLayeredPane.PALETTE_LAYER);
        }
    }

    private JButton crearBotonEstacion(String estacion) {
        JButton boton = new JButton();
        String linea = lineaPrincipalPorEstacion.get(estacion);

        boton.setToolTipText(textoTooltipEstacion(linea, estacion));
        boton.setFocusable(false);
        pintarBotonActivo(boton, linea, estacion);
        ToolTipManager.sharedInstance().registerComponent(boton);
        hacerBotonArrastrable(boton, estacion);

        return boton;
    }

    private void hacerBotonArrastrable(JButton boton, String estacion) {
        MouseAdapter adaptador = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!modoEdicion) {
                    return;
                }

                puntoInicioArrastre = e.getPoint();
                Point puntoBase = coordenadasEstaciones.get(estacion);
                actualizarInfoEdicion(estacion, puntoBase.x, puntoBase.y);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!modoEdicion || puntoInicioArrastre == null) {
                    return;
                }

                int nuevoX = boton.getX() + e.getX() - puntoInicioArrastre.x;
                int nuevoY = boton.getY() + e.getY() - puntoInicioArrastre.y;

                nuevoX = limitar(nuevoX, 0, anchoMapaEscalado() - boton.getWidth());
                nuevoY = limitar(nuevoY, 0, altoMapaEscalado() - boton.getHeight());

                boton.setLocation(nuevoX, nuevoY);
                actualizarInfoEdicion(estacion, coordenadaBase(nuevoX), coordenadaBase(nuevoY));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!modoEdicion) {
                    return;
                }

                actualizarCoordenadaDesdePantalla(estacion, boton.getX(), boton.getY());
                puntoInicioArrastre = null;
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                actualizarInfoCursor(estacion);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!modoEdicion) {
                    etiquetaEdicion.setText("Pasa el cursor sobre una estacion");
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (modoEdicion) {
                    return;
                }

                String linea = lineaPrincipalPorEstacion.get(estacion);

                if (e.getClickCount() == 2) {
                    detenerTemporizadorClick(estacion);
                    manejarDobleClick(linea, estacion);
                } else if (e.getClickCount() == 1) {
                    programarClickSimple(estacion);
                }
            }
        };

        boton.addMouseListener(adaptador);
        boton.addMouseMotionListener(adaptador);
    }

    private void programarClickSimple(String estacion) {
        detenerTemporizadorClick(estacion);

        Timer timer = new Timer(240, e -> {
            alternarEstadoEstacion(estacion);
            temporizadoresClick.remove(estacion);
        });

        timer.setRepeats(false);
        temporizadoresClick.put(estacion, timer);
        timer.start();
    }

    private void detenerTemporizadorClick(String estacion) {
        Timer timer = temporizadoresClick.remove(estacion);

        if (timer != null) {
            timer.stop();
        }
    }

    private void activarModoEdicion(JButton botonModoEdicion) {
        modoEdicion = !modoEdicion;
        puntoInicioArrastre = null;

        if (modoEdicion) {
            botonModoEdicion.setText("Desactivar modo edicion");
            etiquetaEdicion.setText("Modo edicion activo: arrastra estaciones");
        } else {
            botonModoEdicion.setText("Activar modo edicion");
            etiquetaEdicion.setText("Modo edicion desactivado");
        }
    }

    private void actualizarCoordenada(String estacion, int x, int y) {
        coordenadasEstaciones.put(estacion, new Point(x, y));
        actualizarInfoEdicion(estacion, x, y);
    }

    private void actualizarCoordenadaDesdePantalla(String estacion, int xPantalla, int yPantalla) {
        int x = coordenadaBase(xPantalla);
        int y = coordenadaBase(yPantalla);
        actualizarCoordenada(estacion, x, y);
        aplicarBoundsBoton(estacion, botonesEstaciones.get(estacion));
    }

    private void actualizarInfoEdicion(String estacion, int x, int y) {
        String linea = lineaPrincipalPorEstacion.get(estacion);
        etiquetaEdicion.setText("Moviendo: (" + linea + ", " + estacion + ") - x=" + x + " y=" + y);
    }

    private void actualizarInfoCursor(String estacion) {
        String linea = lineaPrincipalPorEstacion.get(estacion);
        Point punto = coordenadasEstaciones.get(estacion);

        if (punto == null) {
            etiquetaEdicion.setText("(" + linea + ", " + estacion + ")");
            return;
        }

        etiquetaEdicion.setText("(" + linea + ", " + estacion + ") - x=" + punto.x + " y=" + punto.y);
    }

    private void actualizarAvisos() {
        if (areaAvisos == null) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Instrucciones\n");
        sb.append("- Selecciona origen y destino.\n");
        sb.append("- Usa los botones de calculo para buscar ruta.\n");
        sb.append("- Click en una estacion: habilitar/deshabilitar.\n");
        sb.append("- Doble click en dos estaciones de la misma linea: cortar tramo.\n");
        sb.append("- Usa zoom y barras de scroll para moverte por el mapa.\n\n");

        sb.append("Fallas activas\n");

        if (estacionesDeshabilitadas.isEmpty()) {
            sb.append("Sin fallas registradas.");
        } else {
            ArrayList<String> fallas = new ArrayList<>(estacionesDeshabilitadas);
            fallas.sort(String::compareTo);

            for (String estacion : fallas) {
                String linea = lineaPrincipalPorEstacion.get(estacion);
                sb.append("- ").append(linea).append(" / ").append(estacion).append("\n");
            }
        }

        areaAvisos.setText(sb.toString());
    }

    private int limitar(int valor, int minimo, int maximo) {
        return Math.max(minimo, Math.min(valor, maximo));
    }

    private double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(valor, maximo));
    }

    private int anchoMapaEscalado() {
        return Math.max(1, (int) Math.round(anchoBaseMapa * escalaMapa));
    }

    private int altoMapaEscalado() {
        return Math.max(1, (int) Math.round(altoBaseMapa * escalaMapa));
    }

    private int tamanoBotonEscalado() {
        return Math.max(6, (int) Math.round(TAMANO_BOTON_ESTACION * escalaMapa));
    }

    private int coordenadaPantalla(int coordenadaBase) {
        return (int) Math.round(coordenadaBase * escalaMapa);
    }

    private int coordenadaBase(int coordenadaPantalla) {
        return (int) Math.round(coordenadaPantalla / escalaMapa);
    }

    private void aplicarBoundsBoton(String estacion, JButton boton) {
        if (boton == null) {
            return;
        }

        Point punto = coordenadasEstaciones.get(estacion);
        int tamano = tamanoBotonEscalado();

        boton.setBounds(
            coordenadaPantalla(punto.x),
            coordenadaPantalla(punto.y),
            tamano,
            tamano
        );
    }

    private void cambiarZoom(double nuevaEscala) {
        double escalaAnterior = escalaMapa;
        Point centroVista = obtenerCentroVista();

        escalaMapa = limitar(nuevaEscala, ZOOM_MINIMO, ZOOM_MAXIMO);
        aplicarZoomMapa();

        if (centroVista != null && escalaAnterior > 0) {
            centrarVistaDespuesDeZoom(centroVista, escalaAnterior);
        }
    }

    private void aplicarZoomMapa() {
        int ancho = anchoMapaEscalado();
        int alto = altoMapaEscalado();

        if (imagenMapaOriginal != null) {
            Image imagenEscalada = imagenMapaOriginal.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            fondoMapa.setIcon(new ImageIcon(imagenEscalada));
            fondoMapa.setText(null);
        }

        fondoMapa.setBounds(0, 0, ancho, alto);
        Dimension dimension = new Dimension(ancho, alto);
        panelMapa.setPreferredSize(dimension);
        panelMapa.setMinimumSize(dimension);
        panelMapa.setSize(dimension);

        for (String estacion : botonesEstaciones.keySet()) {
            aplicarBoundsBoton(estacion, botonesEstaciones.get(estacion));
        }

        etiquetaZoom.setText("Zoom: " + Math.round(escalaMapa * 100) + "%");
        panelMapa.revalidate();
        panelMapa.repaint();
    }

    private Point obtenerCentroVista() {
        if (scrollMapa == null) {
            return null;
        }

        Point posicion = scrollMapa.getViewport().getViewPosition();
        Dimension tamanoVista = scrollMapa.getViewport().getExtentSize();
        return new Point(posicion.x + tamanoVista.width / 2, posicion.y + tamanoVista.height / 2);
    }

    private void centrarVistaDespuesDeZoom(Point centroAnterior, double escalaAnterior) {
        double factor = escalaMapa / escalaAnterior;
        int nuevoCentroX = (int) Math.round(centroAnterior.x * factor);
        int nuevoCentroY = (int) Math.round(centroAnterior.y * factor);
        Dimension tamanoVista = scrollMapa.getViewport().getExtentSize();

        int maxX = Math.max(0, anchoMapaEscalado() - tamanoVista.width);
        int maxY = Math.max(0, altoMapaEscalado() - tamanoVista.height);
        int nuevoX = limitar(nuevoCentroX - tamanoVista.width / 2, 0, maxX);
        int nuevoY = limitar(nuevoCentroY - tamanoVista.height / 2, 0, maxY);

        scrollMapa.getViewport().setViewPosition(new Point(nuevoX, nuevoY));
    }

    private void guardarCoordenadas() {
        try {
            respaldarCoordenadasActuales();

            try (PrintWriter pw = new PrintWriter(new FileWriter(RUTA_POSICIONES))) {
                for (String estacion : botonesEstaciones.keySet()) {
                    String linea = lineaPrincipalPorEstacion.get(estacion);
                    Point punto = coordenadasEstaciones.get(estacion);

                    pw.println(linea + ";" + estacion + ";" + punto.x + ";" + punto.y);
                }
            }

            areaAvisos.setText(areaAvisos.getText() + "\n\nCoordenadas guardadas en " + RUTA_POSICIONES + ".");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudieron guardar las coordenadas.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void respaldarCoordenadasActuales() throws IOException {
        File archivo = new File(RUTA_POSICIONES);

        if (archivo.exists()) {
            Files.copy(
                archivo.toPath(),
                new File("posiciones_backup.txt").toPath(),
                StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private void cargarCoordenadas() {
        File archivo = new File(RUTA_POSICIONES);

        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(
                this,
                "No existe el archivo " + RUTA_POSICIONES + ".",
                "Archivo no encontrado",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int cargadas = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String lineaTexto;

            while ((lineaTexto = br.readLine()) != null) {
                String[] partes = lineaTexto.split(";");

                if (partes.length < 4) {
                    continue;
                }

                String estacion = partes[1].trim();
                int x = Integer.parseInt(partes[2].trim());
                int y = Integer.parseInt(partes[3].trim());
                JButton boton = botonesEstaciones.get(estacion);

                if (boton == null) {
                    continue;
                }

                x = limitar(x, 0, anchoBaseMapa - TAMANO_BOTON_ESTACION);
                y = limitar(y, 0, altoBaseMapa - TAMANO_BOTON_ESTACION);

                coordenadasEstaciones.put(estacion, new Point(x, y));
                aplicarBoundsBoton(estacion, boton);
                cargadas++;
            }

            panelMapa.repaint();
            areaAvisos.setText(areaAvisos.getText() + "\n\nCoordenadas cargadas desde " + RUTA_POSICIONES + ": " + cargadas + " estaciones.");
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudieron cargar las coordenadas.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void alternarEstadoEstacion(String estacion) {
        if (estacionesDeshabilitadas.contains(estacion)) {
            estacionesDeshabilitadas.remove(estacion);
        } else {
            estacionesDeshabilitadas.add(estacion);
        }

        actualizarBotonEstacion(estacion);
        actualizarAvisos();
    }

    private void manejarDobleClick(String linea, String estacion) {
        if (linea == null) {
            JOptionPane.showMessageDialog(this, "No se encontro la linea de la estacion seleccionada.");
            return;
        }

        if (estacionInicioTramo == null) {
            estacionInicioTramo = estacion;
            lineaInicioTramo = linea;
            areaAvisos.setText(areaAvisos.getText() + "\n\nInicio de tramo seleccionado: " + linea + " - " + estacion);
            return;
        }

        if (!lineaInicioTramo.equals(linea)) {
            JOptionPane.showMessageDialog(
                this,
                "No se puede deshabilitar un tramo entre lineas distintas.",
                "Tramo invalido",
                JOptionPane.WARNING_MESSAGE
            );
            limpiarSeleccionTramo();
            return;
        }

        deshabilitarTramo(linea, estacionInicioTramo, estacion);
        limpiarSeleccionTramo();
    }

    private void deshabilitarTramo(String linea, String estacionInicio, String estacionFin) {
        List<String> estaciones = estacionesPorLinea.get(linea);

        if (estaciones == null) {
            return;
        }

        int indiceInicio = estaciones.indexOf(estacionInicio);
        int indiceFin = estaciones.indexOf(estacionFin);

        if (indiceInicio == -1 || indiceFin == -1) {
            JOptionPane.showMessageDialog(this, "No se encontraron ambas estaciones en la linea " + linea + ".");
            return;
        }

        int desde = Math.min(indiceInicio, indiceFin);
        int hasta = Math.max(indiceInicio, indiceFin);

        for (int i = desde; i <= hasta; i++) {
            String estacion = estaciones.get(i);
            estacionesDeshabilitadas.add(estacion);
            actualizarBotonEstacion(estacion);
        }

        actualizarAvisos();
        areaAvisos.setText(areaAvisos.getText() + "\n\nTramo deshabilitado en " + linea + ": " + estacionInicio + " - " + estacionFin);
    }

    private Grafo crearGrafoTemporalConFallas() {
        Grafo grafoTemporal = grafoOriginal.copiar();

        for (String estacion : estacionesDeshabilitadas) {
            grafoTemporal.eliminarEstacionFisica(estacion);
        }

        return grafoTemporal;
    }

    private void calcularMenorTiempo() {
        Grafo grafoTemporal = crearGrafoTemporalConFallas();
        Nodo origenOriginal = (Nodo) comboOrigen.getSelectedItem();
        Nodo destinoOriginal = (Nodo) comboDestino.getSelectedItem();

        Nodo origen = obtenerNodoTemporal(grafoTemporal, origenOriginal);
        Nodo destino = obtenerNodoTemporal(grafoTemporal, destinoOriginal);
        Ruta ruta = grafoTemporal.rutaMenorTiempo(origen, destino);

        mostrarRuta(ruta);
    }

    private void calcularMenosTransbordos() {
        Grafo grafoTemporal = crearGrafoTemporalConFallas();
        Nodo origenOriginal = (Nodo) comboOrigen.getSelectedItem();
        Nodo destinoOriginal = (Nodo) comboDestino.getSelectedItem();

        Nodo origen = obtenerNodoTemporal(grafoTemporal, origenOriginal);
        Nodo destino = obtenerNodoTemporal(grafoTemporal, destinoOriginal);
        Ruta ruta = grafoTemporal.rutaMenosTransbordos(origen, destino);

        mostrarRuta(ruta);
    }

    private Nodo obtenerNodoTemporal(Grafo grafoTemporal, Nodo nodoOriginal) {
        if (nodoOriginal == null) {
            return null;
        }

        return grafoTemporal.obtenerNodo(nodoOriginal.linea, nodoOriginal.estacion);
    }

    private void mostrarRuta(Ruta ruta) {
        if (!ruta.existe()) {
            areaResultado.setText("No existe ruta disponible con las estaciones o tramos deshabilitados.");
            return;
        }

        areaResultado.setText(formatearRuta(ruta));
    }

    private String formatearRuta(Ruta ruta) {
        StringBuilder sb = new StringBuilder();
        ArrayList<Nodo> nodosRuta = ruta.obtenerNodos();

        sb.append("Tiempo de viaje: ")
          .append(ruta.obtenerTiempoTotal())
          .append(" minutos\n");
        sb.append("Transbordos: ")
          .append(ruta.obtenerTransbordosTotal())
          .append("\n\n");
        sb.append("Recorrido\n");

        for (int i = 0; i < nodosRuta.size(); i++) {
            Nodo nodo = nodosRuta.get(i);
            sb.append(i + 1)
              .append(". ")
              .append(nodo.linea)
              .append(" - ")
              .append(nodo.estacion);

            if (i > 0) {
                Nodo anterior = nodosRuta.get(i - 1);

                if (!anterior.linea.equals(nodo.linea)) {
                    sb.append("  [transbordo desde ")
                      .append(anterior.linea)
                      .append("]");
                }
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    private void restablecerFallas() {
        estacionesDeshabilitadas.clear();
        limpiarSeleccionTramo();

        for (String estacion : botonesEstaciones.keySet()) {
            actualizarBotonEstacion(estacion);
        }

        areaResultado.setText("Seleccione origen y destino, luego calcule una ruta.");
        actualizarAvisos();
    }

    private void limpiarSeleccionTramo() {
        lineaInicioTramo = null;
        estacionInicioTramo = null;
    }

    private void actualizarBotonEstacion(String estacion) {
        JButton boton = botonesEstaciones.get(estacion);
        String linea = lineaPrincipalPorEstacion.get(estacion);

        if (boton == null) {
            return;
        }

        if (estacionesDeshabilitadas.contains(estacion)) {
            pintarBotonDeshabilitado(boton, linea, estacion);
        } else {
            pintarBotonActivo(boton, linea, estacion);
        }
    }

    private void pintarBotonActivo(JButton boton, String linea, String estacion) {
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBackground(colorLinea(linea));
        boton.setBorder(BorderFactory.createLineBorder(colorBordeEstacion(linea, estacion), bordeEstacion(linea, estacion)));
    }

    private void pintarBotonDeshabilitado(JButton boton, String linea, String estacion) {
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBackground(new Color(0, 0, 0, 0));
        boton.setBorder(BorderFactory.createLineBorder(colorLinea(linea), bordeEstacion(linea, estacion)));
    }

    private Color colorLinea(String linea) {
        return coloresLinea.getOrDefault(linea, Color.BLACK);
    }

    private boolean esTerminal(String linea, String estacion) {
        return estacionesTerminales.contains(linea + "|" + estacion);
    }

    private int bordeEstacion(String linea, String estacion) {
        return esTerminal(linea, estacion) ? 3 : 1;
    }

    private Color colorBordeEstacion(String linea, String estacion) {
        return esTerminal(linea, estacion) ? Color.BLACK : Color.WHITE;
    }

    private String textoTooltipEstacion(String linea, String estacion) {
        if (esTerminal(linea, estacion)) {
            return linea + " - " + estacion + " (terminal)";
        }

        return linea + " - " + estacion;
    }

    public static void main(String[] args) {
        configurarLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            try {
                new InterfazMetro().setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "No se pudo cargar el grafo. Revisa estaciones.txt, vias.txt y metro.png.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Swing usara el estilo por defecto si Nimbus no esta disponible.
        }
    }
}
