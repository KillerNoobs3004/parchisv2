package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class PanelTablero extends JPanel {
    private EstadoJuego estado;
    private boolean puedeMover = false;
    private int pasosDisponibles = 0;
    private final ConsumerFicha onFichaSeleccionada;

    private Image imagenTablero;
    private final Map<ColorFicha, Image> imagenesFichas = new EnumMap<>(ColorFicha.class);

    @FunctionalInterface
    public interface ConsumerFicha {
        void aceptar(Ficha ficha);
    }

    private static class HitboxFicha {
        final Ficha ficha;
        final Rectangle area;

        HitboxFicha(Ficha ficha, Rectangle area) {
            this.ficha = ficha;
            this.area = area;
        }
    }

    private static class FichaPorDibujar {
        final Ficha ficha;
        final int indiceColor;
        final Point coordBase;

        FichaPorDibujar(Ficha ficha, int indiceColor, Point coordBase) {
            this.ficha = ficha;
            this.indiceColor = indiceColor;
            this.coordBase = coordBase;
        }
    }

    private final List<HitboxFicha> hitboxesOrdenados = new ArrayList<>();
    private int ultimoX0, ultimoY0, ultimoAncho, ultimoAlto;
    private int contadorCalibracion = 1;

    public PanelTablero(EstadoJuego estado, ConsumerFicha onFichaSeleccionada) {
        this.estado = estado;
        this.onFichaSeleccionada = onFichaSeleccionada;
        cargarRecursosPorDefecto();

        setPreferredSize(new Dimension(960, 820));
        setBackground(new Color(24, 27, 33));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e) && ultimoAncho > 0 && ultimoAlto > 0) {
                    double u = (e.getX() - ultimoX0) / (double) ultimoAncho;
                    double v = (e.getY() - ultimoY0) / (double) ultimoAlto;
                    System.out.printf(
                            Locale.US,
                            "CASILLAS_1_A_68.put(%d, new Point2D.Double(%.3f, %.3f));%n",
                            contadorCalibracion, u, v
                    );
                    contadorCalibracion++;
                    return;
                }

                if (!puedeMover || estado == null || onFichaSeleccionada == null) return;
                ColorFicha actual = estado.getJugadorActual();
                for (int i = hitboxesOrdenados.size() - 1; i >= 0; i--) {
                    HitboxFicha hb = hitboxesOrdenados.get(i);
                    if (hb.area.contains(e.getPoint()) && hb.ficha.color == actual) {
                        onFichaSeleccionada.aceptar(hb.ficha);
                        break;
                    }
                }
            }
        });
    }

    private void cargarRecursosPorDefecto() {
        this.imagenTablero = cargarImagenRecurso("/tablero.png", "assets/tablero.png");
        for (ColorFicha c : ColorFicha.values()) {
            String nombre = "ficha_" + c.name().toLowerCase() + ".png";
            Image img = cargarImagenRecurso("/" + nombre, "assets/" + nombre);
            if (img != null) {
                imagenesFichas.put(c, img);
            }
        }
    }

    private Image cargarImagenRecurso(String classpathPath, String rutaLocal) {
        URL url = getClass().getResource(classpathPath);
        if (url != null) {
            return new ImageIcon(url).getImage();
        }
        File f = new File(rutaLocal);
        if (f.exists()) {
            return new ImageIcon(f.getAbsolutePath()).getImage();
        }
        return null;
    }

    public void setEstado(EstadoJuego estado) {
        this.estado = estado;
        repaint();
    }

    public void setPuedeMover(boolean puedeMover) {
        setPuedeMover(puedeMover, this.pasosDisponibles);
    }

    public void setPuedeMover(boolean puedeMover, int pasosDisponibles) {
        this.puedeMover = puedeMover;
        this.pasosDisponibles = Math.max(0, pasosDisponibles);
        setCursor(puedeMover
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        repaint();
    }

    private boolean esFichaResaltable(Ficha f) {
        if (!puedeMover || estado == null || f == null) return false;
        if (f.color != estado.getJugadorActual()) return false;
        if (pasosDisponibles <= 0) return false;
        return ReglasParchis.esMovimientoValido(estado, f, pasosDisponibles);
    }

    private Point aPixel(double u, double v, int x0, int y0, int ancho, int alto) {
        return new Point(
                x0 + (int) Math.round(ancho * u),
                y0 + (int) Math.round(alto * v)
        );
    }

    private Point aplicarSeparacionOposicion(Point base, int indiceEnGrupo, int totalEnGrupo) {
        if (totalEnGrupo <= 1) {
            return base;
        }
        int delta = 4;
        return switch (indiceEnGrupo % 4) {
            case 0 -> new Point(base.x - delta, base.y - delta);
            case 1 -> new Point(base.x + delta, base.y + delta);
            case 2 -> new Point(base.x + delta, base.y - delta);
            default -> new Point(base.x - delta, base.y + delta);
        };
    }

    private Point calcularCoordBase(Ficha f, ColorFicha color, int idxColor,
                                    int x0, int y0, int ancho, int alto, Point centroMeta) {
        if (f.enCasa() || f.posicion < 0) {
            Point2D.Double posCasa = MapaCasillasTablero.getPosicionCasa(color, idxColor);
            if (posCasa != null) {
                return aPixel(posCasa.x, posCasa.y, x0, y0, ancho, alto);
            }
            return new Point(x0 + ancho / 6, y0 + alto / 6);
        }

        if (f.enMeta()) {
            int numCentro = MapaCasillasTablero.getNumeroCentroPorColor(color);
            Point2D.Double posCentro = MapaCasillasTablero.getCentro69a72(numCentro);
            return (posCentro != null)
                    ? aPixel(posCentro.x, posCentro.y, x0, y0, ancho, alto)
                    : centroMeta;
        }

        if (f.enPasillo()) {
            int pasoIdx = Math.max(0, Math.min(6, f.posicion - 100));
            Point2D.Double posPasillo = MapaCasillasTablero.getPasilloCentro(color, pasoIdx);
            return (posPasillo != null)
                    ? aPixel(posPasillo.x, posPasillo.y, x0, y0, ancho, alto)
                    : centroMeta;
        }

        int idx = Math.floorMod(f.posicion, 68);
        int numero1a68 = idx + 1;
        Point2D.Double posCasilla = MapaCasillasTablero.getCasilla1a68(numero1a68);
        if (posCasilla != null) {
            return aPixel(posCasilla.x, posCasilla.y, x0, y0, ancho, alto);
        }

        double ang = (2 * Math.PI * idx) / 68.0 - Math.PI;
        int px = centroMeta.x + (int) (Math.cos(ang) * (ancho * 0.42));
        int py = centroMeta.y + (int) (Math.sin(ang) * (alto * 0.42));
        return new Point(px, py);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (estado == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        hitboxesOrdenados.clear();

        int margen = 4;
        int x0 = margen;
        int y0 = margen;
        int ancho = Math.max(200, getWidth() - margen * 2);
        int alto = Math.max(200, getHeight() - margen * 2);

        ultimoX0 = x0;
        ultimoY0 = y0;
        ultimoAncho = ancho;
        ultimoAlto = alto;

        if (imagenTablero != null && imagenTablero.getWidth(null) > 0) {
            g2.drawImage(imagenTablero, x0, y0, ancho, alto, this);
        } else {
            g2.setColor(new Color(248, 245, 238));
            g2.fillRect(x0, y0, ancho, alto);
        }

        int baseRef = Math.min(ancho, alto);
        int radio = Math.max(15, baseRef / 32);
        int diametro = radio * 2;
        Point centroMeta = aPixel(0.50, 0.50, x0, y0, ancho, alto);

        List<FichaPorDibujar> cola = new ArrayList<>();
        Map<Point, Integer> conteoPorPunto = new HashMap<>();

        for (ColorFicha color : estado.jugadores) {
            List<Ficha> fichas = estado.fichasPorColor.get(color);
            if (fichas == null) continue;

            for (int i = 0; i < fichas.size(); i++) {
                Ficha f = fichas.get(i);
                Point coordBase = calcularCoordBase(f, color, i, x0, y0, ancho, alto, centroMeta);
                cola.add(new FichaPorDibujar(f, i, coordBase));
                conteoPorPunto.merge(coordBase, 1, Integer::sum);
            }
        }

        Map<Point, Integer> indiceActualPorPunto = new HashMap<>();

        for (FichaPorDibujar item : cola) {
            Ficha f = item.ficha;
            int totalEnPunto = conteoPorPunto.getOrDefault(item.coordBase, 1);
            int idxEnPunto = indiceActualPorPunto.getOrDefault(item.coordBase, 0);
            indiceActualPorPunto.put(item.coordBase, idxEnPunto + 1);

            Point coord = aplicarSeparacionOposicion(item.coordBase, idxEnPunto, totalEnGrupo(totalEnPunto));

            boolean resaltada = esFichaResaltable(f);
            Image imgFicha = imagenesFichas.get(f.color);
            if (imgFicha != null && imgFicha.getWidth(null) > 0) {
                g2.drawImage(imgFicha, coord.x - radio, coord.y - radio, diametro, diametro, this);
            } else {
                g2.setColor(f.color.colorSwing);
                g2.fillOval(coord.x - radio, coord.y - radio, diametro, diametro);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(coord.x - radio, coord.y - radio, diametro, diametro);
            }

            if (resaltada) {
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(coord.x - radio - 2, coord.y - radio - 2, diametro + 4, diametro + 4);
            }

            int margenHitbox = 4;
            hitboxesOrdenados.add(new HitboxFicha(
                    f,
                    new Rectangle(
                            coord.x - radio - margenHitbox,
                            coord.y - radio - margenHitbox,
                            diametro + margenHitbox * 2,
                            diametro + margenHitbox * 2
                    )
            ));
        }
    }

    private int totalEnGrupo(int total) {
        return total;
    }

    public static boolean esSeguro(int casilla) {
        int mod = Math.floorMod(casilla - 4, 17);
        return mod == 0 || mod == 7 || mod == 12;
    }
}