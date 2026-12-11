package com.biblioteca.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class MultaClient {

    @Value("${AUX_URL:http://localhost:8081}")
    private String auxUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Double obtenerMultaPorDia(String seccion) {
        try {
            String url = auxUrl
                    + "/api/multas/calcular?seccion="
                    + URLEncoder.encode(seccion, StandardCharsets.UTF_8)
                    + "&diasRetraso=1";

            Map respuesta = restTemplate.getForObject(url, Map.class);

            if (respuesta == null || respuesta.get("tarifaPorDia") == null) {
                return null;
            }

            return ((Number) respuesta.get("tarifaPorDia")).doubleValue();

        } catch (Exception e) {
            return null;
        }
    }
}
