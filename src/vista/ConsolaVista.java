package vista;

import java.util.Scanner;

import modelo.Casilla;
import modelo.Tablero;

/**
 * Vista de consola encargada de mostrar el tablero, recibir comandos del usuario
 * y presentar mensajes sin mezclar reglas del juego.
 */
public class ConsolaVista {
    private Scanner scanner;

    public ConsolaVista() {
        this.scanner = new Scanner(System.in);
    }

    public void mostrarInicio() {
        System.out.println("BUSCAMINAS");
        System.out.println("Comandos: 'A5' descubrir, 'M A5' marcar, 'G' guardar, 'C' cargar, 'S' salir.");
    }

    public String pedirJugada() {
        System.out.print("\nIngresa tu jugada: ");
        return scanner.nextLine().trim().toUpperCase();
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    // Dibuja el tablero actualizado: '#' cubierto, 'P' marcado, '*' mina y numero de minas vecinas
    public void mostrarTablero(Tablero tablero, boolean revelarMinas) {
        System.out.println("\n    0 1 2 3 4 5 6 7 8 9");
        System.out.println("   ---------------------");
        for (int i = 0; i < Tablero.FILAS; i++) {
            char filaLetra = (char) ('A' + i);
            System.out.print(filaLetra + " | ");
            for (int j = 0; j < Tablero.COLUMNAS; j++) {
                Casilla c = tablero.getCasilla(i, j);
                if (revelarMinas && c.tieneMina()) {
                    System.out.print("* ");
                } else if (c.isMarcada()) {
                    System.out.print("P ");
                } else if (!c.isDescubierta()) {
                    System.out.print("# ");
                } else if (c.tieneMina()) {
                    System.out.print("* ");
                } else {
                    System.out.print(c.getMinasAlrededor() + " ");
                }
            }
            System.out.println();
        }
    }

    public void cerrar() {
        scanner.close();
    }
}