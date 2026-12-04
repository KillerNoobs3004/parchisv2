package com.mycompany.parchisfuncional.persistencia;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class GestorEstadisticasMySQL {
    private static final String URL_BD =
            "jdbc:mysql://localhost:3306/parchis_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "root";

    private Connection conexion;

    public static class ParticipantePartida {
        public final String nombre;
        public final String ip;
        public final boolean gano;
        public final int capturas;

        public ParticipantePartida(String nombre, String ip, boolean gano, int capturas) {
            this.nombre = (nombre == null || nombre.trim().isEmpty()) ? "JugadorInvitado" : nombre.trim();
            this.ip = (ip == null || ip.trim().isEmpty()) ? "IP no disponible" : ip.trim();
            this.gano = gano;
            this.capturas = Math.max(0, capturas);
        }

        public String formatoResumen() {
            return nombre + " (" + ip + ")";
        }
    }

    public boolean conectar() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL_BD, USUARIO, CONTRASENA);
            }
            return true;
        } catch (Exception e) {
            System.err.println("Error conectando a MySQL: " + e.getMessage());
            return false;
        }
    }

    public PerfilJugador registrarOConsultarPerfil(String nombreJugador) {
        String limpio = (nombreJugador == null || nombreJugador.trim().isEmpty())
                ? "JugadorInvitado"
                : nombreJugador.trim();

        if (!conectar()) {
            return new PerfilJugador(0, limpio, 0, 0, 0);
        }

        String insertSql = "INSERT IGNORE INTO perfiles_jugador (nombre) VALUES (?)";
        String selectSql = "SELECT id, nombre, partidas_jugadas, partidas_ganadas, fichas_capturadas "
                + "FROM perfiles_jugador WHERE nombre = ?";

        try (PreparedStatement psInsert = conexion.prepareStatement(insertSql);
             PreparedStatement psSelect = conexion.prepareStatement(selectSql)) {
            psInsert.setString(1, limpio);
            psInsert.executeUpdate();

            psSelect.setString(1, limpio);
            try (ResultSet rs = psSelect.executeQuery()) {
                if (rs.next()) {
                    return new PerfilJugador(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("partidas_jugadas"),
                            rs.getInt("partidas_ganadas"),
                            rs.getInt("fichas_capturadas")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error consultando/registrando perfil: " + e.getMessage());
        }
        return new PerfilJugador(0, limpio, 0, 0, 0);
    }

    public String obtenerIpPublica() {
        String[] servicios = {
            "https://api.ipify.org",
            "https://checkip.amazonaws.com"
        };
        for (String servicio : servicios) {
            HttpURLConnection conn = null;
            try {
                URL url = URI.create(servicio).toURL();
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(1800);
                conn.setReadTimeout(1800);

                if (conn.getResponseCode() == 200) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                        String ip = br.readLine();
                        if (ip != null && !ip.trim().isEmpty()) {
                            return ip.trim();
                        }
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        return "No disponible";
    }

    /**
     * Registra la partida tomando a los jugadores participantes por su nombre e IP de conexión.
     */
    public boolean registrarPartidaPorNombreEIp(
            List<ParticipantePartida> participantes,
            String modoJuego,
            String nombreSala,
            String ganadorNombre,
            String ganadorColor,
            boolean insertarHistorial
    ) {
        if (participantes == null || participantes.isEmpty()) {
            return false;
        }

        // Asegura que todos los perfiles existan antes de abrir la transacción
        for (ParticipantePartida p : participantes) {
            registrarOConsultarPerfil(p.nombre);
        }

        if (!conectar()) {
            return false;
        }

        boolean esOnline = modoJuego != null && !"LOCAL".equalsIgnoreCase(modoJuego.trim());
        String ipPrincipal = esOnline ? participantes.get(0).ip : null;
        if (esOnline && ("IP no disponible".equals(ipPrincipal) || ipPrincipal == null || ipPrincipal.isBlank())) {
            ipPrincipal = obtenerIpPublica();
        }

        StringBuilder resumenBuilder = new StringBuilder();
        for (int i = 0; i < participantes.size(); i++) {
            if (i > 0) resumenBuilder.append(", ");
            resumenBuilder.append(participantes.get(i).formatoResumen());
        }
        String jugadoresResumen = resumenBuilder.toString();

        String updatePerfilSql = "UPDATE perfiles_jugador "
                + "SET partidas_jugadas = partidas_jugadas + 1, "
                + "partidas_ganadas = partidas_ganadas + ?, "
                + "fichas_capturadas = fichas_capturadas + ? "
                + "WHERE nombre = ?";

        String insertLocalSql = "INSERT INTO historial_partidas "
                + "(modo_juego, nombre_sala, ganador_nombre, ganador_color, jugadores_resumen) "
                + "VALUES (?, ?, ?, ?, ?)";

        String insertOnlineSql = "INSERT INTO historial_partidas_online "
                + "(modo_juego, nombre_sala, ip_publica, ganador_nombre, ganador_color, jugadores_resumen) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            conexion.setAutoCommit(false);

            try (PreparedStatement psUpd = conexion.prepareStatement(updatePerfilSql)) {
                for (ParticipantePartida p : participantes) {
                    psUpd.setInt(1, p.gano ? 1 : 0);
                    psUpd.setInt(2, p.capturas);
                    psUpd.setString(3, p.nombre);
                    psUpd.addBatch();
                }
                psUpd.executeBatch();
            }

            if (insertarHistorial) {
                try (PreparedStatement psHist = conexion.prepareStatement(esOnline ? insertOnlineSql : insertLocalSql)) {
                    if (esOnline) {
                        psHist.setString(1, modoJuego);
                        psHist.setString(2, nombreSala);
                        psHist.setString(3, ipPrincipal);
                        psHist.setString(4, ganadorNombre);
                        psHist.setString(5, ganadorColor);
                        psHist.setString(6, jugadoresResumen);
                    } else {
                        psHist.setString(1, modoJuego);
                        psHist.setString(2, nombreSala);
                        psHist.setString(3, ganadorNombre);
                        psHist.setString(4, ganadorColor);
                        psHist.setString(5, jugadoresResumen);
                    }
                    psHist.executeUpdate();
                }
            }

            conexion.commit();
            return true;
        } catch (SQLException e) {
            try {
                conexion.rollback();
            } catch (SQLException ignored) {
            }
            System.err.println("Error registrando estadísticas de partida: " + e.getMessage());
            return false;
        } finally {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    public void cerrarConexion() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignored) {
            }
        }
    }
}