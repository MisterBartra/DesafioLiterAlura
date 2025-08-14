package com.bartra.desafio;

import com.bartra.desafio.main.App;
import com.bartra.desafio.repository.AuthorRepository;
import com.bartra.desafio.repository.BookRepository;
import com.bartra.desafio.service.AuthorService;
import com.bartra.desafio.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

	private final App app;

    @Autowired
	private BookRepository bookRepository;

    @Autowired
	private AuthorRepository authorRepository;

    @Autowired
	private LibroService libroService;

	@Autowired
	private AuthorService authorService;

    public LiteraluraApplication(App app) {
        this.app = app;
    }

    public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

	@Override

	public void run(String... args) throws Exception {
		App app = new App(libroService, authorService, bookRepository, authorRepository);
     app.mostrarMenu();
	}
}


