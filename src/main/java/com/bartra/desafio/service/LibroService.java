package com.bartra.desafio.service;

import com.bartra.desafio.model.Book;
import com.bartra.desafio.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LibroService {

    @Autowired
    private BookRepository bookRepository;

    public List<Book> findAll() { return (List<Book>) bookRepository.findAll();}

    public Optional<Book> findById(Long id) {return bookRepository.findById(id);}

    public List<Book> findByLanguage(String idioma) { return bookRepository.findByIdioma(idioma);}

    public Book saveBook(Book book) { return bookRepository.save(book);}

    public Optional<Book> findByTitle(String titulo) {return bookRepository.findByTitulo(titulo);}


}
