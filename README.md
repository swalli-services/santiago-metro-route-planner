# Rutas Metro Santiago

Aplicacion en Java para modelar la red del Metro de Santiago como un grafo y calcular rutas entre estaciones. El proyecto permite buscar recorridos por menor tiempo de viaje o por menor cantidad de transbordos, tanto desde consola como desde una interfaz grafica hecha con Swing.

## Que hace

- Carga estaciones, conexiones, tiempos de viaje y posiciones desde archivos de texto.
- Representa cada estacion de una linea como un nodo del grafo; por ejemplo, `L1 - BAQUEDANO` y `L5 - BAQUEDANO` son nodos distintos.
- Genera automaticamente transbordos entre estaciones con el mismo nombre y distinta linea.
- Calcula rutas optimas usando una cola de prioridad.
- Permite elegir entre dos criterios de busqueda:
  - Menor tiempo total de viaje.
  - Menor cantidad de transbordos, usando el tiempo como desempate.
- Incluye una interfaz grafica con mapa, seleccion de origen/destino, zoom y simulacion de fallas en estaciones o tramos.

## Conocimientos aplicados

- Teoria de grafos: nodos, aristas, pesos, lista de adyacencia y rutas optimas.
- Algoritmos de busqueda de caminos minimos con prioridad, basado en Dijkstra.
- Programacion orientada a objetos en Java.
- Estructuras de datos de Java: `HashMap`, `HashSet`, `ArrayList`, `TreeSet` y `PriorityQueue`.
- Lectura y procesamiento de archivos `.txt`.
- Manejo de recursos para ejecucion: imagenes y archivos de datos.
- Desarrollo de interfaz grafica con Swing y AWT.
- Automatizacion de compilacion y ejecucion con Makefile.

## Estructura del proyecto

```text
.
|-- README.md
|-- .gitignore
|-- fuente/
|   |-- Makefile
|   |-- README.md
|   `-- src/
|       |-- Main.java
|       |-- InterfazMetro.java
|       |-- Grafo.java
|       |-- Nodo.java
|       |-- Arista.java
|       |-- Ruta.java
|       |-- estaciones.txt
|       |-- vias.txt
|       |-- posiciones.txt
|       `-- metro.png
`-- informe/
    |-- defensa_proyecto.tex
    `-- MatiasNahuelanca_SebastianPerez_P1.pdf
```

La carpeta `fuente/bin/` se genera al compilar y no deberia subirse al repositorio.

## Datos usados

- `estaciones.txt`: contiene 143 registros de estaciones por linea.
- `vias.txt`: contiene 153 conexiones entre estaciones y sus tiempos estimados.
- `posiciones.txt`: contiene 126 coordenadas para ubicar estaciones en el mapa de la interfaz grafica.
- `metro.png`: imagen usada como fondo del mapa.

Los archivos aceptan campos separados por coma o punto y coma, segun el caso. Las estaciones se normalizan internamente a mayusculas para facilitar la busqueda.

## Requisitos

- Java JDK 8 o superior.
- `make` para usar el Makefile incluido.

No se utilizan librerias externas.

## Como ejecutar

Todos los comandos se ejecutan desde la carpeta `fuente`.

```bash
cd fuente
make compile
```

Ejecutar version por consola:

```bash
make run
```

Ejecutar interfaz grafica:

```bash
make run-gui
```

Limpiar archivos generados:

```bash
make clean
```

## Ejecucion manual sin Makefile

Desde la carpeta `fuente`:

```bash
mkdir bin
javac -encoding UTF-8 -d bin src/*.java
copy src\estaciones.txt bin\estaciones.txt
copy src\vias.txt bin\vias.txt
copy src\posiciones.txt bin\posiciones.txt
copy src\metro.png bin\metro.png
cd bin
java Main
```

Para abrir la interfaz grafica manualmente:

```bash
java InterfazMetro
```

## Autores

- Matias Nahuelanca
- Sebastian Perez
