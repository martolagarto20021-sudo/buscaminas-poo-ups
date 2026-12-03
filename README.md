# Buscaminas en consola - POO

Proyecto final de Programacion Orientada a Objetos (UPS): juego de Buscaminas en consola hecho en Java usando patron MVC, manejo de excepciones, guardado/carga en archivo y pruebas con JUnit 5.

## Que hace el juego
- Tablero de 10x10 con 10 minas ubicadas al azar.
- Calcula cuantas minas hay alrededor de cada casilla (incluyendo diagonales).
- Si se descubre una casilla con 0 minas alrededor, se abren solas las vecinas vacias hasta llegar a numeros.
- Permite marcar casillas como posibles minas (`P`), guardar la partida (`partida_guardada.txt`) y cargarla despues.
- Termina si se pisa una mina o si se descubre todas las casillas seguras.

## Estructura del proyecto
- `src/modelo`: `Casilla`, `Tablero` y la interfaz `Guardable`.
- `src/vista`: `ConsolaVista`.
- `src/controlador`: `JuegoController` y `Main`.
- `src/excepciones`: `CasillaYaDescubiertaException`.
- `src/test`: `TableroTest` (pruebas unitarias con JUnit 5).

## Instalacion y ejecucion

### En Eclipse
1. Clonar o descargar el repositorio y abrir el proyecto en Eclipse.
2. Ejecuta `src/controlador/Main.java` como Java Application.
3. Para correr las pruebas, hacer clic derecho en `src/test/TableroTest.java` -> Run As -> JUnit Test.

### En consola
1. Desde la carpeta del proyecto, compila:
   ```bash
   javac -d bin src/excepciones/*.java src/modelo/*.java src/vista/*.java src/controlador/*.java
