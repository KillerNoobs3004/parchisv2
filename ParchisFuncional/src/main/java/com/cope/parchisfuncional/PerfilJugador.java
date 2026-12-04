package com.mycompany.parchisfuncional.persistencia;

import java.io.Serializable;

public class PerfilJugador implements Serializable {
    private int id;
    private String nombre;
    private int partidasJugadas;
    private int partidasGanadas;
    private int fichasCapturadas;

    public PerfilJugador() {
    }

    public PerfilJugador(int id, String nombre, int partidasJugadas, int partidasGanadas, int fichasCapturadas) {
        this.id = id;
        this.nombre = nombre;
        this.partidasJugadas = partidasJugadas;
        this.partidasGanadas = partidasGanadas;
        this.fichasCapturadas = fichasCapturadas;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public void setPartidasJugadas(int partidasJugadas) {
        this.partidasJugadas = partidasJugadas;
    }

    public int getPartidasGanadas() {
        return partidasGanadas;
    }

    public void setPartidasGanadas(int partidasGanadas) {
        this.partidasGanadas = partidasGanadas;
    }

    public int getFichasCapturadas() {
        return fichasCapturadas;
    }

    public void setFichasCapturadas(int fichasCapturadas) {
        this.fichasCapturadas = fichasCapturadas;
    }
}
