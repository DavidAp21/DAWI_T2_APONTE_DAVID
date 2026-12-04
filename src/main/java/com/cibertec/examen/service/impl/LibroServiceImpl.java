
package com.cibertec.examen.service.impl;

import com.cibertec.examen.dto.*;
import com.cibertec.examen.entity.Libro;
import com.cibertec.examen.exception.ApiException;
import com.cibertec.examen.repository.LibroRepository;
import com.cibertec.examen.service.LibroService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LibroServiceImpl implements LibroService {

    private final LibroRepository repository;

    public LibroServiceImpl(LibroRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<LibroResponse> listarLibros() {
        return repository.findAll()
                .stream()
                .map(LibroResponse::new)
                .toList();
    }

    @Override
    public LibroResponse buscarLibro(Long id) {
        return new LibroResponse(buscar(id, false));
    }

    @Override
    @Transactional
    public LibroResponse crearLibro(LibroRequest request) {

        if (repository.existsByIsbn(request.getIsbn())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El ISBN ya se encuentra registrado"
            );
        }

        Libro libro = new Libro();

        copiarDatos(libro, request);

        return new LibroResponse(
                repository.saveAndFlush(libro)
        );
    }

    @Override
    @Transactional
    public LibroResponse actualizarLibro(
            Long id, LibroRequest request) {

        Libro libro = buscar(id, true);

        if (repository.existsByIsbnAndIdNot(
                request.getIsbn(), libro.getId())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El ISBN pertenece a otro libro"
            );
        }

        copiarDatos(libro, request);

        return new LibroResponse(
                repository.saveAndFlush(libro)
        );
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {

        Libro libro = buscar(id, true);

        repository.delete(libro);
    }

    @Override
    @Transactional
    public LibroResponse reservarLibro(
            Long id, ReservaRequest request) {

        Libro libro = buscar(id, true);

        Integer cantidad = request.getCantidad();

        if (cantidad == null || cantidad <= 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor que cero"
            );
        }

        if (libro.getStock() == 0) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No existe stock disponible"
            );
        }

        if (cantidad > libro.getStock()) {
            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "La cantidad supera el stock disponible"
            );
        }

        libro.setStock(libro.getStock() - cantidad);

        return new LibroResponse(
                repository.saveAndFlush(libro)
        );
    }

    private Libro buscar(Long id, boolean modificar) {

        if (id == null || id <= 0 ||
                id > Integer.MAX_VALUE) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Libro no encontrado"
            );
        }

        Integer clave = id.intValue();

        return (modificar
                ? repository.buscarParaModificar(clave)
                : repository.findById(clave))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Libro no encontrado"
                ));
    }

    private void copiarDatos(
            Libro libro, LibroRequest request) {

        libro.setTitulo(request.getTitulo());
        libro.setAutor(request.getAutor());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());
    }
}

