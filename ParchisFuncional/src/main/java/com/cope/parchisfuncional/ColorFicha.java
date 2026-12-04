package com.mycompany.parchisfuncional.modelo;

import java.awt.Color;

public enum ColorFicha {
    ROJO(new Color(220, 38, 38), new Color(255, 255, 255), 38, 33),      // Casilla 39 en mapa -> entra a pasillo tras 34 (idx 33)
    VERDE(new Color(22, 163, 74), new Color(255, 255, 255), 55, 50),     // Casilla 56 en mapa -> entra a pasillo tras 51 (idx 50)
    AMARILLO(new Color(234, 179, 8), new Color(20, 24, 31), 4, 67),     // Casilla 5 en mapa  -> entra a pasillo tras 68 (idx 67)
    AZUL(new Color(37, 99, 235), new Color(255, 255, 255), 21, 16);      // Casilla 22 en mapa -> entra a pasillo tras 17 (idx 16)

    public final Color colorSwing;
    public final Color colorTextoContraste;
    /** Índice 0..67 de la casilla de salida (equivale a casilla - 1 en el mapa 1..68). */
    public final int casillaSalida;
    /** Índice 0..67 de la última casilla en pista antes de entrar al pasillo (100..106). */
    public final int casillaEntradaPasillo;

    ColorFicha(Color colorSwing, Color colorTextoContraste, int casillaSalida, int casillaEntradaPasillo) {
        this.colorSwing = colorSwing;
        this.colorTextoContraste = colorTextoContraste;
        this.casillaSalida = casillaSalida;
        this.casillaEntradaPasillo = casillaEntradaPasillo;
    }

    public static ColorFicha desdeNombreSeguro(String nombre, ColorFicha fallback) {
        if (nombre == null || nombre.isBlank()) {
            return fallback;
        }
        try {
            return ColorFicha.valueOf(nombre.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }
}