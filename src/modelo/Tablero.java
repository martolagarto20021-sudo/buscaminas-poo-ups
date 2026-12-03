package modelo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

import excepciones.CasillaYaDescubiertaException;

/**
 * Representa el tablero de 10x10 con 10 minas, maneja la logica de descubrimiento,
 * expansion recursiva, condicion de victoria y guardado/carga en archivo.
 */
public class Tablero implements Guardable {
    public static final int FILAS = 10;
    public static final int COLUMNAS = 10;
    public static final int CANTIDAD_MINAS = 10;

    private Casilla[][] grid;
    private Random random;

    public Tablero() {
        this.grid = new Casilla[FILAS][COLUMNAS];
        this.random = new Random();
        inicializarTablero();
        colocarMinas();
        calcularMinasAlrededor();
    }

    private void inicializarTablero() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                grid[i][j] = new Casilla(i, j);
            }
        }
    }

    private void colocarMinas() {
        int colocadas = 0;
        while (colocadas < CANTIDAD_MINAS) {
            int f = random.nextInt(FILAS);
            int c = random.nextInt(COLUMNAS);
            if (!grid[f][c].tieneMina()) {
                grid[f][c].setMina(true);
                colocadas++;
            }
        }
    }

    private void calcularMinasAlrededor() {
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (!grid[i][j].tieneMina()) {
                    grid[i][j].setMinasAlrededor(contarVecinasConMina(i, j));
                }
            }
        }
    }

    // Cuenta las minas en las 8 casillas adyacentes (incluyendo diagonales)
    private int contarVecinasConMina(int fila, int col) {
        int total = 0;
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (df == 0 && dc == 0) {
                    continue;
                }
                int nf = fila + df;
                int nc = col + dc;
                if (esCoordenadaValida(nf, nc) && grid[nf][nc].tieneMina()) {
                    total++;
                }
            }
        }
        return total;
    }

    public boolean esCoordenadaValida(int fila, int col) {
        return fila >= 0 && fila < FILAS && col >= 0 && col < COLUMNAS;
    }

    public Casilla getCasilla(int fila, int col) {
        if (!esCoordenadaValida(fila, col)) {
            throw new ArrayIndexOutOfBoundsException("Coordenada fuera de rango: (" + fila + ", " + col + ")");
        }
        return grid[fila][col];
    }

    // Devuelve true si piso una mina, false si es segura
    public boolean descubrirCasilla(int fila, int col) throws CasillaYaDescubiertaException {
        if (!esCoordenadaValida(fila, col)) {
            throw new ArrayIndexOutOfBoundsException("Coordenada fuera de rango: (" + fila + ", " + col + ")");
        }

        Casilla actual = grid[fila][col];
        if (actual.isDescubierta()) {
            throw new CasillaYaDescubiertaException("Esa casilla ya esta descubierta.");
        }
        if (actual.isMarcada()) {
            return false;
        }

        actual.setDescubierta(true);

        if (actual.tieneMina()) {
            return true;
        }

        if (actual.getMinasAlrededor() == 0) {
            expandirVecinas(fila, col);
        }

        return false;
    }

    // Revela en cadena casillas vacias sin minas alrededor hasta llegar a bordes numerados
    private void expandirVecinas(int fila, int col) {
        for (int df = -1; df <= 1; df++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (df == 0 && dc == 0) {
                    continue;
                }
                int nf = fila + df;
                int nc = col + dc;
                if (!esCoordenadaValida(nf, nc)) {
                    continue;
                }
                Casilla vecina = grid[nf][nc];
                if (vecina.isDescubierta() || vecina.isMarcada() || vecina.tieneMina()) {
                    continue;
                }
                vecina.setDescubierta(true);
                if (vecina.getMinasAlrededor() == 0) {
                    expandirVecinas(nf, nc);
                }
            }
        }
    }

    public boolean ganoPartida() {
        int segurasDescubiertas = 0;
        for (int i = 0; i < FILAS; i++) {
            for (int j = 0; j < COLUMNAS; j++) {
                if (!grid[i][j].tieneMina() && grid[i][j].isDescubierta()) {
                    segurasDescubiertas++;
                }
            }
        }
        int totalSeguras = (FILAS * COLUMNAS) - CANTIDAD_MINAS;
        return segurasDescubiertas == totalSeguras;
    }

    @Override
    public void guardarEnArchivo(String rutaArchivo) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(rutaArchivo))) {
            writer.write(FILAS + ";" + COLUMNAS);
            writer.newLine();
            for (int i = 0; i < FILAS; i++) {
                for (int j = 0; j < COLUMNAS; j++) {
                    Casilla c = grid[i][j];
                    writer.write(
                        c.getFila() + ";" +
                        c.getColumna() + ";" +
                        c.tieneMina() + ";" +
                        c.isDescubierta() + ";" +
                        c.isMarcada() + ";" +
                        c.getMinasAlrededor()
                    );
                    writer.newLine();
                }
            }
        }
    }

    @Override
    public void cargarDesdeArchivo(String rutaArchivo) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(rutaArchivo))) {
            String primeraLinea = reader.readLine();
            if (primeraLinea == null) {
                throw new IOException("Archivo vacio.");
            }
            String[] dims = primeraLinea.split(";");
            int filasLeidas = Integer.parseInt(dims[0].trim());
            int colsLeidas = Integer.parseInt(dims[1].trim());
            if (filasLeidas != FILAS || colsLeidas != COLUMNAS) {
                throw new IOException("Dimensiones incompatibles en el archivo.");
            }

            Casilla[][] nuevoGrid = new Casilla[FILAS][COLUMNAS];
            for (int i = 0; i < FILAS; i++) {
                for (int j = 0; j < COLUMNAS; j++) {
                    String linea = reader.readLine();
                    if (linea == null) {
                        throw new IOException("Archivo incompleto.");
                    }
                    String[] partes = linea.split(";");
                    int f = Integer.parseInt(partes[0].trim());
                    int cCol = Integer.parseInt(partes[1].trim());
                    boolean mina = Boolean.parseBoolean(partes[2].trim());
                    boolean descubierta = Boolean.parseBoolean(partes[3].trim());
                    boolean marcada = Boolean.parseBoolean(partes[4].trim());
                    int minasCerca = Integer.parseInt(partes[5].trim());

                    Casilla casilla = new Casilla(f, cCol);
                    casilla.setMina(mina);
                    casilla.setDescubierta(descubierta);
                    casilla.setMarcada(marcada);
                    casilla.setMinasAlrededor(minasCerca);
                    nuevoGrid[i][j] = casilla;
                }
            }
            this.grid = nuevoGrid;
        }
    }
}