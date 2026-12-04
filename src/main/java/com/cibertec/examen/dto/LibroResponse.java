
package com.cibertec.examen.dto;

import com.cibertec.examen.entity.Libro;

public class LibroResponse {

    private final Integer id;
    private final String titulo;
    private final String autor;
    private final String isbn;
    private final Integer stock;

    public LibroResponse(Libro libro) {
        this.id = libro.getId();
        this.titulo = libro.getTitulo();
        this.autor = libro.getAutor();
        this.isbn = libro.getIsbn();
        this.stock = libro.getStock();
    }

    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getStock() {
        return stock;
    }
}
