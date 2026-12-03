package controlador;

import modelo.Tablero;
import vista.ConsolaVista;

/**
 * Punto de entrada de juegoi en consola.
 */
public class Main {

    public static void main(String[] args) {
        Tablero tablero = new Tablero();
        ConsolaVista vista = new ConsolaVista();
        JuegoController controller = new JuegoController(tablero, vista);
        controller.iniciarJuego();
    }
}