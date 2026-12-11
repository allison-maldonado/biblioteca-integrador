package com.biblioteca.controller;

import com.biblioteca.dto.LibroRequest;
import com.biblioteca.dto.LibroRespuesta;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Libro;
import com.biblioteca.service.AutorService;
import com.biblioteca.service.LibroService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.biblioteca.service.MultaClient;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;
    private final AutorService autorService;
    private final MultaClient multaClient;

    public LibroController(LibroService libroService,
                           AutorService autorService,
                           MultaClient multaClient) {
        this.libroService = libroService;
        this.autorService = autorService;
        this.multaClient = multaClient;
    }

    @GetMapping
    public ResponseEntity<List<LibroRespuesta>> listarLibros() {

        List<LibroRespuesta> libros = libroService.listarLibros()
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(libros);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarLibro(@PathVariable Long id) {

        return libroService.buscarLibro(id)
                .map(libro -> ResponseEntity.ok(convertirRespuesta(libro)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/autor/{autorId}")
    public ResponseEntity<?> buscarPorAutor(@PathVariable Long autorId) {

        if (autorService.buscarAutor(autorId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<LibroRespuesta> libros = libroService.buscarPorAutor(autorId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(libros);
    }

    @PostMapping
    public ResponseEntity<?> agregarLibro(
            @Valid @RequestBody LibroRequest request) {

        var autor = autorService.buscarAutor(request.getAutorId());

        if (autor.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("El autor indicado no existe");
        }

        Libro libro = new Libro(
                request.getTitulo(),
                request.getSeccion(),
                request.getAnioPublicacion(),
                autor.get()
        );

        Libro guardado = libroService.guardarLibro(libro);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(guardado));
    }

    private LibroRespuesta convertirRespuesta(Libro libro) {

        Autor autor = libro.getAutor();

        Double multaPorDia = multaClient.obtenerMultaPorDia(
                libro.getSeccion()
        );

        return new LibroRespuesta(
                libro.getId(),
                libro.getTitulo(),
                libro.getSeccion(),
                libro.getAnioPublicacion(),
                autor.getNombre(),
                multaPorDia,
                null
        );
    }
}
