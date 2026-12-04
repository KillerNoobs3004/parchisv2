package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.*;
import com.mycompany.parchisfuncional.red.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class VentanaMenu extends JFrame {
    public static final int PUERTO_JUEGO = 50505;

    private final GestorConexion conexion = new GestorConexion();
    private final DescubridorRed descubridor = new DescubridorRed();

    private final JComboBox<Integer> comboJugadores = new JComboBox<>(new Integer[]{2, 3, 4});
    private final JComboBox<ColorFicha> comboColorLocal = new JComboBox<>(ColorFicha.values());

    public VentanaMenu() {
        setTitle("Parchís - Menú Principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 410);
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout(14, 14));
        raiz.setBackground(new Color(24, 27, 33));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        // Encabezado
        JLabel titulo = new JLabel("PARCHÍS MULTIPLAYER", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Red automática Wi-Fi / Hamachi sin escribir IP o Modo Local", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(175, 185, 200));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        header.add(titulo);
        header.add(subtitulo);
        raiz.add(header, BorderLayout.NORTH);

        // Panel central de configuración
        JPanel configPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        configPanel.setBackground(new Color(34, 38, 46));
        configPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 68, 82)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel lblCant = crearEtiqueta("Cantidad de jugadores:");
        JLabel lblColor = crearEtiqueta("Tu color (en red):");

        configPanel.add(lblCant);
        configPanel.add(comboJugadores);
        configPanel.add(lblColor);
        configPanel.add(comboColorLocal);

        // Panel de acciones principales
        JPanel accionesPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        accionesPanel.setOpaque(false);

        JButton btnCrearWifi = new JButton("Crear Sala Wi-Fi / Hamachi");
        JButton btnUnirseWifi = new JButton("Buscar y Unirse por Wi-Fi");
        JButton btnLocal = new JButton("Modo Local / Pizarra (1 Pantalla)");

        estiloBotonPrimario(btnCrearWifi, new Color(37, 99, 235));
        estiloBotonPrimario(btnUnirseWifi, new Color(16, 185, 129));
        estiloBotonPrimario(btnLocal, new Color(75, 85, 99));

        btnCrearWifi.addActionListener(e -> iniciarComoHost());
        btnUnirseWifi.addActionListener(e -> buscarYUnirse(btnUnirseWifi));
        btnLocal.addActionListener(e -> iniciarModoLocal());

        accionesPanel.add(btnCrearWifi);
        accionesPanel.add(btnUnirseWifi);
        accionesPanel.add(btnLocal);

        JPanel centro = new JPanel(new BorderLayout(12, 12));
        centro.setOpaque(false);
        centro.add(configPanel, BorderLayout.NORTH);
        centro.add(accionesPanel, BorderLayout.CENTER);

        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private List<ColorFicha> obtenerColoresActivos() {
        int cant = (Integer) comboJugadores.getSelectedItem();
        List<ColorFicha> todos = Arrays.asList(ColorFicha.values());
        return new ArrayList<>(todos.subList(0, cant));
    }

    private void iniciarModoLocal() {
        EstadoJuego estado = new EstadoJuego(obtenerColoresActivos());
        estado.modoJuego = "LOCAL";
        estado.nombreSala = "Local";
        abrirPartida(estado, null, true);
    }

    private void iniciarComoHost() {
        String nombreSala = JOptionPane.showInputDialog(this, "Nombre de la sala:", "Sala Parchís");
        if (nombreSala == null || nombreSala.isBlank()) {
            nombreSala = "Sala Parchís";
        } else {
            nombreSala = nombreSala.trim();
        }

        List<ColorFicha> activos = obtenerColoresActivos();
        ColorFicha colorHost = (ColorFicha) comboColorLocal.getSelectedItem();
        if (!activos.contains(colorHost)) {
            activos.set(0, colorHost);
        }

        EstadoJuego estado = new EstadoJuego(activos);
        estado.modoJuego = "HOST";
        estado.nombreSala = nombreSala;
        VentanaJuego ventana = abrirPartida(estado, colorHost, false);

        descubridor.iniciarRespuestaHost(nombreSala, PUERTO_JUEGO, ventana::mostrarLogRed);
        conexion.iniciarHost(
                PUERTO_JUEGO,
                ventana::recibirEstadoRemoto,
                ventana::mostrarLogRed,
                () -> conexion.enviarEstado(estado)
        );
    }

    private void buscarYUnirse(JButton btnUnirse) {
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

                ColorFicha colorCliente = (ColorFicha) comboColorLocal.getSelectedItem();
                EstadoJuego estadoInicial = new EstadoJuego(obtenerColoresActivos());
                estadoInicial.modoJuego = "CLIENTE";
                estadoInicial.nombreSala = elegido.nombreSala;
                VentanaJuego ventana = abrirPartida(estadoInicial, colorCliente, false);

                conexion.conectarCliente(
                        elegido.ip,
                        elegido.puerto,
                        ventana::recibirEstadoRemoto,
                        ventana::mostrarLogRed
                );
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
                    new VentanaMenu().setVisible(true);
                }
        );
        ventana.setVisible(true);
        dispose();
        return ventana;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        return l;
    }

    private void estiloBotonPrimario(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
    }
}