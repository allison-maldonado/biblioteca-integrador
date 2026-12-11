package com.biblioteca.service;

import com.biblioteca.model.Libro;
import com.biblioteca.model.Autor;
import com.biblioteca.repository.LibroRepository;
import com.biblioteca.repository.AutorRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public LibroService(LibroRepository libroRepository,
                        AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public List<Libro> listarLibros() {
        return libroRepository.findAll();
    }

    public Optional<Libro> buscarLibro(Long id) {
        return libroRepository.findById(id);
    }

    public List<Libro> buscarPorAutor(Long autorId) {
        return libroRepository.findByAutorId(autorId);
    }

    public boolean existeAutor(Long autorId) {
        return autorRepository.existsById(autorId);
    }

    public Libro guardarLibro(Libro libro) {
        return libroRepository.save(libro);
    }
}
