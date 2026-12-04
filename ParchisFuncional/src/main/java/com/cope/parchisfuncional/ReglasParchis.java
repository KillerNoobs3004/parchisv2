package com.mycompany.parchisfuncional.modelo;

import java.util.*;

public final class ReglasParchis {

    public static final int META_POSICION = 107;
    public static final int PASILLO_INICIO = 100;
    public static final int PASILLO_FIN = 106;

    private ReglasParchis() {
    }

    /**
     * Casillas seguras en índice 0..67 (corresponden a 5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63, 68 en 1..68).
     */
    public static boolean esSeguro(int casilla) {
        if (casilla < 0 || casilla > 67) return false;
        int mod = Math.floorMod(casilla - 4, 17);
        return mod == 0 || mod == 7 || mod == 12;
    }

    public static List<Ficha> obtenerFichasValidas(EstadoJuego estado, int pasos) {
        if (estado == null || estado.ganador != null || estado.partidaAbandonada || pasos <= 0) {
            return Collections.emptyList();
        }
        ColorFicha actual = estado.getJugadorActual();
        List<Ficha> propias = estado.fichasPorColor.get(actual);
        if (propias == null) {
            return Collections.emptyList();
        }

        List<Ficha> validas = new ArrayList<>();
        for (Ficha f : propias) {
            if (esMovimientoValido(estado, f, pasos)) {
                validas.add(f);
            }
        }
        return validas;
    }

    public static boolean esMovimientoValido(EstadoJuego estado, Ficha f, int pasos) {
        if (estado == null || f == null || f.color != estado.getJugadorActual() || f.enMeta() || pasos <= 0) {
            return false;
        }

        if (f.enCasa()) {
            if (pasos != 5) {
                return false;
            }
            int salida = f.getCasillaSalida();
            return contarFichasEnPista(estado, f.color, salida) < 2 && !hayBarreraEnPista(estado, salida);
        }

        return simularDestino(estado, f, pasos) != null;
    }

    /**
     * Simula el avance de una ficha que NO está en casa.
     * Retorna null si se pasa de la meta (107) o si encuentra una barrera (2 fichas del mismo color) en el trayecto.
     */
    public static Integer simularDestino(EstadoJuego estado, Ficha f, int pasos) {
        if (f.enCasa() || f.enMeta() || pasos <= 0) {
            return null;
        }

        int pos = f.posicion;
        int giro = f.getCasillaEntradaPasillo();
        int restantes = pasos;

        while (restantes > 0) {
            if (pos >= PASILLO_INICIO && pos <= PASILLO_FIN) {
                if (pos == PASILLO_FIN) {
                    if (restantes == 1) {
                        return META_POSICION;
                    }
                    return null;
                }
                pos++;
                restantes--;
            } else {
                if (pos == giro) {
                    pos = PASILLO_INICIO;
                    restantes--;
                } else {
                    pos = (pos + 1) % 68;
                    restantes--;
                    if (estado != null && hayBarreraEnPista(estado, pos)) {
                        return null;
                    }
                }
            }
        }

        return pos;
    }

    public static boolean hayBarreraEnPista(EstadoJuego estado, int casillaPista) {
        if (estado == null || casillaPista < 0 || casillaPista > 67) return false;
        for (ColorFicha color : estado.jugadores) {
            if (contarFichasEnPista(estado, color, casillaPista) >= 2) {
                return true;
            }
        }
        return false;
    }

    public static Ficha buscarRivalCapturable(EstadoJuego estado, Ficha movida) {
        if (estado == null || movida == null || movida.enCasa() || movida.enPasillo() || movida.enMeta()) {
            return null;
        }
        if (esSeguro(movida.posicion)) {
            return null;
        }
        for (Map.Entry<ColorFicha, List<Ficha>> entry : estado.fichasPorColor.entrySet()) {
            if (entry.getKey() == movida.color) continue;
            for (Ficha rival : entry.getValue()) {
                if (!rival.enCasa() && !rival.enPasillo() && !rival.enMeta() && rival.posicion == movida.posicion) {
                    return rival;
                }
            }
        }
        return null;
    }

    public static void verificarVictoria(EstadoJuego estado, ColorFicha color) {
        if (estado == null || color == null) return;
        List<Ficha> fichas = estado.fichasPorColor.get(color);
        if (fichas == null || fichas.isEmpty()) return;

        for (Ficha f : fichas) {
            if (!f.enMeta()) {
                return;
            }
        }
        estado.ganador = color;
        estado.esperandoMovimiento = false;
        estado.pasosExtraPendientes = 0;
        estado.mensaje = "¡" + color.name() + " HA GANADO LA PARTIDA!";
    }

    public static int contarFichasEnPista(EstadoJuego estado, ColorFicha color, int posicionPista) {
        List<Ficha> fichas = estado.fichasPorColor.get(color);
        if (fichas == null) return 0;
        int count = 0;
        for (Ficha f : fichas) {
            if (!f.enCasa() && !f.enMeta() && !f.enPasillo() && f.posicion == posicionPista) {
                count++;
            }
        }
        return count;
    }
}