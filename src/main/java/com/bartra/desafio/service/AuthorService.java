package com.bartra.desafio.service;

import com.bartra.desafio.model.Author;
import com.bartra.desafio.repository.AuthorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AuthorService {

    @Autowired
    AuthorRepository authorRepository;

    public List<Author> getAllAuthors() { return (List<Author>) authorRepository.findAllBooks();}

    public List<Author> findLiveAuthor(int anio) { return (List<Author>) authorRepository.findAliveAuthor(anio);}

    public Author saveAuthor(Author author) { return authorRepository.save(author);}

    public Optional<Author> findAuthorById(Long id) { return authorRepository.findById(id);}

    public Optional<Author> findAuthorByName(String nombre) { return authorRepository.findByNombre(nombre);}

    public void deleteAuthor(Long id) { authorRepository.deleteById(id);}
}
