package com.biblioteca.auxiliar.controller;

import com.biblioteca.auxiliar.service.MultaService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/multas")
public class MultaController {

    private final MultaService multaService;

    public MultaController(MultaService multaService) {
        this.multaService = multaService;
    }

    @GetMapping("/calcular")
    public Map<String, Object> calcularMulta(
            @RequestParam String seccion,
            @RequestParam int diasRetraso) {

        double tarifa = multaService.obtenerTarifa(seccion);
        double total = multaService.calcularMulta(seccion, diasRetraso);

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("seccion", seccion);
        respuesta.put("diasRetraso", diasRetraso);
        respuesta.put("tarifaPorDia", tarifa);
        respuesta.put("multaTotal", total);

        return respuesta;
    }
}
