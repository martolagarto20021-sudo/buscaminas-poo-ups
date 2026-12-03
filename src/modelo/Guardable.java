package modelo;

import java.io.IOException;

public interface Guardable {
    void guardarEnArchivo(String rutaArchivo) throws IOException;
    void cargarDesdeArchivo(String rutaArchivo) throws IOException;
}