JAVAC = javac
JAVA = java
BIN_DIR = bin
SRC_DIR = src
SOURCES = $(wildcard $(SRC_DIR)/*.java)
RESOURCES = estaciones.txt vias.txt posiciones.txt metro.png

.PHONY: all compile run run-gui clean

all: compile

compile:
	@if not exist "$(BIN_DIR)" mkdir "$(BIN_DIR)"
	$(JAVAC) -encoding UTF-8 -d "$(BIN_DIR)" $(SOURCES)
	@for %%F in ($(RESOURCES)) do copy /Y "$(SRC_DIR)\%%F" "$(BIN_DIR)\%%F" > nul

run: compile
	@cd "$(BIN_DIR)" && $(JAVA) Main

run-gui: compile
	@cd "$(BIN_DIR)" && $(JAVA) InterfazMetro

clean:
	@if exist "$(BIN_DIR)" rmdir /s /q "$(BIN_DIR)"
