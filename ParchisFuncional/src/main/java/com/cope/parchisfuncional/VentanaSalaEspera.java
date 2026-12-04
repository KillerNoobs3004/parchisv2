package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.ColorFicha;
import com.mycompany.parchisfuncional.modelo.EstadoJuego;
import com.mycompany.parchisfuncional.red.GestorConexion;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class VentanaSalaEspera extends JFrame {

    public static class JugadorSala {
        public final String nombre;
        public final ColorFicha color;
        public final boolean esHost;

        public JugadorSala(String nombre, ColorFicha color, boolean esHost) {
            this.nombre = nombre;
            this.color = color;
            this.esHost = esHost;
        }
    }

    private final boolean esHost;
    private final int maxJugadores;
    private final String nombreSala;
    private final String nombreLocal;
    private final GestorConexion conexion;
    private final Runnable alCancelar;
    private final OnIniciarPartida alIniciarPartida;

    private final List<JugadorSala> jugadoresConectados = new ArrayList<>();
    private ColorFicha colorSeleccionadoLocal;

    private final DefaultListModel<String> modeloJugadores = new DefaultListModel<>();
    private final JList<String> listaJugadores = new JList<>(modeloJugadores);
    private final JPanel panelColoresDisponibles = new JPanel(new GridLayout(2, 2, 8, 8));
    private final JLabel lblInfoSala = new JLabel();
    private final JButton btnIniciar = new JButton("Iniciar partida");
    private final JButton btnCancelar = new JButton("Salir de la sala");

    @FunctionalInterface
    public interface OnIniciarPartida {
        void iniciar(EstadoJuego estadoFinal, ColorFicha colorFinalLocal);
    }

    public VentanaSalaEspera(
            String nombreSala,
            String nombreLocal,
            int maxJugadores,
            boolean esHost,
            ColorFicha colorInicialPreferido,
            GestorConexion conexion,
            Runnable alCancelar,
            OnIniciarPartida alIniciarPartida
    ) {
        this.nombreSala = nombreSala;
        this.nombreLocal = nombreLocal;
        this.maxJugadores = maxJugadores;
        this.esHost = esHost;
        this.colorSeleccionadoLocal = colorInicialPreferido != null ? colorInicialPreferido : ColorFicha.ROJO;
        this.conexion = conexion;
        this.alCancelar = alCancelar;
        this.alIniciarPartida = alIniciarPartida;

        setTitle("Sala de espera - " + nombreSala);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(540, 470);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(24, 27, 33));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        lblInfoSala.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblInfoSala.setForeground(Color.WHITE);
        root.add(lblInfoSala, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);

        JPanel boxJugadores = new JPanel(new BorderLayout(0, 6));
        boxJugadores.setBackground(new Color(34, 38, 46));
        boxJugadores.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 75, 92)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTitJug = new JLabel("Jugadores en la partida:");
        lblTitJug.setForeground(new Color(180, 192, 210));
        lblTitJug.setFont(new Font("SansSerif", Font.BOLD, 13));

        listaJugadores.setBackground(new Color(24, 27, 33));
        listaJugadores.setForeground(Color.WHITE);
        listaJugadores.setFont(new Font("SansSerif", Font.BOLD, 13));
        boxJugadores.add(lblTitJug, BorderLayout.NORTH);
        boxJugadores.add(new JScrollPane(listaJugadores), BorderLayout.CENTER);

        JPanel boxColores = new JPanel(new BorderLayout(0, 6));
        boxColores.setBackground(new Color(34, 38, 46));
        boxColores.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 75, 92)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTitCol = new JLabel("Colores disponibles (ROJO, VERDE, AMARILLO, AZUL):");
        lblTitCol.setForeground(new Color(180, 192, 210));
        lblTitCol.setFont(new Font("SansSerif", Font.BOLD, 13));

        panelColoresDisponibles.setOpaque(false);
        boxColores.add(lblTitCol, BorderLayout.NORTH);
        boxColores.add(panelColoresDisponibles, BorderLayout.CENTER);

        centro.add(boxJugadores, BorderLayout.CENTER);
        centro.add(boxColores, BorderLayout.SOUTH);
        root.add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);

        btnIniciar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnIniciar.setEnabled(false);
        btnIniciar.setVisible(esHost);
        btnIniciar.addActionListener(e -> hostIniciaPartida());

        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCancelar.addActionListener(e -> cancelarSala());

        pie.add(btnCancelar);
        pie.add(btnIniciar);
        root.add(pie, BorderLayout.SOUTH);

        setContentPane(root);

        if (esHost) {
            jugadoresConectados.add(new JugadorSala(nombreLocal + " (Host)", this.colorSeleccionadoLocal, true));
        }

        refrescarVista();
    }

    public synchronized void registrarJugador(String nombre, ColorFicha color, boolean esHostJugador) {
        if (color == null) return;
        if (esHostJugador) {
            jugadoresConectados.removeIf(j -> j.esHost || j.color == color);
            jugadoresConectados.add(0, new JugadorSala(nombre, color, true));
        } else {
            jugadoresConectados.removeIf(j -> !j.esHost && (j.color == color || j.nombre.equals(nombre)));
            jugadoresConectados.add(new JugadorSala(nombre, color, false));
        }
        SwingUtilities.invokeLater(this::refrescarVista);
    }

    public synchronized void actualizarListaJugadores(List<JugadorSala> nuevos) {
        jugadoresConectados.clear();
        if (nuevos != null) {
            for (JugadorSala j : nuevos) {
                if (j.esHost) {
                    jugadoresConectados.add(0, j);
                } else {
                    jugadoresConectados.add(j);
                }
            }
        }
        SwingUtilities.invokeLater(this::refrescarVista);
    }

    public synchronized void setColorSeleccionadoLocal(ColorFicha color) {
        if (color != null) {
            this.colorSeleccionadoLocal = color;
            SwingUtilities.invokeLater(this::refrescarVista);
        }
    }

    public synchronized ColorFicha getColorSeleccionadoLocal() {
        return colorSeleccionadoLocal;
    }

    public synchronized List<ColorFicha> getColoresOcupados() {
        List<ColorFicha> ocupados = new ArrayList<>();
        for (JugadorSala j : jugadoresConectados) {
            if (j.esHost && !ocupados.contains(j.color)) {
                ocupados.add(j.color);
            }
        }
        for (JugadorSala j : jugadoresConectados) {
            if (!j.esHost && !ocupados.contains(j.color)) {
                ocupados.add(j.color);
            }
        }
        return ocupados;
    }

    private boolean estaOcupado(ColorFicha cf) {
        for (JugadorSala j : jugadoresConectados) {
            if (j.color == cf) return true;
        }
        return false;
    }

    private void refrescarVista() {
        lblInfoSala.setText("Sala: " + nombreSala + "  |  Jugadores: " + jugadoresConectados.size() + "/" + maxJugadores);

        modeloJugadores.clear();
        for (JugadorSala j : jugadoresConectados) {
            String rol = j.esHost ? " [HOST - Inicia turno]" : " [Jugador]";
            boolean esLocal = (esHost && j.esHost) || (!esHost && !j.esHost && j.color == colorSeleccionadoLocal);
            String marcaLocal = esLocal ? " (Tú)" : "";
            modeloJugadores.addElement("● " + j.nombre + rol + " -> " + j.color.name() + marcaLocal);
        }

        panelColoresDisponibles.removeAll();
        ColorFicha[] ordenColores = new ColorFicha[]{
                ColorFicha.ROJO,
                ColorFicha.VERDE,
                ColorFicha.AMARILLO,
                ColorFicha.AZUL
        };
        for (ColorFicha cf : ordenColores) {
            boolean ocupado = estaOcupado(cf);
            boolean esMio = cf == colorSeleccionadoLocal;

            JButton btnColor = new JButton(cf.name() + (ocupado ? (esMio ? " (Tú)" : " (Ocupado)") : " (Libre)"));
            btnColor.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnColor.setFocusPainted(false);
            btnColor.setEnabled(!ocupado || esMio);
            btnColor.setBackground(ocupado && !esMio ? new Color(60, 66, 78) : cf.colorSwing);
            btnColor.setForeground(ocupado && !esMio ? new Color(160, 170, 185) : cf.colorTextoContraste);

            if (!ocupado) {
                btnColor.addActionListener(e -> seleccionarColorLibre(cf));
            }
            panelColoresDisponibles.add(btnColor);
        }

        if (esHost) {
            boolean listo = jugadoresConectados.size() >= 2;
            btnIniciar.setEnabled(listo);
            btnIniciar.setText(listo
                    ? "Iniciar partida (" + jugadoresConectados.size() + " jugadores)"
                    : "Esperando rival...");
        }

        panelColoresDisponibles.revalidate();
        panelColoresDisponibles.repaint();
    }

    private void seleccionarColorLibre(ColorFicha nuevoColor) {
        if (estaOcupado(nuevoColor)) return;

        if (esHost) {
            this.colorSeleccionadoLocal = nuevoColor;
            registrarJugador(nombreLocal + " (Host)", nuevoColor, true);
        } else {
            this.colorSeleccionadoLocal = nuevoColor;
            refrescarVista();
            if (conexion != null && conexion.estaActivo()) {
                conexion.enviarMensaje(new GestorConexion.MensajeRed(
                        GestorConexion.MensajeRed.Tipo.SOLICITAR_COLOR,
                        nuevoColor,
                        getColoresOcupados(),
                        null
                ));
            }
        }
    }

    public EstadoJuego construirEstadoInicial() {
        List<ColorFicha> participantes = new ArrayList<>();
        for (JugadorSala j : jugadoresConectados) {
            if (j.esHost && !participantes.contains(j.color)) {
                participantes.add(j.color);
            }
        }
        for (JugadorSala j : jugadoresConectados) {
            if (!j.esHost && !participantes.contains(j.color)) {
                participantes.add(j.color);
            }
        }

        EstadoJuego estadoFinal = new EstadoJuego(participantes);
        estadoFinal.turnoIndex = 0;
        estadoFinal.nombreJugadorLocal = nombreLocal;
        estadoFinal.nombreSala = nombreSala;
        estadoFinal.modoJuego = esHost ? "HOST" : "CLIENTE";
        estadoFinal.mensaje = !participantes.isEmpty()
                ? "Inicia " + participantes.get(0).name() + (esHost ? " (Host)." : ".")
                : "Listo para comenzar";
        return estadoFinal;
    }

    public ColorFicha obtenerColorDeCliente() {
        for (JugadorSala j : jugadoresConectados) {
            if (!j.esHost) {
                return j.color;
            }
        }
        return null;
    }

    private void hostIniciaPartida() {
        if (!esHost || jugadoresConectados.size() < 2) return;

        EstadoJuego estadoFinal = construirEstadoInicial();
        ColorFicha colorCliente = obtenerColorDeCliente();

        if (conexion != null && conexion.estaActivo()) {
            conexion.enviarMensaje(new GestorConexion.MensajeRed(
                    GestorConexion.MensajeRed.Tipo.COLOR_ACEPTADO,
                    colorCliente,
                    estadoFinal.jugadores,
                    estadoFinal
            ));
        }

        dispose();
        if (alIniciarPartida != null) {
            alIniciarPartida.iniciar(estadoFinal, colorSeleccionadoLocal);
        }
    }

    private void cancelarSala() {
        dispose();
        if (alCancelar != null) {
            alCancelar.run();
        }
    }
}