package modelo;

import java.io.Serializable;


public class Casilla implements Serializable {
    private static final long serialVersionUID = 1L;

    private int fila;
    private int columna;
    private boolean mina;
    private boolean descubierta;
    private boolean marcada;
    private int minasAlrededor;

    public Casilla(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.mina = false;
        this.descubierta = false;
        this.marcada = false;
        this.minasAlrededor = 0;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public boolean tieneMina() {
        return mina;
    }

    public void setMina(boolean mina) {
        this.mina = mina;
    }

    public boolean isDescubierta() {
        return descubierta;
    }

    public void setDescubierta(boolean descubierta) {
        this.descubierta = descubierta;
    }

    public boolean isMarcada() {
        return marcada;
    }

    public void setMarcada(boolean marcada) {
        this.marcada = marcada;
    }

    public int getMinasAlrededor() {
        return minasAlrededor;
    }

    // Evitar asignar numeros negativos minas
    public void setMinasAlrededor(int minasAlrededor) {
        if (minasAlrededor < 0) {
            throw new IllegalArgumentException("El numero de minas alrededor no puede ser negativo.");
        }
        this.minasAlrededor = minasAlrededor;
    }
}