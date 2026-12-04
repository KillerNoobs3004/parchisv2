package com.mycompany.parchisfuncional.ui;

import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class PanelDado extends JPanel {
    private int valor = 0;
    private final Map<Integer, Image> carasDado = new HashMap<>();

    public PanelDado() {
        setPreferredSize(new Dimension(96, 96));
        setMinimumSize(new Dimension(96, 96));
        setMaximumSize(new Dimension(96, 96));
        setOpaque(false);
        cargarCarasPorDefecto();
    }

    private void cargarCarasPorDefecto() {
        for (int i = 1; i <= 6; i++) {
            String nombre = "dado_" + i + ".png";
            URL url = getClass().getResource("/" + nombre);
            if (url != null) {
                carasDado.put(i, new ImageIcon(url).getImage());
            } else {
                File f = new File("assets/" + nombre);
                if (f.exists()) {
                    carasDado.put(i, new ImageIcon(f.getAbsolutePath()).getImage());
                }
            }
        }
    }

    public void setValor(int valor) {
        this.valor = valor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int tam = Math.min(getWidth(), getHeight()) - 6;
        int x = (getWidth() - tam) / 2;
        int y = (getHeight() - tam) / 2;

        Image img = carasDado.get(valor);
        if (img != null && img.getWidth(null) > 0) {
            g2.drawImage(img, x, y, tam, tam, this);
        } else {
            dibujarDadoPersonalizado(g2, x, y, tam, valor);
        }
    }

    private void dibujarDadoPersonalizado(Graphics2D g2, int x, int y, int tam, int cara) {
        int arco = Math.max(12, tam / 5);
        g2.setColor(new Color(248, 250, 252));
        g2.fillRoundRect(x, y, tam, tam, arco, arco);

        g2.setColor(new Color(30, 41, 59));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(x, y, tam, tam, arco, arco);

        if (cara < 1 || cara > 6) {
            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(18, tam / 3)));
            FontMetrics fm = g2.getFontMetrics();
            String txt = "-";
            g2.drawString(txt, x + (tam - fm.stringWidth(txt)) / 2, y + (tam + fm.getAscent()) / 2 - 3);
            return;
        }

        Color colorPunto = (cara == 1 || cara == 6) ? new Color(185, 28, 28) : new Color(15, 23, 42);
        g2.setColor(colorPunto);

        int r = Math.max(6, tam / 7);
        int c = x + tam / 2 - r / 2;
        int lo = x + tam / 4 - r / 2;
        int hi = x + (tam * 3) / 4 - r / 2;
        int cy = y + tam / 2 - r / 2;
        int ly = y + tam / 4 - r / 2;
        int hy = y + (tam * 3) / 4 - r / 2;

        switch (cara) {
            case 1 -> g2.fillOval(c, cy, r, r);
            case 2 -> {
                g2.fillOval(lo, ly, r, r);
                g2.fillOval(hi, hy, r, r);
            }
            case 3 -> {
                g2.fillOval(lo, ly, r, r);
                g2.fillOval(c, cy, r, r);
                g2.fillOval(hi, hy, r, r);
            }
            case 4 -> {
                g2.fillOval(lo, ly, r, r);
                g2.fillOval(hi, ly, r, r);
                g2.fillOval(lo, hy, r, r);
                g2.fillOval(hi, hy, r, r);
            }
            case 5 -> {
                g2.fillOval(lo, ly, r, r);
                g2.fillOval(hi, ly, r, r);
                g2.fillOval(c, cy, r, r);
                g2.fillOval(lo, hy, r, r);
                g2.fillOval(hi, hy, r, r);
            }
            case 6 -> {
                g2.fillOval(lo, ly, r, r);
                g2.fillOval(hi, ly, r, r);
                g2.fillOval(lo, cy, r, r);
                g2.fillOval(hi, cy, r, r);
                g2.fillOval(lo, hy, r, r);
                g2.fillOval(hi, hy, r, r);
            }
        }
    }
}