package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.ColorFicha;
import java.awt.geom.Point2D;
import java.util.*;

public final class MapaCasillasTablero {

    // 16 posiciones iniciales: 4 por cada color (índices 0..3)
    private static final Map<ColorFicha, List<Point2D.Double>> CASAS_16 = new EnumMap<>(ColorFicha.class);

    // 68 casillas numeradas del recorrido exterior (1..68)
    private static final Map<Integer, Point2D.Double> CASILLAS_1_A_68 = new HashMap<>();

    // Pasillos de color hacia el centro: 7 casillas por color (índice 0..6)
    private static final Map<ColorFicha, List<Point2D.Double>> PASILLOS_CENTRO = new EnumMap<>(ColorFicha.class);

    // 4 posiciones finales en el centro (69..72)
    private static final Map<Integer, Point2D.Double> CENTRO_69_A_72 = new HashMap<>();

    static {
        inicializar16Casas();
        inicializar68Casillas();
        inicializarPasillosCentro();
        inicializar4Centro();
    }

    private MapaCasillasTablero() {
    }

    private static void inicializar16Casas() {
        CASAS_16.put(ColorFicha.ROJO, Arrays.asList(
                new Point2D.Double(0.115, 0.105),
                new Point2D.Double(0.205, 0.105),
                new Point2D.Double(0.115, 0.185),
                new Point2D.Double(0.205, 0.185)
        ));

        CASAS_16.put(ColorFicha.VERDE, Arrays.asList(
                new Point2D.Double(0.115, 0.815),
                new Point2D.Double(0.205, 0.815),
                new Point2D.Double(0.115, 0.895),
                new Point2D.Double(0.205, 0.895)
        ));

        CASAS_16.put(ColorFicha.AMARILLO, Arrays.asList(
                new Point2D.Double(0.795, 0.815),
                new Point2D.Double(0.885, 0.815),
                new Point2D.Double(0.795, 0.895),
                new Point2D.Double(0.885, 0.895)
        ));

        CASAS_16.put(ColorFicha.AZUL, Arrays.asList(
                new Point2D.Double(0.795, 0.105),
                new Point2D.Double(0.885, 0.105),
                new Point2D.Double(0.795, 0.185),
                new Point2D.Double(0.885, 0.185)
        ));
    }

    private static void inicializar68Casillas() {
        CASILLAS_1_A_68.put(1, new Point2D.Double(0.608, 0.953));
        CASILLAS_1_A_68.put(2, new Point2D.Double(0.617, 0.898));
        CASILLAS_1_A_68.put(3, new Point2D.Double(0.627, 0.851));
        CASILLAS_1_A_68.put(4, new Point2D.Double(0.625, 0.808));
        CASILLAS_1_A_68.put(5, new Point2D.Double(0.637, 0.760));
        CASILLAS_1_A_68.put(6, new Point2D.Double(0.627, 0.718));
        CASILLAS_1_A_68.put(7, new Point2D.Double(0.625, 0.670));
        CASILLAS_1_A_68.put(8, new Point2D.Double(0.612, 0.631));
        CASILLAS_1_A_68.put(9, new Point2D.Double(0.640, 0.584));
        CASILLAS_1_A_68.put(10, new Point2D.Double(0.688, 0.584));
        CASILLAS_1_A_68.put(11, new Point2D.Double(0.740, 0.584));
        CASILLAS_1_A_68.put(12, new Point2D.Double(0.777, 0.589));
        CASILLAS_1_A_68.put(13, new Point2D.Double(0.827, 0.600));
        CASILLAS_1_A_68.put(14, new Point2D.Double(0.875, 0.602));
        CASILLAS_1_A_68.put(15, new Point2D.Double(0.933, 0.602));
        CASILLAS_1_A_68.put(16, new Point2D.Double(0.975, 0.580));
        CASILLAS_1_A_68.put(17, new Point2D.Double(0.974, 0.497));
        CASILLAS_1_A_68.put(18, new Point2D.Double(0.971, 0.376));
        CASILLAS_1_A_68.put(19, new Point2D.Double(0.923, 0.372));
        CASILLAS_1_A_68.put(20, new Point2D.Double(0.875, 0.372));
        CASILLAS_1_A_68.put(21, new Point2D.Double(0.829, 0.367));
        CASILLAS_1_A_68.put(22, new Point2D.Double(0.781, 0.376));
        CASILLAS_1_A_68.put(23, new Point2D.Double(0.735, 0.378));
        CASILLAS_1_A_68.put(24, new Point2D.Double(0.688, 0.378));
        CASILLAS_1_A_68.put(25, new Point2D.Double(0.642, 0.389));
        CASILLAS_1_A_68.put(26, new Point2D.Double(0.598, 0.351));
        CASILLAS_1_A_68.put(27, new Point2D.Double(0.613, 0.304));
        CASILLAS_1_A_68.put(28, new Point2D.Double(0.619, 0.259));
        CASILLAS_1_A_68.put(29, new Point2D.Double(0.619, 0.212));
        CASILLAS_1_A_68.put(30, new Point2D.Double(0.612, 0.166));
        CASILLAS_1_A_68.put(31, new Point2D.Double(0.615, 0.115));
        CASILLAS_1_A_68.put(32, new Point2D.Double(0.623, 0.070));
        CASILLAS_1_A_68.put(33, new Point2D.Double(0.625, 0.016));
        CASILLAS_1_A_68.put(34, new Point2D.Double(0.510, 0.018));
        CASILLAS_1_A_68.put(35, new Point2D.Double(0.383, 0.020));
        CASILLAS_1_A_68.put(36, new Point2D.Double(0.388, 0.070));
        CASILLAS_1_A_68.put(37, new Point2D.Double(0.377, 0.117));
        CASILLAS_1_A_68.put(38, new Point2D.Double(0.381, 0.161));
        CASILLAS_1_A_68.put(39, new Point2D.Double(0.396, 0.213));
        CASILLAS_1_A_68.put(40, new Point2D.Double(0.402, 0.257));
        CASILLAS_1_A_68.put(41, new Point2D.Double(0.404, 0.299));
        CASILLAS_1_A_68.put(42, new Point2D.Double(0.410, 0.357));
        CASILLAS_1_A_68.put(43, new Point2D.Double(0.360, 0.397));
        CASILLAS_1_A_68.put(44, new Point2D.Double(0.312, 0.377));
        CASILLAS_1_A_68.put(45, new Point2D.Double(0.267, 0.374));
        CASILLAS_1_A_68.put(46, new Point2D.Double(0.219, 0.374));
        CASILLAS_1_A_68.put(47, new Point2D.Double(0.171, 0.376));
        CASILLAS_1_A_68.put(48, new Point2D.Double(0.121, 0.374));
        CASILLAS_1_A_68.put(49, new Point2D.Double(0.071, 0.374));
        CASILLAS_1_A_68.put(50, new Point2D.Double(0.031, 0.374));
        CASILLAS_1_A_68.put(51, new Point2D.Double(0.023, 0.475));
        CASILLAS_1_A_68.put(52, new Point2D.Double(0.025, 0.581));
        CASILLAS_1_A_68.put(53, new Point2D.Double(0.081, 0.580));
        CASILLAS_1_A_68.put(54, new Point2D.Double(0.121, 0.583));
        CASILLAS_1_A_68.put(55, new Point2D.Double(0.173, 0.584));
        CASILLAS_1_A_68.put(56, new Point2D.Double(0.219, 0.584));
        CASILLAS_1_A_68.put(57, new Point2D.Double(0.267, 0.584));
        CASILLAS_1_A_68.put(58, new Point2D.Double(0.319, 0.584));
        CASILLAS_1_A_68.put(59, new Point2D.Double(0.367, 0.580));
        CASILLAS_1_A_68.put(60, new Point2D.Double(0.410, 0.628));
        CASILLAS_1_A_68.put(61, new Point2D.Double(0.376, 0.676));
        CASILLAS_1_A_68.put(62, new Point2D.Double(0.370, 0.718));
        CASILLAS_1_A_68.put(63, new Point2D.Double(0.365, 0.758));
        CASILLAS_1_A_68.put(64, new Point2D.Double(0.375, 0.806));
        CASILLAS_1_A_68.put(65, new Point2D.Double(0.374, 0.846));
        CASILLAS_1_A_68.put(66, new Point2D.Double(0.375, 0.900));
        CASILLAS_1_A_68.put(67, new Point2D.Double(0.372, 0.966));
        CASILLAS_1_A_68.put(68, new Point2D.Double(0.498, 0.957));
    }

    private static void inicializarPasillosCentro() {
        PASILLOS_CENTRO.put(ColorFicha.ROJO, Arrays.asList(
                new Point2D.Double(0.502, 0.069),
                new Point2D.Double(0.496, 0.118),
                new Point2D.Double(0.502, 0.163),
                new Point2D.Double(0.498, 0.208),
                new Point2D.Double(0.498, 0.252),
                new Point2D.Double(0.504, 0.303),
                new Point2D.Double(0.500, 0.356)
        ));

        PASILLOS_CENTRO.put(ColorFicha.AZUL, Arrays.asList(
                new Point2D.Double(0.923, 0.491),
                new Point2D.Double(0.878, 0.491),
                new Point2D.Double(0.826, 0.494),
                new Point2D.Double(0.782, 0.494),
                new Point2D.Double(0.729, 0.489),
                new Point2D.Double(0.688, 0.489),
                new Point2D.Double(0.637, 0.490)
        ));

        PASILLOS_CENTRO.put(ColorFicha.AMARILLO, Arrays.asList(
                new Point2D.Double(0.499, 0.898),
                new Point2D.Double(0.499, 0.852),
                new Point2D.Double(0.502, 0.805),
                new Point2D.Double(0.501, 0.764),
                new Point2D.Double(0.501, 0.719),
                new Point2D.Double(0.501, 0.675),
                new Point2D.Double(0.503, 0.628)
        ));

        PASILLOS_CENTRO.put(ColorFicha.VERDE, Arrays.asList(
                new Point2D.Double(0.072, 0.489),
                new Point2D.Double(0.120, 0.490),
                new Point2D.Double(0.169, 0.490),
                new Point2D.Double(0.217, 0.485),
                new Point2D.Double(0.270, 0.489),
                new Point2D.Double(0.318, 0.496),
                new Point2D.Double(0.366, 0.496)
        ));
    }

    private static void inicializar4Centro() {
        CENTRO_69_A_72.put(69, new Point2D.Double(0.500, 0.425)); // Centro ROJO
        CENTRO_69_A_72.put(70, new Point2D.Double(0.434, 0.493)); // Centro VERDE
        CENTRO_69_A_72.put(71, new Point2D.Double(0.495, 0.571)); // Centro AMARILLO
        CENTRO_69_A_72.put(72, new Point2D.Double(0.578, 0.496)); // Centro AZUL
    }

    public static void setPasilloCasilla(ColorFicha color, int indice0a6, double u, double v) {
        List<Point2D.Double> lista = PASILLOS_CENTRO.get(color);
        if (lista != null && indice0a6 >= 0 && indice0a6 < lista.size()) {
            lista.set(indice0a6, new Point2D.Double(u, v));
        }
    }

    public static Point2D.Double getPosicionCasa(ColorFicha color, int indiceFicha) {
        List<Point2D.Double> lista = CASAS_16.get(color);
        if (lista == null || lista.isEmpty()) {
            return new Point2D.Double(0.5, 0.5);
        }
        return lista.get(Math.floorMod(indiceFicha, lista.size()));
    }

    public static Point2D.Double getCasilla1a68(int numero1a68) {
        return CASILLAS_1_A_68.get(numero1a68);
    }

    public static Point2D.Double getPasilloCentro(ColorFicha color, int indice0a6) {
        List<Point2D.Double> lista = PASILLOS_CENTRO.get(color);
        if (lista == null || indice0a6 < 0 || indice0a6 >= lista.size()) {
            return null;
        }
        return lista.get(indice0a6);
    }

    public static int getNumeroCentroPorColor(ColorFicha color) {
        return switch (color) {
            case ROJO -> 69;
            case VERDE -> 70;
            case AMARILLO -> 71;
            case AZUL -> 72;
        };
    }

    public static Point2D.Double getCentro69a72(int numero69a72) {
        return CENTRO_69_A_72.get(numero69a72);
    }
}