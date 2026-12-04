package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.ColorFicha;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Point2D;
import java.io.File;
import java.net.URL;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class ConfirmacionTodasRojasMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Confirmación Final - Todas las Fichas Rojas");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout(8, 8));
            frame.getContentPane().setBackground(new Color(24, 27, 33));

            PanelTodasRojas panel = new PanelTodasRojas();
            frame.add(panel, BorderLayout.CENTER);

            JPanel barraSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
            barraSuperior.setBackground(new Color(34, 38, 46));

            JCheckBox chkEtiquetas = new JCheckBox("Mostrar números/etiquetas", true);
            chkEtiquetas.setForeground(Color.WHITE);
            chkEtiquetas.setOpaque(false);
            chkEtiquetas.addActionListener(e -> panel.setMostrarEtiquetas(chkEtiquetas.isSelected()));

            JLabel lblInfo = new JLabel("Mostrando todas las posiciones rojas (Casas + 1..68 + Pasillo Rojo + Meta 69).");
            lblInfo.setForeground(new Color(220, 226, 235));

            barraSuperior.add(chkEtiquetas);
            barraSuperior.add(lblInfo);

            frame.add(barraSuperior, BorderLayout.NORTH);
            frame.setSize(1120, 820);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static class FichaVisual {
        final String tipo;
        final int indice;
        final String etiqueta;
        double u;
        double v;

        FichaVisual(String tipo, int indice, String etiqueta, double u, double v) {
            this.tipo = tipo;
            this.indice = indice;
            this.etiqueta = etiqueta;
            this.u = u;
            this.v = v;
        }
    }

    private static class PanelTodasRojas extends JPanel {
        private Image imagenTablero;
        private Image imagenFichaRoja;

        private boolean mostrarEtiquetas = true;
        private final List<FichaVisual> fichas = new ArrayList<>();
        private FichaVisual fichaArrastrando = null;
        private Point cursorPx = null;

        private int x0, y0, ancho, alto;

        PanelTodasRojas() {
            setBackground(new Color(24, 27, 33));
            cargarImagenes();
            cargarTodasLasFichasRojas();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!SwingUtilities.isLeftMouseButton(e)) return;
                    int radio = calcularRadio();
                    for (int i = fichas.size() - 1; i >= 0; i--) {
                        FichaVisual f = fichas.get(i);
                        Point px = aPixel(f.u, f.v);
                        if (e.getPoint().distance(px) <= radio + 4) {
                            fichaArrastrando = f;
                            cursorPx = e.getPoint();
                            repaint();
                            break;
                        }
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (fichaArrastrando != null && ancho > 0 && alto > 0) {
                        actualizarDesdeMouse(fichaArrastrando, e.getPoint());
                        System.out.printf(
                                Locale.US,
                                "[%s %s] -> new Point2D.Double(%.3f, %.3f)%n",
                                fichaArrastrando.tipo, fichaArrastrando.etiqueta, fichaArrastrando.u, fichaArrastrando.v
                        );
                        fichaArrastrando = null;
                        cursorPx = null;
                        repaint();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (fichaArrastrando != null && ancho > 0 && alto > 0) {
                        cursorPx = e.getPoint();
                        actualizarDesdeMouse(fichaArrastrando, e.getPoint());
                        repaint();
                    }
                }
            });
        }

        void setMostrarEtiquetas(boolean mostrar) {
            this.mostrarEtiquetas = mostrar;
            repaint();
        }

        private void cargarTodasLasFichasRojas() {
            fichas.clear();

            // 4 casas rojas
            for (int i = 0; i < 4; i++) {
                Point2D.Double c = MapaCasillasTablero.getPosicionCasa(ColorFicha.ROJO, i);
                fichas.add(new FichaVisual("CASA", i, "C" + i, c.x, c.y));
            }

            // 68 casillas numeradas
            for (int n = 1; n <= 68; n++) {
                Point2D.Double c = MapaCasillasTablero.getCasilla1a68(n);
                if (c != null) {
                    fichas.add(new FichaVisual("CASILLA_68", n, String.valueOf(n), c.x, c.y));
                }
            }

            // 7 casillas del pasillo rojo hacia el centro
            for (int i = 0; i < 7; i++) {
                Point2D.Double c = MapaCasillasTablero.getPasilloCentro(ColorFicha.ROJO, i);
                if (c != null) {
                    fichas.add(new FichaVisual("PASILLO_ROJO", i, "P" + i, c.x, c.y));
                }
            }

            // Meta roja (69)
            Point2D.Double meta = MapaCasillasTablero.getCentro69a72(69);
            if (meta != null) {
                fichas.add(new FichaVisual("META", 69, "69", meta.x, meta.y));
            }
        }

        private void actualizarDesdeMouse(FichaVisual f, Point pt) {
            double u = (pt.x - x0) / (double) ancho;
            double v = (pt.y - y0) / (double) alto;
            f.u = Math.max(0.0, Math.min(1.0, u));
            f.v = Math.max(0.0, Math.min(1.0, v));
        }

        private void cargarImagenes() {
            imagenTablero = cargarRecurso("/tablero.png", "assets/tablero.png");
            imagenFichaRoja = cargarRecurso("/ficha_rojo.png", "assets/ficha_rojo.png");
        }

        private Image cargarRecurso(String classpathPath, String rutaLocal) {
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

        private int calcularRadio() {
            int baseRef = Math.min(Math.max(200, ancho), Math.max(200, alto));
            return Math.max(13, baseRef / 34);
        }

        private Point aPixel(double u, double v) {
            return new Point(
                    x0 + (int) Math.round(ancho * u),
                    y0 + (int) Math.round(alto * v)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int margen = 4;
            x0 = margen;
            y0 = margen;
            ancho = Math.max(200, getWidth() - margen * 2);
            alto = Math.max(200, getHeight() - margen * 2);

            if (imagenTablero != null && imagenTablero.getWidth(null) > 0) {
                g2.drawImage(imagenTablero, x0, y0, ancho, alto, this);
            } else {
                g2.setColor(new Color(248, 245, 238));
                g2.fillRect(x0, y0, ancho, alto);
            }

            int radio = calcularRadio();
            int diametro = radio * 2;

            for (FichaVisual f : fichas) {
                Point coord = aPixel(f.u, f.v);
                boolean seleccionada = (f == fichaArrastrando);

                if (imagenFichaRoja != null && imagenFichaRoja.getWidth(null) > 0) {
                    g2.drawImage(imagenFichaRoja, coord.x - radio, coord.y - radio, diametro, diametro, this);
                } else {
                    g2.setColor(Color.RED);
                    g2.fillOval(coord.x - radio, coord.y - radio, diametro, diametro);
                    g2.setColor(Color.BLACK);
                    g2.drawOval(coord.x - radio, coord.y - radio, diametro, diametro);
                }

                if (seleccionada) {
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawOval(coord.x - radio - 2, coord.y - radio - 2, diametro + 4, diametro + 4);
                }

                if (mostrarEtiquetas) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                    g2.setColor(Color.WHITE);
                    g2.drawString(f.etiqueta, coord.x - 7, coord.y + 4);
                }
            }

            if (fichaArrastrando != null && cursorPx != null) {
                String hud = String.format(Locale.US, "%s -> u: %.3f, v: %.3f",
                        fichaArrastrando.etiqueta, fichaArrastrando.u, fichaArrastrando.v);
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRoundRect(cursorPx.x + 14, cursorPx.y - 24, 175, 22, 8, 8);
                g2.setColor(Color.YELLOW);
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString(hud, cursorPx.x + 20, cursorPx.y - 9);
            }
        }
    }
}
