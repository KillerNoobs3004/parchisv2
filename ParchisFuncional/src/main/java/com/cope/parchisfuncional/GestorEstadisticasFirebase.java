package com.mycompany.parchisfuncional.persistencia;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class GestorEstadisticasFirebase {

    // Cambia esta URL por la de tu Realtime Database si deseas enviarlo a Firebase,
    // por ejemplo: "https://tu-proyecto-default-rtdb.firebaseio.com"
    private static final String BASE_URL = "";

    private final HttpClient httpClient;

    public GestorEstadisticasFirebase() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public boolean registrarResultadoPartida(
            String nombreJugadorLocal,
            boolean ganoLocal,
            int capturasRealizadas,
            String modoJuego,
            String nombreSala,
            String ganadorNombre,
            String colorGanador,
            List<String> jugadores
    ) {
        if (BASE_URL == null || BASE_URL.isBlank() || BASE_URL.contains("tu-proyecto")) {
            return false;
        }

        try {
            String baseLimpia = BASE_URL.endsWith("/")
                    ? BASE_URL.substring(0, BASE_URL.length() - 1)
                    : BASE_URL;
            String endpoint = baseLimpia + "/partidas.json";

            String json = construirJson(
                    nombreJugadorLocal,
                    ganoLocal,
                    capturasRealizadas,
                    modoJuego,
                    nombreSala,
                    ganadorNombre,
                    colorGanador,
                    jugadores
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (Exception ex) {
            return false;
        }
    }

    public void cerrar() {
        // HttpClient en Java 21+ es AutoCloseable, pero en Java 11/17 no requiere cierre explícito.
    }

    private String construirJson(
            String jugadorLocal,
            boolean ganoLocal,
            int capturas,
            String modoJuego,
            String nombreSala,
            String ganadorNombre,
            String colorGanador,
            List<String> jugadores
    ) {
        StringBuilder sbJugadores = new StringBuilder("[");
        if (jugadores != null) {
            for (int i = 0; i < jugadores.size(); i++) {
                if (i > 0) sbJugadores.append(", ");
                sbJugadores.append("\"").append(escaparJson(jugadores.get(i))).append("\"");
            }
        }
        sbJugadores.append("]");

        return "{"
                + "\"jugadorLocal\": \"" + escaparJson(jugadorLocal) + "\", "
                + "\"ganoLocal\": " + ganoLocal + ", "
                + "\"capturasRealizadas\": " + capturas + ", "
                + "\"modoJuego\": \"" + escaparJson(modoJuego) + "\", "
                + "\"nombreSala\": \"" + escaparJson(nombreSala) + "\", "
                + "\"ganadorNombre\": \"" + escaparJson(ganadorNombre) + "\", "
                + "\"colorGanador\": \"" + escaparJson(colorGanador) + "\", "
                + "\"jugadores\": " + sbJugadores + ", "
                + "\"fechaIso\": \"" + escaparJson(Instant.now().toString()) + "\""
                + "}";
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
