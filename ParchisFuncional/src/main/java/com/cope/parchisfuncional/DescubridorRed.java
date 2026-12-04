package com.mycompany.parchisfuncional.red;

import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;

public class DescubridorRed {
    public static final int PUERTO_DESCUBRIMIENTO = 45454;
    private static final String MENSAJE_BUSQUEDA = "PARCHIS_BUSCAR_HOST";
    private static final String PREFIJO_RESPUESTA = "PARCHIS_HOST:";

    private volatile boolean escuchando = false;
    private DatagramSocket socketEscucha;

    public void iniciarRespuestaHost(String nombreSala, int puertoJuego, Consumer<String> log) {
        escuchando = true;
        new Thread(() -> {
            try {
                socketEscucha = new DatagramSocket(PUERTO_DESCUBRIMIENTO);
                socketEscucha.setBroadcast(true);
                byte[] buffer = new byte[512];
                log.accept("Escuchando descubrimiento automático en puerto UDP " + PUERTO_DESCUBRIMIENTO);

                while (escuchando) {
                    DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                    socketEscucha.receive(paquete);
                    String recibido = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
                    if (MENSAJE_BUSQUEDA.equals(recibido)) {
                        String respuesta = PREFIJO_RESPUESTA + nombreSala + ":" + puertoJuego;
                        byte[] dataResp = respuesta.getBytes(StandardCharsets.UTF_8);
                        DatagramPacket respPacket = new DatagramPacket(
                                dataResp, dataResp.length, paquete.getAddress(), paquete.getPort()
                        );
                        socketEscucha.send(respPacket);
                    }
                }
            } catch (SocketException ignored) {
            } catch (Exception e) {
                log.accept("Error en descubrimiento UDP: " + e.getMessage());
            }
        }, "UDP-Host-Discovery").start();
    }

    public void detener() {
        escuchando = false;
        if (socketEscucha != null && !socketEscucha.isClosed()) {
            socketEscucha.close();
        }
    }

    public static List<HostEncontrado> buscarHosts(int timeoutMs) {
        List<HostEncontrado> encontrados = new ArrayList<>();
        Set<String> clavesVistas = new HashSet<>();

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(350);

            byte[] envio = MENSAJE_BUSQUEDA.getBytes(StandardCharsets.UTF_8);
            enviarBroadcastATodasLasInterfaces(socket, envio);

            long fin = System.currentTimeMillis() + timeoutMs;
            byte[] buf = new byte[512];
            while (System.currentTimeMillis() < fin) {
                try {
                    DatagramPacket resp = new DatagramPacket(buf, buf.length);
                    socket.receive(resp);
                    String texto = new String(resp.getData(), 0, resp.getLength(), StandardCharsets.UTF_8).trim();
                    if (texto.startsWith(PREFIJO_RESPUESTA)) {
                        String[] partes = texto.substring(PREFIJO_RESPUESTA.length()).split(":");
                        String sala = partes.length > 0 ? partes[0] : "Sala Parchís";
                        int puerto = partes.length > 1 ? Integer.parseInt(partes[1]) : 50505;
                        String ip = resp.getAddress().getHostAddress();
                        String clave = ip + ":" + puerto;
                        if (clavesVistas.add(clave)) {
                            encontrados.add(new HostEncontrado(sala, ip, puerto));
                        }
                    }
                } catch (SocketTimeoutException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return encontrados;
    }

    private static void enviarBroadcastATodasLasInterfaces(DatagramSocket socket, byte[] envio) {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                    InetAddress bcast = ia.getBroadcast();
                    if (bcast != null) {
                        socket.send(new DatagramPacket(envio, envio.length, bcast, PUERTO_DESCUBRIMIENTO));
                    }
                }
            }
            socket.send(new DatagramPacket(envio, envio.length, InetAddress.getByName("255.255.255.255"), PUERTO_DESCUBRIMIENTO));
        } catch (Exception ignored) {
        }
    }

    public static class HostEncontrado {
        public final String nombreSala;
        public final String ip;
        public final int puerto;

        public HostEncontrado(String nombreSala, String ip, int puerto) {
            this.nombreSala = nombreSala;
            this.ip = ip;
            this.puerto = puerto;
        }

        @Override
        public String toString() {
            return nombreSala + " (" + ip + ":" + puerto + ")";
        }
    }
}
