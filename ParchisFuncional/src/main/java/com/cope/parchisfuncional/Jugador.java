package com.mycompany.parchisfuncional.modelo;

import java.io.Serializable;

public class Jugador implements Serializable {
    private String nombre;
    private ColorFicha color;
    private int partidasGanadas;

    public Jugador() {
    }

    public Jugador(String nombre, ColorFicha color) {
        this.nombre = nombre;
        this.color = color;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public ColorFicha getColor() {
        return color;
    }

    public void setColor(ColorFicha color) {
        this.color = color;
    }

    public int getPartidasGanadas() {
        return partidasGanadas;
    }

    public void setPartidasGanadas(int partidasGanadas) {
        this.partidasGanadas = partidasGanadas;
    }
}
