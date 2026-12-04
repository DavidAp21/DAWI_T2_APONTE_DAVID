package com.cibertec.examen.repository;

import com.cibertec.examen.entity.Libro;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LibroRepository
        extends JpaRepository<Libro, Integer> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(
            String isbn, Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Libro l WHERE l.id = :id")
    Optional<Libro> buscarParaModificar(
            @Param("id") Integer id);
}
