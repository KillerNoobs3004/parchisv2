package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.*;
import com.mycompany.parchisfuncional.persistencia.*;
import com.mycompany.parchisfuncional.red.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class VentanaInicio extends JFrame {
    public static final int PUERTO_JUEGO = 50505;

    private final GestorConexion conexion = new GestorConexion();
    private final DescubridorRed descubridor = new DescubridorRed();
    private final GestorEstadisticasFirebase gestorFirebase = new GestorEstadisticasFirebase();

    private final JTextField txtPerfilJugador = new JTextField("Jugador1", 16);
    private final JLabel lblStatsPerfil = new JLabel("Perfil listo");
    private final JComboBox<Integer> comboJugadores = new JComboBox<>(new Integer[]{2, 3, 4});
    private final JComboBox<ColorFicha> comboColorLocal = new JComboBox<>(new ColorFicha[]{
            ColorFicha.ROJO, ColorFicha.VERDE, ColorFicha.AMARILLO, ColorFicha.AZUL
    });
    private final PanelPreviewColores previewColores = new PanelPreviewColores();

    public VentanaInicio() {
        setTitle("Parchís - Menú Principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 600));
        setSize(640, 660);
        setLocationRelativeTo(null);

        PanelFondoParchis raiz = new PanelFondoParchis();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.setBorder(new EmptyBorder(20, 26, 22, 26));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JPanel filaIconos = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        filaIconos.setOpaque(false);
        filaIconos.add(crearFichaMiniatura(ColorFicha.ROJO.colorSwing, 18));
        filaIconos.add(crearDadoMiniatura(30));
        filaIconos.add(crearFichaMiniatura(ColorFicha.VERDE.colorSwing, 18));
        filaIconos.add(crearFichaMiniatura(ColorFicha.AMARILLO.colorSwing, 18));
        filaIconos.add(crearFichaMiniatura(ColorFicha.AZUL.colorSwing, 18));

        JLabel titulo = new JLabel("PARCHÍS MULTIPLAYER", SwingConstants.CENTER);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(new Color(248, 250, 252));

        JLabel subtitulo = new JLabel("Red automática Wi-Fi / Hamachi (sin IP) o Modo Local", SwingConstants.CENTER);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(180, 192, 210));

        header.add(filaIconos);
        header.add(Box.createVerticalStrut(6));
        header.add(titulo);
        header.add(Box.createVerticalStrut(3));
        header.add(subtitulo);
        raiz.add(header, BorderLayout.NORTH);

        TarjetaRedondeada configPanel = new TarjetaRedondeada(
                new Color(28, 33, 42, 235),
                new Color(66, 76, 94)
        );
        configPanel.setLayout(new GridBagLayout());
        configPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblPerfil = new JLabel("Jugador / Perfil:");
        lblPerfil.setForeground(new Color(226, 232, 240));
        lblPerfil.setFont(new Font("SansSerif", Font.BOLD, 13));

        txtPerfilJugador.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnCargarPerfil = new JButton("Registrar");
        btnCargarPerfil.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnCargarPerfil.addActionListener(e -> registrarOCargarPerfil());

        JPanel panelPerfilCampo = new JPanel(new BorderLayout(6, 0));
        panelPerfilCampo.setOpaque(false);
        panelPerfilCampo.add(txtPerfilJugador, BorderLayout.CENTER);
        panelPerfilCampo.add(btnCargarPerfil, BorderLayout.EAST);

        lblStatsPerfil.setForeground(new Color(148, 163, 184));
        lblStatsPerfil.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JLabel lblCant = new JLabel("Cantidad de jugadores:");
        lblCant.setForeground(new Color(226, 232, 240));
        lblCant.setFont(new Font("SansSerif", Font.BOLD, 13));

        comboJugadores.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel lblColor = new JLabel("Tu color (en red):");
        lblColor.setForeground(new Color(226, 232, 240));
        lblColor.setFont(new Font("SansSerif", Font.BOLD, 13));

        comboColorLocal.setFont(new Font("SansSerif", Font.BOLD, 13));
        comboColorLocal.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ColorFicha) {
                    ColorFicha cf = (ColorFicha) value;
                    lbl.setText("●  " + cf.name());
                    lbl.setForeground(isSelected ? Color.WHITE : cf.colorSwing);
                }
                return lbl;
            }
        });

        comboJugadores.addActionListener(e -> actualizarPreview());
        comboColorLocal.addActionListener(e -> actualizarPreview());
        actualizarPreview();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.40;
        configPanel.add(lblPerfil, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.60;
        configPanel.add(panelPerfilCampo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 1.0;
        configPanel.add(lblStatsPerfil, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.40;
        configPanel.add(lblCant, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.60;
        configPanel.add(comboJugadores, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.40;
        configPanel.add(lblColor, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 0.60;
        configPanel.add(comboColorLocal, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 1.0;
        configPanel.add(previewColores, gbc);

        JPanel accionesPanel = new JPanel(new GridLayout(3, 1, 0, 12));
        accionesPanel.setOpaque(false);

        BotonParchis btnCrearWifi = new BotonParchis(
                "Crear Sala Wi-Fi / Hamachi",
                "Hospeda partida automática en tu red local",
                new Color(185, 28, 28),
                new Color(220, 38, 38)
        );
        BotonParchis btnUnirseWifi = new BotonParchis(
                "Buscar y Unirse por Wi-Fi",
                "Detecta salas activas por UDP sin escribir IP",
                new Color(29, 78, 216),
                new Color(37, 99, 235)
        );
        BotonParchis btnLocal = new BotonParchis(
                "Modo Local / Pizarra (1 Pantalla)",
                "Jueguen por turnos en esta misma ventana",
                new Color(21, 128, 61),
                new Color(22, 163, 74)
        );

        btnCrearWifi.addActionListener(e -> iniciarComoHost());
        btnUnirseWifi.addActionListener(e -> buscarYUnirse(btnUnirseWifi));
        btnLocal.addActionListener(e -> iniciarModoLocal());

        accionesPanel.add(btnCrearWifi);
        accionesPanel.add(btnUnirseWifi);
        accionesPanel.add(btnLocal);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(configPanel, BorderLayout.NORTH);
        centro.add(accionesPanel, BorderLayout.CENTER);

        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private String obtenerNombreJugador() {
        String raw = txtPerfilJugador.getText();
        if (raw == null || raw.trim().isEmpty()) {
            return "Jugador1";
        }
        return raw.trim();
    }

    private PerfilJugador registrarOCargarPerfil() {
        String nombre = obtenerNombreJugador();
        txtPerfilJugador.setText(nombre);
        lblStatsPerfil.setText("Perfil activo: " + nombre + " (guardado en MYSQL al finalizar partida)");
        return new PerfilJugador(0, nombre, 0, 0, 0);
    }

    private void actualizarPreview() {
        int cant = (Integer) comboJugadores.getSelectedItem();
        ColorFicha color = (ColorFicha) comboColorLocal.getSelectedItem();
        previewColores.actualizar(cant, color);
    }

    private List<ColorFicha> obtenerColoresActivos(ColorFicha colorObligatorio) {
        int cant = (Integer) comboJugadores.getSelectedItem();
        List<ColorFicha> activos = new ArrayList<>();
        if (colorObligatorio != null) {
            activos.add(colorObligatorio);
        }
        ColorFicha[] orden = new ColorFicha[]{
                ColorFicha.ROJO, ColorFicha.VERDE, ColorFicha.AMARILLO, ColorFicha.AZUL
        };
        for (ColorFicha c : orden) {
            if (activos.size() >= cant) break;
            if (!activos.contains(c)) {
                activos.add(c);
            }
        }
        return activos;
    }

    private ColorFicha buscarPrimerColorLibre(List<ColorFicha> ocupados) {
        for (ColorFicha c : ColorFicha.values()) {
            if (ocupados == null || !ocupados.contains(c)) {
                return c;
            }
        }
        return ColorFicha.ROJO;
    }

    private void iniciarModoLocal() {
        PerfilJugador perfil = registrarOCargarPerfil();
        ColorFicha inicial = (ColorFicha) comboColorLocal.getSelectedItem();
        EstadoJuego estado = new EstadoJuego(obtenerColoresActivos(inicial));
        estado.turnoIndex = 0;
        estado.nombreJugadorLocal = perfil.getNombre();
        estado.nombreSala = "Local";
        estado.modoJuego = "LOCAL";
        abrirPartida(estado, null, true);
    }

    private void iniciarComoHost() {
        PerfilJugador perfil = registrarOCargarPerfil();
        String nombreSala = JOptionPane.showInputDialog(this, "Nombre de la sala:", "Sala Parchís");
        if (nombreSala == null || nombreSala.trim().isEmpty()) {
            nombreSala = "Sala Parchís";
        } else {
            nombreSala = nombreSala.trim();
        }

        final String salaFinal = nombreSala;
        final int maxJug = (Integer) comboJugadores.getSelectedItem();
        final ColorFicha colorHost = (ColorFicha) comboColorLocal.getSelectedItem();
        final VentanaJuego[] ventanaPartidaRef = {null};

        VentanaSalaEspera salaEspera = new VentanaSalaEspera(
                salaFinal,
                perfil.getNombre(),
                maxJug,
                true,
                colorHost,
                conexion,
                () -> {
                    descubridor.detener();
                    conexion.cerrar();
                    gestorFirebase.cerrar();
                    new VentanaInicio().setVisible(true);
                },
                (estadoFinal, colorFinalHost) -> {
                    VentanaJuego vj = abrirPartida(estadoFinal, colorFinalHost, false);
                    ventanaPartidaRef[0] = vj;
                }
        );

        salaEspera.setVisible(true);
        dispose();

        conexion.setAlRecibirMensaje(msg -> {
            if (msg == null || msg.tipo == null) return;
            if (msg.tipo == GestorConexion.MensajeRed.Tipo.SOLICITAR_COLOR && msg.color != null) {
                List<ColorFicha> ocupados = salaEspera.getColoresOcupados();
                ColorFicha asignado = ocupados.contains(msg.color)
                        ? buscarPrimerColorLibre(ocupados)
                        : msg.color;

                salaEspera.registrarJugador("Jugador remoto", asignado, false);
                List<ColorFicha> actualizados = salaEspera.getColoresOcupados();
                conexion.enviarMensaje(new GestorConexion.MensajeRed(
                        GestorConexion.MensajeRed.Tipo.COLOR_ACEPTADO,
                        asignado,
                        actualizados,
                        null
                ));
            }
        });

        descubridor.iniciarRespuestaHost(
                salaFinal,
                PUERTO_JUEGO,
                log -> {
                    if (ventanaPartidaRef[0] != null) {
                        ventanaPartidaRef[0].mostrarLogRed(log);
                    }
                }
        );

        conexion.iniciarHost(
                PUERTO_JUEGO,
                estadoRemoto -> {
                    if (ventanaPartidaRef[0] != null) {
                        ventanaPartidaRef[0].recibirEstadoRemoto(estadoRemoto);
                    }
                },
                log -> {
                    if (ventanaPartidaRef[0] != null) {
                        ventanaPartidaRef[0].mostrarLogRed(log);
                    }
                }
        );
    }

    private void buscarYUnirse(JButton btnUnirse) {
        PerfilJugador perfil = registrarOCargarPerfil();
        btnUnirse.setEnabled(false);
        btnUnirse.setText("Buscando salas...");

        new Thread(() -> {
            List<DescubridorRed.HostEncontrado> hosts = DescubridorRed.buscarHosts(1800);
            SwingUtilities.invokeLater(() -> {
                btnUnirse.setEnabled(true);
                btnUnirse.setText("Buscar y Unirse por Wi-Fi");

                if (hosts.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "No se encontraron partidas en la red Wi-Fi / Hamachi."
                    );
                    return;
                }

                DescubridorRed.HostEncontrado elegido = (DescubridorRed.HostEncontrado) JOptionPane.showInputDialog(
                        this,
                        "Selecciona una partida encontrada:",
                        "Salas disponibles",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        hosts.toArray(),
                        hosts.get(0)
                );
                if (elegido == null) return;

                ColorFicha colorDeseado = (ColorFicha) comboColorLocal.getSelectedItem();
                final VentanaJuego[] ventanaPartidaRef = {null};

                VentanaSalaEspera salaEspera = new VentanaSalaEspera(
                        elegido.nombreSala,
                        perfil.getNombre(),
                        4,
                        false,
                        colorDeseado,
                        conexion,
                        () -> {
                            descubridor.detener();
                            conexion.cerrar();
                            gestorFirebase.cerrar();
                            new VentanaInicio().setVisible(true);
                        },
                        (estadoFinal, colorFinalCliente) -> {
                            VentanaJuego vj = abrirPartida(estadoFinal, colorFinalCliente, false);
                            ventanaPartidaRef[0] = vj;
                        }
                );

                salaEspera.setVisible(true);
                dispose();

                conexion.setAlRecibirMensaje(msg -> SwingUtilities.invokeLater(() -> {
                    if (msg == null || msg.tipo == null) return;

                    if (msg.tipo == GestorConexion.MensajeRed.Tipo.COLOR_RECHAZADO) {
                        List<VentanaSalaEspera.JugadorSala> list = new ArrayList<>();
                        if (msg.coloresOcupados != null) {
                            for (int i = 0; i < msg.coloresOcupados.size(); i++) {
                                ColorFicha cf = msg.coloresOcupados.get(i);
                                list.add(new VentanaSalaEspera.JugadorSala(i == 0 ? "Host" : "Ocupado", cf, i == 0));
                            }
                        }
                        salaEspera.actualizarListaJugadores(list);
                        JOptionPane.showMessageDialog(
                                salaEspera,
                                "El color " + msg.color.name() + " ya está ocupado. Elige otro color libre en la sala.",
                                "Color no disponible",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else if (msg.tipo == GestorConexion.MensajeRed.Tipo.COLOR_ACEPTADO) {
                        ColorFicha colorConfirmado = msg.color != null ? msg.color : salaEspera.getColorSeleccionadoLocal();
                        salaEspera.setColorSeleccionadoLocal(colorConfirmado);

                        List<VentanaSalaEspera.JugadorSala> list = new ArrayList<>();
                        if (msg.coloresOcupados != null) {
                            for (int i = 0; i < msg.coloresOcupados.size(); i++) {
                                ColorFicha cf = msg.coloresOcupados.get(i);
                                String etiqueta = (cf == colorConfirmado)
                                        ? perfil.getNombre() + " (Tú)"
                                        : (i == 0 ? "Host" : "Jugador " + (i + 1));
                                list.add(new VentanaSalaEspera.JugadorSala(etiqueta, cf, i == 0));
                            }
                        }
                        salaEspera.actualizarListaJugadores(list);

                        if (msg.estadoInicial != null && ventanaPartidaRef[0] == null) {
                            EstadoJuego estadoCliente = msg.estadoInicial;
                            estadoCliente.nombreJugadorLocal = perfil.getNombre();
                            estadoCliente.nombreSala = elegido.nombreSala;
                            estadoCliente.modoJuego = "CLIENTE";

                            salaEspera.dispose();
                            VentanaJuego vj = abrirPartida(estadoCliente, colorConfirmado, false);
                            ventanaPartidaRef[0] = vj;
                        }
                    }
                }));

                conexion.conectarCliente(
                        elegido.ip,
                        elegido.puerto,
                        estadoRemoto -> {
                            if (ventanaPartidaRef[0] != null) {
                                ventanaPartidaRef[0].recibirEstadoRemoto(estadoRemoto);
                            }
                        },
                        log -> {
                            if (ventanaPartidaRef[0] != null) {
                                ventanaPartidaRef[0].mostrarLogRed(log);
                            }
                        }
                );

                javax.swing.Timer timerSolicitud = new javax.swing.Timer(250, null);
                timerSolicitud.addActionListener(ev -> {
                    if (conexion.estaActivo()) {
                        timerSolicitud.stop();
                        conexion.enviarMensaje(new GestorConexion.MensajeRed(
                                GestorConexion.MensajeRed.Tipo.SOLICITAR_COLOR,
                                salaEspera.getColorSeleccionadoLocal(),
                                null,
                                null
                        ));
                    }
                });
                timerSolicitud.start();
            });
        }, "Buscar-Hosts-UI").start();
    }

    private VentanaJuego abrirPartida(EstadoJuego estado, ColorFicha colorLocal, boolean modoLocal) {
        VentanaJuego ventana = new VentanaJuego(
                estado,
                colorLocal,
                modoLocal,
                conexion,
                descubridor,
                () -> {
                    descubridor.detener();
                    conexion.cerrar();
                    gestorFirebase.cerrar();
                    new VentanaInicio().setVisible(true);
                }
        );
        ventana.setVisible(true);
        return ventana;
    }

    private static JComponent crearFichaMiniatura(Color color, int size) {
        return new JComponent() {
            {
                setPreferredSize(new Dimension(size, size));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(1, 1, size - 2, size - 2);
                g2.setColor(new Color(15, 23, 42));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(1, 1, size - 2, size - 2);
                g2.setColor(new Color(255, 255, 255, 115));
                g2.fillOval(size / 4, size / 5, size / 4, size / 4);
            }
        };
    }

    private static JComponent crearDadoMiniatura(int size) {
        return new JComponent() {
            {
                setPreferredSize(new Dimension(size, size));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(1, 1, size - 2, size - 2, 8, 8);
                g2.setColor(new Color(30, 41, 59));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, size - 2, size - 2, 8, 8);

                g2.setColor(new Color(185, 28, 28));
                int r = Math.max(3, size / 8);
                int c = size / 2 - r / 2;
                int lo = size / 4 - r / 2;
                int hi = (size * 3) / 4 - r / 2;
                g2.fillOval(lo, lo, r, r);
                g2.fillOval(hi, lo, r, r);
                g2.fillOval(c, c, r, r);
                g2.fillOval(lo, hi, r, r);
                g2.fillOval(hi, hi, r, r);
            }
        };
    }

    private static class PanelPreviewColores extends JPanel {
        PanelPreviewColores() {
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        }

        void actualizar(int cant, ColorFicha elegido) {
            removeAll();
            JLabel lbl = new JLabel("Activos:");
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lbl.setForeground(new Color(148, 163, 184));
            add(lbl);

            ColorFicha[] todos = new ColorFicha[]{
                    ColorFicha.ROJO, ColorFicha.VERDE, ColorFicha.AMARILLO, ColorFicha.AZUL
            };
            for (int i = 0; i < Math.min(cant, todos.length); i++) {
                ColorFicha c = todos[i];
                JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
                chip.setBackground(new Color(40, 47, 59));
                chip.setBorder(BorderFactory.createLineBorder(
                        c == elegido ? Color.YELLOW : new Color(71, 85, 105),
                        c == elegido ? 2 : 1
                ));
                chip.add(crearFichaMiniatura(c.colorSwing, 12));
                JLabel t = new JLabel(c.name() + (c == elegido ? " (Tú)" : ""));
                t.setFont(new Font("SansSerif", Font.BOLD, 11));
                t.setForeground(Color.WHITE);
                chip.add(t);
                add(chip);
            }

            revalidate();
            repaint();
        }
    }

    private static class PanelFondoParchis extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(16, 19, 26));
            g2.fillRect(0, 0, getWidth(), getHeight());

            int pad = 14;
            int box = 88;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f));

            g2.setColor(ColorFicha.ROJO.colorSwing);
            g2.fillRoundRect(pad, pad, box, box, 16, 16);

            g2.setColor(ColorFicha.VERDE.colorSwing);
            g2.fillRoundRect(getWidth() - box - pad, pad, box, box, 16, 16);

            g2.setColor(ColorFicha.AMARILLO.colorSwing);
            g2.fillRoundRect(getWidth() - box - pad, getHeight() - box - pad, box, box, 16, 16);

            g2.setColor(ColorFicha.AZUL.colorSwing);
            g2.fillRoundRect(pad, getHeight() - box - pad, box, box, 16, 16);

            g2.setComposite(AlphaComposite.SrcOver);
        }
    }

    private static class TarjetaRedondeada extends JPanel {
        private final Color fondo;
        private final Color borde;

        TarjetaRedondeada(Color fondo, Color borde) {
            this.fondo = fondo;
            this.borde = borde;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape s = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(fondo);
            g2.fill(s);
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(s);
            super.paintComponent(g);
        }
    }

    private static class BotonParchis extends JButton {
        private final String titulo;
        private final String subtitulo;
        private final Color base;
        private final Color hoverColor;
        private boolean hover = false;

        BotonParchis(String titulo, String subtitulo, Color base, Color hoverColor) {
            super(titulo);
            this.titulo = titulo;
            this.subtitulo = subtitulo;
            this.base = base;
            this.hoverColor = hoverColor;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = !isEnabled() ? new Color(71, 85, 105) : (hover ? hoverColor : base);
            Shape s = new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
            g2.setColor(fill);
            g2.fill(s);

            g2.setColor(hover ? new Color(255, 255, 255, 115) : new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(s);

            String textoPrincipal = isEnabled() ? titulo : getText();
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm1 = g2.getFontMetrics();
            int x1 = (getWidth() - fm1.stringWidth(textoPrincipal)) / 2;
            int y1 = getHeight() / 2 - 2;
            g2.drawString(textoPrincipal, x1, y1);

            g2.setColor(new Color(241, 245, 249, 210));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            FontMetrics fm2 = g2.getFontMetrics();
            int x2 = (getWidth() - fm2.stringWidth(subtitulo)) / 2;
            int y2 = y1 + 18;
            g2.drawString(subtitulo, x2, y2);
        }
    }
}