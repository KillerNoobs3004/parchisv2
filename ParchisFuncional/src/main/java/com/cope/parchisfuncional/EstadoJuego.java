package com.mycompany.parchisfuncional.modelo;

import java.io.Serializable;
import java.util.*;

public class EstadoJuego implements Serializable {
    public final List<ColorFicha> jugadores = new ArrayList<>();
    public final Map<ColorFicha, List<Ficha>> fichasPorColor = new EnumMap<>(ColorFicha.class);

    public int turnoIndex = 0;
    public int ultimoDado = 0;
    public int seisConsecutivos = 0;
    public int pasosExtraPendientes = 0;
    public Ficha ultimaFichaMovida = null;
    public boolean esperandoMovimiento = false;
    public ColorFicha ganador = null;
    public String mensaje = "Listo para comenzar";

    // Campos adicionales para CU-01..CU-05 y estadísticas
    public String nombreJugadorLocal = "Jugador";
    public String nombreSala = "Local";
    public String modoJuego = "LOCAL";
    public int capturasRealizadas = 0;
    public boolean partidaAbandonada = false;
    public boolean estadisticasRegistradas = false;

    public EstadoJuego(List<ColorFicha> activos) {
        jugadores.addAll(activos);
        for (ColorFicha c : activos) {
            List<Ficha> lista = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                lista.add(new Ficha(c, i));
            }
            fichasPorColor.put(c, lista);
        }
        if (!jugadores.isEmpty()) {
            mensaje = "Turno de " + jugadores.get(0).name();
        }
    }

    public ColorFicha getJugadorActual() {
        return jugadores.get(Math.floorMod(turnoIndex, jugadores.size()));
    }

    public void siguienteTurno() {
        turnoIndex = (turnoIndex + 1) % jugadores.size();
        seisConsecutivos = 0;
        pasosExtraPendientes = 0;
        esperandoMovimiento = false;
        mensaje = "Turno de " + getJugadorActual().name();
    }
}