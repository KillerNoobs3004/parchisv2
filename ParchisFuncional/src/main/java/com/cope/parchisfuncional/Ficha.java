package com.mycompany.parchisfuncional.modelo;

import java.io.Serializable;

public class Ficha implements Serializable {
    public final ColorFicha color;
    public final int id;
    /** -1 = en casa, 0..67 = pista principal, 100..106 = pasillo final, 107 = meta. */
    public int posicion = -1;
    public int pasosRecorridos = 0;

    public Ficha(ColorFicha color, int id) {
        this.color = color;
        this.id = id;
    }

    public boolean enCasa() {
        return posicion < 0;
    }

    public boolean enPista() {
        return posicion >= 0 && posicion <= 67;
    }

    public boolean enPasillo() {
        return posicion >= ReglasParchis.PASILLO_INICIO && posicion <= ReglasParchis.PASILLO_FIN;
    }

    public boolean enMeta() {
        return posicion >= ReglasParchis.META_POSICION;
    }

    public int getCasillaSalida() {
        return color.casillaSalida;
    }

    public int getCasillaEntradaPasillo() {
        return color.casillaEntradaPasillo;
    }
}