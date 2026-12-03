package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import excepciones.CasillaYaDescubiertaException;
import modelo.Casilla;
import modelo.Tablero;

class TableroTest {

    private Tablero tablero;
    private final String archivoPrueba = "test_partida.txt";

    @BeforeEach
    void setUp() {
        tablero = new Tablero();
    }

    @AfterEach
    void limpiarArchivo() {
        File archivo = new File(archivoPrueba);
        if (archivo.exists()) {
            archivo.delete();
        }
    }

    @Test
    void tableroTieneDimensionesYMinasCorrectas() {
        int totalMinas = 0;
        for (int i = 0; i < Tablero.FILAS; i++) {
            for (int j = 0; j < Tablero.COLUMNAS; j++) {
                if (tablero.getCasilla(i, j).tieneMina()) {
                    totalMinas++;
                }
            }
        }
        assertEquals(10, Tablero.FILAS);
        assertEquals(10, Tablero.COLUMNAS);
        assertEquals(10, totalMinas);
    }

    @Test
    void lanzarExcepcionSiCasillaYaEstaDescubierta() throws CasillaYaDescubiertaException {
        int filaSegura = -1;
        int colSegura = -1;

        for (int i = 0; i < Tablero.FILAS; i++) {
            for (int j = 0; j < Tablero.COLUMNAS; j++) {
                if (!tablero.getCasilla(i, j).tieneMina()) {
                    filaSegura = i;
                    colSegura = j;
                    break;
                }
            }
            if (filaSegura != -1) {
                break;
            }
        }

        final int f = filaSegura;
        final int c = colSegura;

        tablero.descubrirCasilla(f, c);
        assertThrows(CasillaYaDescubiertaException.class, () -> tablero.descubrirCasilla(f, c));
    }

    @Test
    void descubrirMinaRetornaTrue() throws CasillaYaDescubiertaException {
        for (int i = 0; i < Tablero.FILAS; i++) {
            for (int j = 0; j < Tablero.COLUMNAS; j++) {
                if (tablero.getCasilla(i, j).tieneMina()) {
                    assertTrue(tablero.descubrirCasilla(i, j));
                    return;
                }
            }
        }
    }

    @Test
    void guardarYCargarMantieneEstadoDelTablero() throws IOException, CasillaYaDescubiertaException {
        for (int i = 0; i < Tablero.FILAS; i++) {
            for (int j = 0; j < Tablero.COLUMNAS; j++) {
                if (!tablero.getCasilla(i, j).tieneMina()) {
                    tablero.descubrirCasilla(i, j);
                    tablero.guardarEnArchivo(archivoPrueba);

                    Tablero cargado = new Tablero();
                    cargado.cargarDesdeArchivo(archivoPrueba);

                    Casilla original = tablero.getCasilla(i, j);
                    Casilla restaurada = cargado.getCasilla(i, j);

                    assertEquals(original.isDescubierta(), restaurada.isDescubierta());
                    assertEquals(original.tieneMina(), restaurada.tieneMina());
                    assertEquals(original.getMinasAlrededor(), restaurada.getMinasAlrededor());
                    return;
                }
            }
        }
    }
}