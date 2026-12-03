package controlador;

import java.io.IOException;

import excepciones.CasillaYaDescubiertaException;
import modelo.Casilla;
import modelo.Tablero;
import vista.ConsolaVista;

/**
 * Coordina el flujo de la partida en consola conectando el modelo (Tablero)
 * y la vista (ConsolaVista), y gestiona los comandos y excepciones del juego.
 */
public class JuegoController {
    private Tablero tablero;
    private ConsolaVista vista;

    public JuegoController(Tablero tablero, ConsolaVista vista) {
        this.tablero = tablero;
        this.vista = vista;
    }

    // Bucle principal de la partida hasta salir, perder o ganar
    public void iniciarJuego() {
        boolean juegoTerminado = false;
        vista.mostrarInicio();

        while (!juegoTerminado) {
            vista.mostrarTablero(tablero, false);
            String entrada = vista.pedirJugada();

            if (entrada.equals("S")) {
                vista.mostrarMensaje("Saliste de la partida.");
                break;
            }

            if (entrada.equals("G")) {
                try {
                    tablero.guardarEnArchivo("partida_guardada.txt");
                    vista.mostrarMensaje("Partida guardada en partida_guardada.txt");
                } catch (IOException e) {
                    vista.mostrarMensaje("Error al guardar la partida: " + e.getMessage());
                }
                continue;
            }

            if (entrada.equals("C")) {
                try {
                    tablero.cargarDesdeArchivo("partida_guardada.txt");
                    vista.mostrarMensaje("Partida cargada correctamente.");
                } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    vista.mostrarMensaje("No se pudo cargar la partida: " + e.getMessage());
                }
                continue;
            }

            boolean esMarcar = false;
            String coordTexto = entrada;

            // Permite marcar o desmarcar una casilla sospechosa antes de descubrirla
            if (entrada.startsWith("M ")) {
                esMarcar = true;
                coordTexto = entrada.substring(2).trim();
            }

            int[] coords = parsearCoordenada(coordTexto);
            if (coords == null) {
                vista.mostrarMensaje("Coordenada invalida. Usa algo como A5 (letras A-J y numeros 0-9).");
                continue;
            }

            int fila = coords[0];
            int col = coords[1];

            try {
                if (esMarcar) {
                    Casilla casilla = tablero.getCasilla(fila, col);
                    if (casilla.isDescubierta()) {
                        vista.mostrarMensaje("No puedes marcar una casilla ya descubierta.");
                    } else {
                        casilla.setMarcada(!casilla.isMarcada());
                    }
                    continue;
                }

                boolean pisoMina = tablero.descubrirCasilla(fila, col);
                if (pisoMina) {
                    vista.mostrarTablero(tablero, true);
                    vista.mostrarMensaje("\nBOOM! Pisaste una mina. Fin del juego.");
                    juegoTerminado = true;
                } else if (tablero.ganoPartida()) {
                    vista.mostrarTablero(tablero, true);
                    vista.mostrarMensaje("\nFelicidades, despejaste todas las casillas seguras y ganaste!");
                    juegoTerminado = true;
                }
            } catch (CasillaYaDescubiertaException e) {
                vista.mostrarMensaje("Aviso: " + e.getMessage());
            } catch (ArrayIndexOutOfBoundsException e) {
                vista.mostrarMensaje("Coordenada fuera de los limites del tablero.");
            }
        }

        vista.cerrar();
    }

    // Convierte coordenadas tipo "A5" o "J9" en indices [fila, columna]
    private int[] parsearCoordenada(String texto) {
        if (texto == null || texto.length() < 2 || texto.length() > 3) {
            return null;
        }
        char letraFila = texto.charAt(0);
        int fila = letraFila - 'A';
        if (fila < 0 || fila >= Tablero.FILAS) {
            return null;
        }

        try {
            int col = Integer.parseInt(texto.substring(1));
            if (col < 0 || col >= Tablero.COLUMNAS) {
                return null;
            }
            return new int[]{fila, col};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}