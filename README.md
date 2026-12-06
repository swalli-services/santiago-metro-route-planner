# Santiago Metro Route Planner

![Running Swing map interface](docs/screenshots/map.png)

A Java graph application that finds routes through a static model of Santiago's Metro. Supports console interaction and a Swing map with zoom and simulated station/track failures.

**Status:** working educational application. The bundled network and travel times are static examples, not live transit information.

## Algorithms

Stations on different lines are separate vertices, even when their names match. The loader builds adjacency lists and transfer edges. Priority-queue searches minimize travel time or compare transfer count first and travel time second. Model classes separate nodes, edges and route results from CLI and Swing presentation.

## Compile and run on Windows

Requires JDK 8+; validated with JDK 21. No external libraries are needed.

```powershell
cd fuente
New-Item -ItemType Directory -Path bin -Force
javac -encoding UTF-8 -d bin src/*.java
Copy-Item src/*.txt bin
Copy-Item src/metro.png bin
cd bin
java Main
# Or open the graphical interface:
java InterfazMetro
```

Run from `fuente/bin` because resource loading uses the current directory. The supplied Makefile contains Windows command syntax; it is not a portable Unix Makefile.

## Example and verification

The supplied data returned 10 minutes and zero transfers from L1 BAQUEDANO to L1 LOS HEROES, and 10 minutes/one transfer from L1 BAQUEDANO to L5 PLAZA DE ARMAS with the transfer-first search. These are deterministic dataset results, not real-time estimates.

`fuente/src/` contains six Java classes, station/connection/position text files and the map image. Future work: portable resource loading, automated algorithm regression tests and documented map asset provenance. Existing coauthor credits are retained; no new license is granted for the map or source.

Authors credited in the original repository: Matías Nahuelanca and Sebastián Pérez.

[Spanish guide](README.es.md)
