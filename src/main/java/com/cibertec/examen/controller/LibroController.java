
package com.cibertec.examen.controller;

import com.cibertec.examen.dto.*;
import com.cibertec.examen.service.LibroService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    @GetMapping
    public List<LibroResponse> listarLibros() {
        return service.listarLibros();
    }

    @GetMapping("/{id}")
    public LibroResponse buscarLibro(
            @PathVariable("id") Long id) {

        return service.buscarLibro(id);
    }

    @PostMapping
    public ResponseEntity<LibroResponse> crearLibro(
            @Valid @RequestBody LibroRequest request) {

        LibroResponse libro = service.crearLibro(request);

        return ResponseEntity
                .created(URI.create("/api/libros/" + libro.getId()))
                .body(libro);
    }

    @PutMapping("/{id}")
    public LibroResponse actualizarLibro(
            @PathVariable("id") Long id,
            @Valid @RequestBody LibroRequest request) {

        return service.actualizarLibro(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(
            @PathVariable("id") Long id) {

        service.eliminarLibro(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public LibroResponse reservarLibro(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReservaRequest request) {

        return service.reservarLibro(id, request);
    }
}
