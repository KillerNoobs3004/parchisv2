package com.mycompany.parchisfuncional.ui;

import com.mycompany.parchisfuncional.modelo.*;
import com.mycompany.parchisfuncional.persistencia.*;
import com.mycompany.parchisfuncional.red.*;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.*;

public class VentanaJuego extends JFrame {
    private static final int MS_POR_CASILLA = 130;
    private static final int MAX_MOVIMIENTOS_HISTORIAL = 8;

    private EstadoJuego estado;
    private ColorFicha colorLocal;
    private final boolean modoLocal;
    private final GestorConexion conexion;
    private final DescubridorRed descubridor;
    private final GestorEstadisticasFirebase gestorFirebase = new GestorEstadisticasFirebase();
    private final Runnable alVolverMenu;

    private final PanelTablero panelTablero;
    private final PanelDado panelDado;
    private final JLabel lblTurno;
    private final JLabel lblRol;
    private final JLabel lblEstado;
    private final JTextArea txtHistorial;
    private final JButton btnDado;
    private final JButton[] botonesFichas = new JButton[4];

    private final Deque<String> historialMovimientos = new ArrayDeque<>();
    private String ultimoEventoRegistrado = null;
    private volatile boolean animando = false;

    public VentanaJuego(
            EstadoJuego estadoInicial,
            ColorFicha colorLocal,
            boolean modoLocal,
            GestorConexion conexion,
            DescubridorRed descubridor,
            Runnable alVolverMenu
    ) {
        this.estado = estadoInicial;
        this.colorLocal = colorLocal;
        this.modoLocal = modoLocal;
        this.conexion = conexion;
        this.descubridor = descubridor;
        this.alVolverMenu = alVolverMenu;

        setTitle("Parchís - Partida (" + estado.jugadores.size() + " jugadores)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(24, 27, 33));

        panelTablero = new PanelTablero(estado, this::procesarClicFicha);
        add(panelTablero, BorderLayout.CENTER);

        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(new Color(34, 38, 46));
        lateral.setPreferredSize(new Dimension(280, 740));
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        lblRol = new JLabel(textoRol());
        lblRol.setForeground(new Color(175, 185, 200));
        lblRol.setFont(new Font("SansSerif", Font.BOLD, 13));

        lblTurno = new JLabel();
        lblTurno.setFont(new Font("SansSerif", Font.BOLD, 18));

        panelDado = new PanelDado();
        panelDado.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnDado = new JButton("Lanzar dado");
        btnDado.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnDado.setFocusPainted(false);
        btnDado.setMaximumSize(new Dimension(248, 42));

        lblEstado = new JLabel("<html>" + estado.mensaje + "</html>");
        lblEstado.setForeground(new Color(220, 226, 235));
        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel lblTituloHistorial = new JLabel("Últimos movimientos");
        lblTituloHistorial.setForeground(new Color(175, 185, 200));
        lblTituloHistorial.setFont(new Font("SansSerif", Font.BOLD, 13));

        txtHistorial = new JTextArea(7, 22);
        txtHistorial.setEditable(false);
        txtHistorial.setLineWrap(true);
        txtHistorial.setWrapStyleWord(true);
        txtHistorial.setBackground(new Color(24, 27, 33));
        txtHistorial.setForeground(new Color(215, 222, 232));
        txtHistorial.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtHistorial.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scrollHistorial = new JScrollPane(txtHistorial);
        scrollHistorial.setMaximumSize(new Dimension(248, 155));
        scrollHistorial.setPreferredSize(new Dimension(248, 145));
        scrollHistorial.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollHistorial.setBorder(BorderFactory.createLineBorder(new Color(55, 62, 75)));

        JLabel lblTituloFichas = new JLabel("Mover ficha");
        lblTituloFichas.setForeground(new Color(175, 185, 200));
        lblTituloFichas.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panelBotonesFichas = new JPanel(new GridLayout(2, 2, 8, 8));
        panelBotonesFichas.setOpaque(false);
        panelBotonesFichas.setMaximumSize(new Dimension(248, 84));
        panelBotonesFichas.setPreferredSize(new Dimension(248, 80));
        panelBotonesFichas.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (int i = 0; i < 4; i++) {
            final int indiceFicha = i;
            JButton btnFicha = new JButton("Ficha " + (i + 1));
            btnFicha.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnFicha.setFocusPainted(false);
            btnFicha.setEnabled(false);
            btnFicha.addActionListener(e -> seleccionarFichaDesdeBoton(indiceFicha));
            botonesFichas[i] = btnFicha;
            panelBotonesFichas.add(btnFicha);
        }

        JButton btnMenu = new JButton("Volver al Menú");
        btnMenu.setMaximumSize(new Dimension(248, 36));
        btnMenu.setFocusPainted(false);

        lateral.add(lblRol);
        lateral.add(Box.createVerticalStrut(8));
        lateral.add(lblTurno);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(panelDado);
        lateral.add(Box.createVerticalStrut(10));
        lateral.add(btnDado);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(lblEstado);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(lblTituloHistorial);
        lateral.add(Box.createVerticalStrut(4));
        lateral.add(scrollHistorial);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(lblTituloFichas);
        lateral.add(Box.createVerticalStrut(6));
        lateral.add(panelBotonesFichas);
        lateral.add(Box.createVerticalGlue());
        lateral.add(btnMenu);

        add(lateral, BorderLayout.EAST);

        btnDado.addActionListener(e -> lanzarDado());
        btnMenu.addActionListener(e -> abandonarPartida());

        if (!modoLocal && this.conexion != null) {
            this.conexion.setAlDesconectar(() -> SwingUtilities.invokeLater(() -> {
                if (estado != null && estado.ganador == null && !estado.partidaAbandonada) {
                    manejarDesconexionRemota(colorLocal);
                }
            }));
        }

        if (estado.mensaje != null && !estado.mensaje.isBlank()) {
            registrarEnHistorial(estado.mensaje);
        }
        actualizarInterfaz();
        pack();
        setLocationRelativeTo(null);
    }

    private void seleccionarFichaDesdeBoton(int indiceFicha) {
        if (estado == null) return;
        ColorFicha actual = estado.getJugadorActual();
        List<Ficha> propias = estado.fichasPorColor.get(actual);
        if (propias == null || indiceFicha < 0 || indiceFicha >= propias.size()) {
            return;
        }
        procesarClicFicha(propias.get(indiceFicha));
    }

    private String textoRol() {
        if (modoLocal) {
            return "Modo: Local (" + estado.jugadores.size() + " turnos)";
        }
        String c = colorLocal != null ? colorLocal.name() : "N/A";
        return "Tu color: " + c + " (" + estado.modoJuego + ")";
    }

    public void setColorLocal(ColorFicha nuevoColor) {
        if (nuevoColor != null) {
            this.colorLocal = nuevoColor;
            if (lblRol != null) {
                lblRol.setText(textoRol());
            }
            actualizarInterfaz();
        }
    }

    private void establecerMensaje(String msg) {
        if (msg == null || msg.isBlank()) return;
        estado.mensaje = msg;
        registrarEnHistorial(msg);
    }

    private void registrarEnHistorial(String msg) {
        String limpio = msg.replaceAll("<[^>]*>", "").trim();
        if (limpio.isEmpty() || limpio.equals(ultimoEventoRegistrado)) return;
        ultimoEventoRegistrado = limpio;

        if (historialMovimientos.size() >= MAX_MOVIMIENTOS_HISTORIAL) {
            historialMovimientos.removeFirst();
        }
        historialMovimientos.addLast(limpio);

        StringBuilder sb = new StringBuilder();
        int idx = 1;
        for (String item : historialMovimientos) {
            if (idx > 1) sb.append("\n");
            sb.append(idx++).append(". ").append(item);
        }
        txtHistorial.setText(sb.toString());
        txtHistorial.setCaretPosition(txtHistorial.getDocument().getLength());
    }

    private int obtenerPasosActuales() {
        if (estado == null) return 0;
        return estado.pasosExtraPendientes > 0 ? estado.pasosExtraPendientes : estado.ultimoDado;
    }

    private boolean hostTieneRivalListo() {
        if (modoLocal || estado == null) return true;
        if (!"HOST".equalsIgnoreCase(estado.modoJuego)) return true;
        boolean conectado = conexion != null && conexion.estaActivo();
        return conectado && estado.jugadores.size() >= 2;
    }

    private void manejarDesconexionRemota(ColorFicha colorQueSalio) {
        if (estado == null || estado.jugadores.isEmpty()) return;

        if (estado.jugadores.size() <= 2) {
            estado.partidaAbandonada = true;
            if (estado.ganador == null && colorLocal != null && colorQueSalio != colorLocal) {
                estado.ganador = colorLocal;
            }
            establecerMensaje("El rival abandonó la partida de 2 jugadores. La partida ha terminado.");
            registrarEstadisticasSiCorresponde();
            actualizarInterfaz();
            JOptionPane.showMessageDialog(
                    this,
                    "La partida de 2 jugadores ha finalizado porque el otro jugador abandonó.",
                    "Partida terminada",
                    JOptionPane.INFORMATION_MESSAGE
            );
            abandonarPartida();
            return;
        }

        if (colorQueSalio != null) {
            eliminarJugadorDePartida(colorQueSalio);
            establecerMensaje("El jugador " + colorQueSalio.name() + " abandonó. Sus fichas fueron retiradas.");
            sincronizarYRefrescar();
        }
    }

    private void eliminarJugadorDePartida(ColorFicha colorSaliente) {
        if (estado == null || colorSaliente == null) return;
        estado.fichasPorColor.remove(colorSaliente);
        estado.jugadores.remove(colorSaliente);
        if (!estado.jugadores.isEmpty()) {
            estado.turnoIndex = Math.floorMod(estado.turnoIndex, estado.jugadores.size());
        }
        if (estado.jugadores.size() == 1 && estado.ganador == null) {
            estado.ganador = estado.jugadores.get(0);
            registrarEstadisticasSiCorresponde();
        }
    }

    private void abandonarPartida() {
        if (estado != null && estado.ganador == null) {
            estado.partidaAbandonada = true;
        }
        if (!modoLocal && conexion != null && colorLocal != null && estado != null && estado.jugadores.size() >= 3) {
            conexion.enviarMensaje(new GestorConexion.MensajeRed(
                    GestorConexion.MensajeRed.Tipo.JUGADOR_ABANDONO,
                    colorLocal,
                    estado.jugadores,
                    estado
            ));
        }
        if (descubridor != null) {
            descubridor.detener();
        }
        if (conexion != null) {
            conexion.cerrar();
        }
        gestorFirebase.cerrar();
        dispose();
        if (alVolverMenu != null) {
            alVolverMenu.run();
        }
    }

    private boolean esMiTurno() {
        if (animando || estado == null || estado.ganador != null || estado.partidaAbandonada) return false;
        if (estado.jugadores.isEmpty()) return false;
        if (modoLocal) return true;
        if ("HOST".equalsIgnoreCase(estado.modoJuego) && !hostTieneRivalListo()) {
            return false;
        }
        return colorLocal != null && estado.getJugadorActual() == colorLocal;
    }

    private void lanzarDado() {
        if (!esMiTurno() || estado.esperandoMovimiento || estado.pasosExtraPendientes > 0) return;

        int valor = ThreadLocalRandom.current().nextInt(1, 7);
        estado.ultimoDado = valor;
        ColorFicha actual = estado.getJugadorActual();

        if (valor == 6) {
            estado.seisConsecutivos++;
            if (estado.seisConsecutivos >= 3) {
                aplicarPenalizacionTripleSeis(actual);
                sincronizarYRefrescar();
                return;
            }
        } else {
            estado.seisConsecutivos = 0;
        }

        List<Ficha> validas = ReglasParchis.obtenerFichasValidas(estado, valor);
        if (validas.isEmpty()) {
            estado.esperandoMovimiento = false;
            if (valor == 6) {
                establecerMensaje(actual.name() + " sacó 6 sin jugadas válidas. Vuelve a tirar.");
            } else {
                establecerMensaje(actual.name() + " sacó " + valor + " y no tiene movimientos válidos.");
                estado.siguienteTurno();
            }
            sincronizarYRefrescar();
            return;
        }

        if (validas.size() == 1) {
            ejecutarMovimiento(validas.get(0), valor, false);
        } else {
            estado.esperandoMovimiento = true;
            establecerMensaje(actual.name() + " sacó " + valor + ". Elige una ficha.");
            sincronizarYRefrescar();
        }
    }

    private void procesarClicFicha(Ficha ficha) {
        if (ficha == null || estado == null) return;

        if (!esMiTurno()) {
            ColorFicha actual = estado.getJugadorActual();
            lblEstado.setText("<html>No es tu turno (tu color: "
                    + (colorLocal != null ? colorLocal.name() : "N/A")
                    + ", turno actual: " + (actual != null ? actual.name() : "N/A") + ").</html>");
            return;
        }

        if (ficha.color != estado.getJugadorActual()) {
            lblEstado.setText("<html>Solo puedes mover fichas de " + estado.getJugadorActual().name() + ".</html>");
            return;
        }

        boolean esBono = estado.pasosExtraPendientes > 0;
        if (!esBono && !estado.esperandoMovimiento) return;

        int pasos = esBono ? estado.pasosExtraPendientes : estado.ultimoDado;
        if (!ReglasParchis.esMovimientoValido(estado, ficha, pasos)) {
            lblEstado.setText("<html>Esa ficha no puede moverse " + pasos + " casillas.</html>");
            return;
        }

        ejecutarMovimiento(ficha, pasos, esBono);
    }

    private void ejecutarMovimiento(Ficha ficha, int pasos, boolean esBono) {
        ColorFicha actual = ficha.color;
        estado.pasosExtraPendientes = 0;
        estado.esperandoMovimiento = false;
        btnDado.setEnabled(false);
        panelTablero.setPuedeMover(false, 0);
        actualizarBotonesFichas(false, 0);

        if (ficha.enCasa()) {
            ficha.posicion = ficha.getCasillaSalida();
            ficha.pasosRecorridos = 1;
            estado.ultimaFichaMovida = ficha;
            establecerMensaje(actual.name() + " sacó ficha a la casilla " + (ficha.posicion + 1) + ".");
            panelTablero.repaint();
            finalizarMovimiento(actual, ficha, esBono);
            return;
        }

        Integer destino = ReglasParchis.simularDestino(estado, ficha, pasos);
        if (destino == null) {
            estado.esperandoMovimiento = true;
            lblEstado.setText("<html>Movimiento no válido para esa ficha.</html>");
            actualizarInterfaz();
            return;
        }

        animando = true;
        int giro = ficha.getCasillaEntradaPasillo();
        int[] restantes = {pasos};

        Timer timerAvance = new Timer(MS_POR_CASILLA, null);
        timerAvance.addActionListener(ev -> {
            if (restantes[0] <= 0) {
                timerAvance.stop();
                estado.ultimaFichaMovida = ficha;
                establecerMensaje(actual.name() + " avanzó " + pasos + " casillas.");
                panelTablero.repaint();
                resolverTrasAvance(actual, ficha, esBono);
                return;
            }

            if (ficha.posicion >= ReglasParchis.PASILLO_INICIO && ficha.posicion < ReglasParchis.PASILLO_FIN) {
                ficha.posicion++;
            } else if (ficha.posicion == ReglasParchis.PASILLO_FIN) {
                ficha.posicion = ReglasParchis.META_POSICION;
            } else if (ficha.posicion == giro) {
                ficha.posicion = ReglasParchis.PASILLO_INICIO;
            } else {
                ficha.posicion = (ficha.posicion + 1) % 68;
            }

            ficha.pasosRecorridos++;
            restantes[0]--;
            panelTablero.repaint();
        });
        timerAvance.start();
    }

    private void resolverTrasAvance(ColorFicha actual, Ficha ficha, boolean esBono) {
        if (ficha.enMeta()) {
            animando = false;
            ReglasParchis.verificarVictoria(estado, actual);
            if (estado.ganador != null) {
                registrarEstadisticasSiCorresponde();
                sincronizarYRefrescar();
                return;
            }
            if (!ReglasParchis.obtenerFichasValidas(estado, 10).isEmpty()) {
                estado.pasosExtraPendientes = 10;
                estado.esperandoMovimiento = true;
                establecerMensaje("¡" + actual.name() + " metió ficha al centro! Gana +10 pasos.");
                sincronizarYRefrescar();
                return;
            }
            establecerMensaje("¡" + actual.name() + " metió ficha al centro!");
            finalizarMovimiento(actual, ficha, esBono);
            return;
        }

        if (ficha.enPista()) {
            Ficha capturada = ReglasParchis.buscarRivalCapturable(estado, ficha);
            if (capturada != null) {
                animarRegresoACasa(capturada, () -> {
                    animando = false;
                    if (actual == colorLocal || modoLocal) {
                        estado.capturasRealizadas++;
                    }
                    if (!ReglasParchis.obtenerFichasValidas(estado, 20).isEmpty()) {
                        estado.pasosExtraPendientes = 20;
                        estado.esperandoMovimiento = true;
                        establecerMensaje("¡Captura a " + capturada.color.name() + "! Gana +20 pasos.");
                        sincronizarYRefrescar();
                        return;
                    }
                    establecerMensaje("¡Captura a " + capturada.color.name() + "!");
                    finalizarMovimiento(actual, ficha, esBono);
                });
                return;
            }
        }

        animando = false;
        finalizarMovimiento(actual, ficha, esBono);
    }

    private void animarRegresoACasa(Ficha capturada, Runnable alTerminar) {
        int salidaRival = capturada.getCasillaSalida();
        establecerMensaje("¡Captura! " + capturada.color.name() + " regresa a casa...");
        panelTablero.repaint();

        Timer timerRegreso = new Timer(Math.max(55, MS_POR_CASILLA / 2), null);
        timerRegreso.addActionListener(ev -> {
            if (capturada.posicion == salidaRival || capturada.posicion < 0) {
                timerRegreso.stop();
                capturada.posicion = -1;
                capturada.pasosRecorridos = 0;
                panelTablero.repaint();
                alTerminar.run();
                return;
            }
            capturada.posicion = Math.floorMod(capturada.posicion - 1, 68);
            panelTablero.repaint();
        });
        timerRegreso.start();
    }

    private void finalizarMovimiento(ColorFicha actual, Ficha ficha, boolean esBono) {
        if (!esBono && estado.ultimoDado == 6 && ficha.color == actual) {
            estado.esperandoMovimiento = false;
            establecerMensaje(actual.name() + " sacó 6 y vuelve a tirar.");
        } else {
            estado.siguienteTurno();
        }
        sincronizarYRefrescar();
    }

    private void aplicarPenalizacionTripleSeis(ColorFicha actual) {
        Ficha penalizada = estado.ultimaFichaMovida;
        if (penalizada != null && penalizada.color == actual && !penalizada.enPasillo() && !penalizada.enMeta()) {
            penalizada.posicion = -1;
            penalizada.pasosRecorridos = 0;
            establecerMensaje("¡Tres 6 seguidos! Regresa la última ficha de " + actual.name() + ".");
        } else {
            establecerMensaje("¡Tres 6 seguidos! " + actual.name() + " pierde el turno.");
        }
        estado.esperandoMovimiento = false;
        estado.pasosExtraPendientes = 0;
        estado.siguienteTurno();
    }

    private void registrarEstadisticasSiCorresponde() {
        if (estado == null || estado.ganador == null || estado.estadisticasRegistradas) {
            return;
        }
        estado.estadisticasRegistradas = true;

        boolean ganoLocal = modoLocal
                ? true
                : (colorLocal != null && estado.ganador == colorLocal);

        List<String> listaJugadores = new ArrayList<>();
        for (ColorFicha cf : estado.jugadores) {
            listaJugadores.add(cf.name());
        }

        String ganadorNombre = ganoLocal
                ? estado.nombreJugadorLocal
                : estado.ganador.name();

        new Thread(() -> {
            boolean guardado = gestorFirebase.registrarResultadoPartida(
                    estado.nombreJugadorLocal,
                    ganoLocal,
                    estado.capturasRealizadas,
                    estado.modoJuego,
                    estado.nombreSala,
                    ganadorNombre,
                    estado.ganador.name(),
                    listaJugadores
            );
            SwingUtilities.invokeLater(() -> {
                if (guardado) {
                    establecerMensaje(estado.mensaje + " (Guardado en MYSQL)");
                } else {
                    establecerMensaje(estado.mensaje + " (Sin guardar en )");
                }
                actualizarInterfaz();
            });
        }, "Firebase-Save").start();
    }

    public void recibirEstadoRemoto(EstadoJuego nuevoEstado) {
        SwingUtilities.invokeLater(() -> {
            if (nuevoEstado == null) return;

            String jugadorLocal = estado != null ? estado.nombreJugadorLocal : "Jugador";
            String sala = estado != null ? estado.nombreSala : "Sala";
            String modo = estado != null ? estado.modoJuego : ("HOST".equalsIgnoreCase(nuevoEstado.modoJuego) ? "CLIENTE" : "HOST");
            int capturas = estado != null ? estado.capturasRealizadas : 0;
            boolean yaRegistrado = estado != null && estado.estadisticasRegistradas;

            Ficha fichaMovidaRemota = buscarFichaQueAvanzo(this.estado, nuevoEstado);
            int pasosRemotos = calcularPasosRemotos(this.estado, nuevoEstado, fichaMovidaRemota);

            this.estado = nuevoEstado;
            this.estado.nombreJugadorLocal = jugadorLocal;
            this.estado.nombreSala = sala;
            this.estado.modoJuego = modo;
            this.estado.capturasRealizadas = capturas;
            this.estado.estadisticasRegistradas = yaRegistrado;

            if (this.estado.mensaje != null && !this.estado.mensaje.isBlank()) {
                registrarEnHistorial(this.estado.mensaje);
            }

            if (fichaMovidaRemota != null && pasosRemotos > 0 && !animando) {
                animarMovimientoRemoto(fichaMovidaRemota, pasosRemotos);
            } else {
                if (this.estado.ganador != null && !this.estado.estadisticasRegistradas) {
                    registrarEstadisticasSiCorresponde();
                }
                actualizarInterfaz();
            }
        });
    }

    private Ficha buscarFichaQueAvanzo(EstadoJuego anterior, EstadoJuego nuevo) {
        if (anterior == null || nuevo == null || nuevo.ultimaFichaMovida == null) return null;
        ColorFicha c = nuevo.ultimaFichaMovida.color;
        int id = nuevo.ultimaFichaMovida.id;
        List<Ficha> prevList = anterior.fichasPorColor.get(c);
        List<Ficha> nextList = nuevo.fichasPorColor.get(c);
        if (prevList == null || nextList == null) return null;

        Ficha prevF = null;
        Ficha nextF = null;
        for (Ficha f : prevList) {
            if (f.id == id) prevF = f;
        }
        for (Ficha f : nextList) {
            if (f.id == id) nextF = f;
        }
        if (prevF == null || nextF == null) return null;
        if (prevF.enCasa() || nextF.enCasa()) return null;
        if (nextF.posicion != prevF.posicion) {
            return nextF;
        }
        return null;
    }

    private int calcularPasosRemotos(EstadoJuego anterior, EstadoJuego nuevo, Ficha fichaMovida) {
        if (anterior == null || nuevo == null || fichaMovida == null) return 0;
        List<Ficha> prevList = anterior.fichasPorColor.get(fichaMovida.color);
        if (prevList == null) return 0;
        for (Ficha f : prevList) {
            if (f.id == fichaMovida.id) {
                if (f.posicion == fichaMovida.posicion) return 0;
                if (nuevo.ultimoDado > 0) {
                    return nuevo.ultimoDado;
                }
                return Math.max(1, Math.abs(fichaMovida.posicion - f.posicion));
            }
        }
        return 0;
    }

    private void animarMovimientoRemoto(Ficha fichaDestino, int pasos) {
        animando = true;
        int destinoFinal = fichaDestino.posicion;

        int inicioPos = retrocederPasos(destinoFinal, fichaDestino.color, pasos);
        fichaDestino.posicion = inicioPos;
        panelTablero.setEstado(estado);
        panelTablero.repaint();

        int giro = fichaDestino.getCasillaEntradaPasillo();
        int[] restantes = {pasos};

        Timer timer = new Timer(MS_POR_CASILLA, null);
        timer.addActionListener(ev -> {
            if (restantes[0] <= 0) {
                timer.stop();
                fichaDestino.posicion = destinoFinal;
                animando = false;
                if (estado.ganador != null && !estado.estadisticasRegistradas) {
                    registrarEstadisticasSiCorresponde();
                }
                actualizarInterfaz();
                return;
            }
            if (fichaDestino.posicion >= ReglasParchis.PASILLO_INICIO && fichaDestino.posicion < ReglasParchis.PASILLO_FIN) {
                fichaDestino.posicion++;
            } else if (fichaDestino.posicion == ReglasParchis.PASILLO_FIN) {
                fichaDestino.posicion = ReglasParchis.META_POSICION;
            } else if (fichaDestino.posicion == giro) {
                fichaDestino.posicion = ReglasParchis.PASILLO_INICIO;
            } else {
                fichaDestino.posicion = (fichaDestino.posicion + 1) % 68;
            }
            restantes[0]--;
            panelTablero.repaint();
        });
        timer.start();
    }

    private int retrocederPasos(int posActual, ColorFicha color, int pasos) {
        int pos = posActual;
        int giro = color.casillaEntradaPasillo;
        for (int i = 0; i < pasos; i++) {
            if (pos == ReglasParchis.META_POSICION) {
                pos = ReglasParchis.PASILLO_FIN;
            } else if (pos > ReglasParchis.PASILLO_INICIO && pos <= ReglasParchis.PASILLO_FIN) {
                pos--;
            } else if (pos == ReglasParchis.PASILLO_INICIO) {
                pos = giro;
            } else {
                pos = Math.floorMod(pos - 1, 68);
            }
        }
        return pos;
    }

    public void mostrarLogRed(String msg) {
        SwingUtilities.invokeLater(() -> {
            if (estado != null && estado.ganador == null) {
                lblEstado.setText("<html>" + msg + "</html>");
            }
        });
    }

    private void sincronizarYRefrescar() {
        actualizarInterfaz();
        if (!modoLocal && conexion != null) {
            conexion.enviarEstado(estado);
        }
    }

    private void actualizarBotonesFichas(boolean puedeMoverFichas, int pasosAct) {
        ColorFicha actual = estado != null ? estado.getJugadorActual() : null;
        List<Ficha> propias = actual != null ? estado.fichasPorColor.get(actual) : null;

        for (int i = 0; i < botonesFichas.length; i++) {
            JButton btn = botonesFichas[i];
            Ficha f = (propias != null && i < propias.size()) ? propias.get(i) : null;

            boolean valida = puedeMoverFichas && f != null && pasosAct > 0
                    && ReglasParchis.esMovimientoValido(estado, f, pasosAct);

            String estadoCorto = "";
            if (f != null) {
                if (f.enCasa()) estadoCorto = " (Casa)";
                else if (f.enMeta()) estadoCorto = " (Meta)";
                else if (f.enPasillo()) estadoCorto = " (P" + (f.posicion - 99) + ")";
                else estadoCorto = " (C" + (f.posicion + 1) + ")";
            }

            btn.setText("F" + (i + 1) + estadoCorto);
            btn.setEnabled(valida);

            if (valida) {
                btn.setBackground(new Color(250, 204, 21));
                btn.setForeground(new Color(20, 24, 31));
                btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            } else {
                btn.setBackground(new Color(55, 62, 75));
                btn.setForeground(new Color(170, 180, 195));
                btn.setBorder(BorderFactory.createLineBorder(new Color(75, 85, 100), 1));
            }
        }
    }

    private void actualizarInterfaz() {
        setTitle("Parchís - Partida (" + estado.jugadores.size() + " jugadores)");
        lblRol.setText(textoRol());
        panelTablero.setEstado(estado);
        panelDado.setValor(estado.ultimoDado);

        ColorFicha actual = estado.getJugadorActual();
        lblTurno.setText("Turno: " + actual.name());
        lblTurno.setForeground(actual == ColorFicha.AMARILLO ? new Color(250, 204, 21) : actual.colorSwing);
        lblEstado.setText("<html>" + estado.mensaje + "</html>");

        boolean turnoPropio = esMiTurno();
        boolean bloqueadoPorEleccion = estado.esperandoMovimiento || estado.pasosExtraPendientes > 0;
        boolean esperandoRivalHost = !modoLocal && "HOST".equalsIgnoreCase(estado.modoJuego) && !hostTieneRivalListo();

        btnDado.setEnabled(turnoPropio && !bloqueadoPorEleccion && estado.ganador == null && !estado.partidaAbandonada);
        if (estado.ganador != null) {
            btnDado.setText("Partida finalizada");
        } else if (esperandoRivalHost) {
            btnDado.setText("Esperando jugador...");
        } else if (!turnoPropio) {
            btnDado.setText("Esperando a " + actual.name() + "...");
        } else if (estado.pasosExtraPendientes > 0) {
            btnDado.setText("Elige ficha (+" + estado.pasosExtraPendientes + ")...");
        } else if (estado.esperandoMovimiento) {
            btnDado.setText("Elige una ficha...");
        } else {
            btnDado.setText("Lanzar dado");
        }

        int pasosAct = bloqueadoPorEleccion ? obtenerPasosActuales() : 0;
        boolean puedeMoverFichas = turnoPropio && bloqueadoPorEleccion && estado.ganador == null && !estado.partidaAbandonada;
        panelTablero.setPuedeMover(puedeMoverFichas, pasosAct);
        actualizarBotonesFichas(puedeMoverFichas, pasosAct);
    }
}