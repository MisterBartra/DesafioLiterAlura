package com.bartra.desafio.repository;

import com.bartra.desafio.model.Book;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {

    Optional<Book> findByTitulo(String titulo);

    @Query("SELECT l FROM Book l WHERE l.idioma = :idioma")
    List<Book> findByIdioma(@Param("idioma") String idioma );
}
