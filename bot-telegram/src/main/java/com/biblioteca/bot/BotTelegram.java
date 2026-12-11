package com.biblioteca.bot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class BotTelegram {

    static String TOKEN = System.getenv("TELEGRAM_TOKEN");
    static String API = "https://biblioteca-integrador-production.up.railway.app";
    static String usuario = System.getenv("API_USER");
    static String password = System.getenv("API_PASS");

    static HttpClient cliente = HttpClient.newHttpClient();
    static ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {

        if (TOKEN == null || usuario == null || password == null) {
            System.out.println("Faltan las variables de entorno.");
            return;
        }

        long offset = 0;

        System.out.println("Bot de biblioteca iniciado.");

        while (true) {
            try {
                String url = "https://api.telegram.org/bot" + TOKEN
                        + "/getUpdates?timeout=30&offset=" + offset;

                HttpRequest peticion = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                HttpResponse<String> respuesta = cliente.send(
                        peticion, HttpResponse.BodyHandlers.ofString());

                JsonNode datos = mapper.readTree(respuesta.body());

                for (JsonNode update : datos.path("result")) {

                    offset = update.path("update_id").asLong() + 1;

                    JsonNode mensaje = update.path("message");

                    if (mensaje.isMissingNode()) {
                        continue;
                    }

                    long chatId = mensaje.path("chat").path("id").asLong();
                    String texto = mensaje.path("text").asText("");

                    if (!texto.isBlank()) {
                        responder(chatId, texto);
                    }
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                Thread.sleep(3000);
            }
        }
    }

    public static void responder(long chatId, String texto) throws Exception {

        String[] partes = texto.trim().split("\\s+", 2);
        String comando = partes[0].toLowerCase();

        if (comando.equals("/start") || comando.equals("start")) {
            enviar(chatId, "¡Bienvenido a la Biblioteca!\n\n"
                    + "Comandos disponibles:\n"
                    + "listar - Ver libros\n"
                    + "buscar 1 - Buscar libro por ID\n"
                    + "autores - Ver autores\n"
                    + "agregar titulo|seccion|anio|autorId - Agregar libro");
        }

        else if (comando.equals("listar") || comando.equals("/listar")) {
            enviar(chatId, consultar("/api/libros"));
        }

        else if (comando.equals("autores") || comando.equals("/autores")) {
            enviar(chatId, consultar("/api/autores"));
        }

        else if (comando.equals("buscar") || comando.equals("/buscar")) {
            if (partes.length < 2) {
                enviar(chatId, "Escribe el ID. Ejemplo: buscar 1");
            } else {
                enviar(chatId, consultar("/api/libros/" + partes[1]));
            }
        }

        else if (comando.equals("agregar") || comando.equals("/agregar")) {
            agregarLibro(chatId, partes);
        }

        else {
            enviar(chatId, "Comando no reconocido. Escribe /start para ver las opciones.");
        }
    }

    public static String consultar(String ruta) {

        try {
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(API + ruta))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 200) {
                return respuesta.body();
            }

            if (respuesta.statusCode() == 404) {
                return "No se encontró el libro solicitado.";
            }

            return "No se pudo consultar la información. Código: "
                    + respuesta.statusCode();

        } catch (Exception e) {
            return "El servicio de biblioteca no está disponible. Intenta más tarde.";
        }
    }

    public static void agregarLibro(long chatId, String[] partes) throws Exception {

        if (partes.length < 2) {
            enviar(chatId, "Formato:\nagregar titulo|seccion|anio|autorId");
            return;
        }

        String[] datos = partes[1].split("\\|");

        if (datos.length != 4) {
            enviar(chatId, "Datos incorrectos. Usa:\nagregar titulo|seccion|anio|autorId");
            return;
        }

        try {
            ObjectNode libro = mapper.createObjectNode();
            libro.put("titulo", datos[0].trim());
            libro.put("seccion", datos[1].trim());
            libro.put("anioPublicacion", Integer.parseInt(datos[2].trim()));
            libro.put("autorId", Long.parseLong(datos[3].trim()));

            String credenciales = usuario + ":" + password;
            String auth = Base64.getEncoder().encodeToString(
                    credenciales.getBytes(StandardCharsets.UTF_8));

            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(API + "/api/libros"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Basic " + auth)
                    .POST(HttpRequest.BodyPublishers.ofString(
                            mapper.writeValueAsString(libro)))
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    peticion, HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 201) {
                enviar(chatId, "¡Libro registrado correctamente!\n" + respuesta.body());
            } else if (respuesta.statusCode() == 401) {
                enviar(chatId, "No tienes autorización para registrar libros. Revisa tus credenciales.");
            } else if (respuesta.statusCode() == 400) {
                enviar(chatId, "Los datos del libro son incorrectos. Revisa la información.");
            } else {
                enviar(chatId, "No se pudo registrar el libro. Código: "
                        + respuesta.statusCode());
            }

        } catch (NumberFormatException e) {
            enviar(chatId, "El año y el ID del autor deben ser números.");
        } catch (Exception e) {
            enviar(chatId, "No se pudo conectar con el servicio de biblioteca. Intenta más tarde.");
        }
    }

    public static void enviar(long chatId, String mensaje) throws Exception {

        String url = "https://api.telegram.org/bot" + TOKEN + "/sendMessage";

        String cuerpo = "chat_id=" + chatId
                + "&text=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();

        cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
    }
}
