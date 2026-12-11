package com.biblioteca.auxiliar.service;

import org.springframework.stereotype.Service;

@Service
public class MultaService {

    public double obtenerTarifa(String seccion) {

        switch (seccion.toLowerCase()) {
            case "infantil":
                return 3.0;
            case "juvenil":
                return 5.0;
            case "general":
                return 7.0;
            default:
                return 0.0;
        }
    }

    public double calcularMulta(String seccion, int diasRetraso) {

        double tarifa = obtenerTarifa(seccion);

        return tarifa * diasRetraso;
    }
}
