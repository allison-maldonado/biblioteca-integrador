
package com.biblioteca.controller;

import com.biblioteca.model.Autor;
import com.biblioteca.service.AutorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;

    public AutorController(AutorService autorService) {
        this.autorService = autorService;
    }

    @GetMapping
    public ResponseEntity<List<Autor>> listarAutores() {
        return ResponseEntity.ok(autorService.listarAutores());
    }

    @PostMapping
    public ResponseEntity<?> agregarAutor(@RequestBody Map<String, String> datos) {

        String nombre = datos.get("nombre");

        if (nombre == null || nombre.isBlank()) {
            return ResponseEntity.badRequest().body("El nombre es obligatorio");
        }

        Autor autor = new Autor();
        autor.setNombre(nombre);

        Autor guardado = autorService.guardarAutor(autor);

        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
