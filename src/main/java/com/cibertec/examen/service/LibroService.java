
package com.cibertec.examen.service;

import com.cibertec.examen.dto.LibroRequest;
import com.cibertec.examen.dto.LibroResponse;
import com.cibertec.examen.dto.ReservaRequest;

import java.util.List;

public interface LibroService {

    List<LibroResponse> listarLibros();

    LibroResponse buscarLibro(Long id);

    LibroResponse crearLibro(LibroRequest request);

    LibroResponse actualizarLibro(Long id, LibroRequest request);

    void eliminarLibro(Long id);

    LibroResponse reservarLibro(Long id, ReservaRequest request);
}
