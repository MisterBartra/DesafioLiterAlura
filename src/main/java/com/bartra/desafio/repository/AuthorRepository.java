package com.bartra.desafio.repository;

import com.bartra.desafio.model.Author;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthorRepository extends CrudRepository<Author,Long> {

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.libros")
    List<Author> findAllBooks();

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.libros WHERE (a.fallecimiento IS NULL OR a.fallecimiento > :anio) AND a.nacimiento <= :anio ")
    List<Author> findAliveAuthor(@Param("anio") int anio);

    Optional<Author> findByNombre(String nombre);

}
