package com.mycompany.parchisfuncional.red;

import com.mycompany.parchisfuncional.modelo.ColorFicha;
import com.mycompany.parchisfuncional.modelo.EstadoJuego;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GestorConexion {

    public static class MensajeRed implements Serializable {
        public enum Tipo {
            SOLICITAR_COLOR,
            COLOR_RECHAZADO,
            COLOR_ACEPTADO,
            JUGADOR_ABANDONO
        }

        public final Tipo tipo;
        public final ColorFicha color;
        public final List<ColorFicha> coloresOcupados;
        public final EstadoJuego estadoInicial;

        public MensajeRed(Tipo tipo, ColorFicha color, List<ColorFicha> coloresOcupados, EstadoJuego estadoInicial) {
            this.tipo = tipo;
            this.color = color;
            this.coloresOcupados = coloresOcupados != null ? new ArrayList<>(coloresOcupados) : new ArrayList<>();
            this.estadoInicial = estadoInicial;
        }
    }

    private ServerSocket serverSocket;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean activo = false;
    private Runnable alDesconectar;
    private Consumer<MensajeRed> alRecibirMensaje;

    public boolean estaActivo() {
        return activo && socket != null && socket.isConnected() && !socket.isClosed() && out != null;
    }

    public void setAlDesconectar(Runnable alDesconectar) {
        this.alDesconectar = alDesconectar;
    }

    public void setAlRecibirMensaje(Consumer<MensajeRed> alRecibirMensaje) {
        this.alRecibirMensaje = alRecibirMensaje;
    }

    public void iniciarHost(int puerto, Consumer<EstadoJuego> alRecibirEstado, Consumer<String> log) {
        iniciarHost(puerto, alRecibirEstado, log, null);
    }

    public void iniciarHost(int puerto, Consumer<EstadoJuego> alRecibirEstado, Consumer<String> log, Runnable alConectar) {
        activo = true;
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(puerto);
                if (log != null) {
                    log.accept("Host listo en puerto TCP " + puerto + ". Esperando jugador...");
                }
                socket = serverSocket.accept();
                configurarStreams(alRecibirEstado, log);
                if (log != null) {
                    log.accept("¡Jugador conectado desde " + socket.getInetAddress().getHostAddress() + "!");
                }
                if (alConectar != null) {
                    alConectar.run();
                }
            } catch (Exception e) {
                if (activo && log != null) {
                    log.accept("Error en host: " + e.getMessage());
                }
            }
        }, "TCP-Host").start();
    }

    public void conectarCliente(String ip, int puerto, Consumer<EstadoJuego> alRecibirEstado, Consumer<String> log) {
        activo = true;
        new Thread(() -> {
            try {
                socket = new Socket();
                socket.connect(new InetSocketAddress(ip, puerto), 4000);
                configurarStreams(alRecibirEstado, log);
                if (log != null) {
                    log.accept("Conectado a " + ip + ":" + puerto);
                }
            } catch (Exception e) {
                if (activo && log != null) {
                    log.accept("Error al conectar: " + e.getMessage());
                }
            }
        }, "TCP-Cliente").start();
    }

    private void configurarStreams(Consumer<EstadoJuego> alRecibirEstado, Consumer<String> log) throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        new Thread(() -> {
            try {
                while (activo) {
                    Object obj = in.readObject();
                    if (obj instanceof EstadoJuego) {
                        EstadoJuego estado = (EstadoJuego) obj;
                        if (alRecibirEstado != null) {
                            alRecibirEstado.accept(estado);
                        }
                    } else if (obj instanceof MensajeRed) {
                        MensajeRed msg = (MensajeRed) obj;
                        if (alRecibirMensaje != null) {
                            alRecibirMensaje.accept(msg);
                        }
                    }
                }
            } catch (EOFException | SocketException ignored) {
            } catch (Exception e) {
                if (activo && log != null) {
                    log.accept("Conexión cerrada: " + e.getMessage());
                }
            } finally {
                boolean debiaNotificar = activo;
                activo = false;
                if (debiaNotificar && alDesconectar != null) {
                    alDesconectar.run();
                }
            }
        }, "TCP-Lector").start();
    }

    public synchronized void enviarEstado(EstadoJuego estado) {
        if (out == null || estado == null || !activo) return;
        try {
            out.reset();
            out.writeObject(estado);
            out.flush();
        } catch (IOException ignored) {
        }
    }

    public synchronized void enviarMensaje(MensajeRed mensaje) {
        if (out == null || mensaje == null || !activo) return;
        try {
            out.reset();
            out.writeObject(mensaje);
            out.flush();
        } catch (IOException ignored) {
        }
    }

    public void cerrar() {
        activo = false;
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
        }
    }
}