package com.bartra.desafio.main;

import com.bartra.desafio.dto.AuthorDTO;
import com.bartra.desafio.dto.BookDTO;
import com.bartra.desafio.dto.ResponseDataDTO;
import com.bartra.desafio.model.Author;
import com.bartra.desafio.model.Book;
import com.bartra.desafio.repository.AuthorRepository;
import com.bartra.desafio.repository.BookRepository;
import com.bartra.desafio.service.AuthorService;
import com.bartra.desafio.service.ConsumoApi;
import com.bartra.desafio.service.ConvierteDatos;
import com.bartra.desafio.service.LibroService;
import com.bartra.utils.logger.OptionListMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class App {

    private final ConsumoApi consumoApi = new ConsumoApi();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final Scanner teclado = new Scanner(System.in);
    private static final String BASE_URL = "https://gutendex.com/books/";

    @Autowired
    private LibroService libroService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    public App(LibroService libroService, AuthorService authorService,
               BookRepository bookRepository, AuthorRepository authorRepository) {
        this.libroService = libroService;
        this.authorService = authorService;
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public void mostrarMenu() {
        OptionListMap menuOptions = OptionListMap.create()
                .put(1, "Buscar libro por título")
                .put(2, "Listar todos los libros")
                .put(3, "Buscar autores por nombre")
                .put(4, "Buscar autores vivos en un año")
                .put(5, "Buscar libros por idioma")
                .put(9, "Salir");
        do {
            menuOptions.printBuildMenu();
            System.out.print("Ingresa tu opción: ");
            try {
                switch (menuOptions.getInput().nextInt()) {
                    case 1:
                        searchBook();
                        break;
                    case 2:
                        bookList();
                        break;
                    case 3:
                        findAuthorByName();
                        break;
                    case 4:
                        findAuthorsAliveAtYear();
                        break;
                    case 5:
                        findBooksByLanguage();
                        break;
                    default:
                        System.out.println("❌ Opción inválida. Por favor, ingresa una opción del 1 al 5, o 9 para salir. ❌");
                }
            } catch (InputMismatchException e) {
                System.out.println("❌ Error: Ingresa un número válido para la opción del menú. ❌");
                menuOptions.restartCurrentChoose();
            }
        } while (!menuOptions.is(9));
        System.out.println("Cerrando Aplicación");
        System.out.println("----------------------------------------------");
        menuOptions.getInput().close();
    }

    private void findBooksByLanguage() {
        System.out.println("\n--- Búsqueda de Libros por Idioma ---");
        System.out.println("-------------------------------------");
        System.out.println("Ingresá el código del idioma (ej. 'es' para español, 'en' para inglés):");
        String idioma = teclado.nextLine().toLowerCase();
        System.out.println("\n🔍 Buscando books en la base de datos local para el idioma '" + idioma + "'...");
        List<Book> librosEnBD = libroService.findByLanguage(idioma);

        if (!librosEnBD.isEmpty()) {
            System.out.println("✅ ¡Libros encontrados en la base de datos local! ✅");
            imprimirLibros(librosEnBD);
        } else {
            System.out.println("❌ No se encontraron books en la base de datos local para este idioma.");
        }

        System.out.println("\n-------------------------------------");
        System.out.println("❓ ¿Quieres buscar también en la API de Gutendex?");
        System.out.println("1. Sí, buscar en la API");
        System.out.println("2. No, volver al menú main");
        System.out.print("Ingresa tu opción: ");

        int opcionAPI = leerOpcionEntero();
        if (opcionAPI == 1) {
            System.out.println("\n⏳ Buscando en la API de Gutendex para el idioma '" + idioma + "'...");
            String json = consumoApi.obtenerDatos(BASE_URL + "?languages=" + idioma);
            ResponseDataDTO respuestaDTO = conversor.obenerDatos(json, ResponseDataDTO.class);

            List<BookDTO> librosAPI = respuestaDTO.getResults();
            if (librosAPI == null || librosAPI.isEmpty()) {
                System.out.println("❌ No se encontraron books en la API para este idioma.");
                return;
            }

            System.out.println("\n✅ ¡Libros encontrados en la API! ✅");
            procesarLibrosDesdeAPI(librosAPI, "idioma");

        } else {
            System.out.println("Volviendo al menú main.");
        }
    }

    private void findAuthorsAliveAtYear() {
        System.out.println("\n--- Búsqueda de Autores Vivos ---");
        System.out.println("---------------------------------");
        System.out.print("Ingrese un año positivo: ");
        int anio = leerOpcionEntero();

        List<Author> autores = authorService.getAllAuthors();
        List<Author> autoresVivos = autores.stream()
                .filter(author -> author.getNacimiento() != null && author.getNacimiento() <= anio &&
                        (author.getFallecimiento() == null || author.getFallecimiento() >= anio))
                .collect(Collectors.toList());

        if (autoresVivos.isEmpty()) {
            System.out.println("\n❌ No se encontraron autores vivos en el año " + anio + " en la base de datos.");
        } else {
            System.out.println("\n✅ Autores vivos en el año " + anio + ":");
            imprimirAutores(autoresVivos);
        }
    }

    public void findAuthorByName() {
        System.out.println("\n--- Búsqueda de Autores por Nombre ---");
        System.out.println("-------------------------------------");
        System.out.print("Ingrese el nombre del autor a buscar: ");
        String nombre = teclado.nextLine();

        List<Author> autores = authorService.getAllAuthors().stream()
                .filter(author -> author.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());

        if (autores.isEmpty()) {
            System.out.println("❌ No se encontraron autores con ese nombre en la base de datos.");
        } else {
            System.out.println("\n✅ Autores encontrados:");
            imprimirAutores(autores);
        }
    }

    private void bookList() {
        System.out.println("\n--- Libros Registrados en la Base de Datos ---");
        List<Book> books = libroService.findAll();

        if (books.isEmpty()) {
            System.out.println("❌ No hay books registrados en la base de datos.");
        } else {
            imprimirLibros(books);
        }
    }

    private void searchBook() {
        System.out.println("\n--- Búsqueda de Libros por Título ---");
        System.out.println("-------------------------------------");
        System.out.print("Ingrese al menos una palabra clave del título: ");
        String tituloBuscado = teclado.nextLine();

        System.out.println("\n⏳ Buscando en la API de Gutendex... (Esto puede tardar un momento)");
        String json = consumoApi.obtenerDatos(BASE_URL + "?search=" + tituloBuscado.replace(" ", "+"));
        ResponseDataDTO respuestaDTO = conversor.obenerDatos(json, ResponseDataDTO.class);

        List<BookDTO> librosDTOS = respuestaDTO.getResults();

        if (librosDTOS == null || librosDTOS.isEmpty()) {
            System.out.println("\n❌ No se encontraron books en la API para la búsqueda: '" + tituloBuscado + "'.");
            return;
        }

        System.out.println("\n✅ Libros encontrados en la API para '" + tituloBuscado + "':");
        procesarLibrosDesdeAPI(librosDTOS, "titulo");
    }

    private void procesarLibrosDesdeAPI(List<BookDTO> books, String tipoBusqueda) {
        for (BookDTO bookDTO : books) {
            System.out.println("\n-------------------------------------------");
            System.out.println("✨ Coincidencia API: " + bookDTO.getTitulo());
            System.out.println("-------------------------------------------");
            System.out.println("📚 Título:     " + bookDTO.getTitulo());
            System.out.println("🌐 Idioma:     " + (bookDTO.getIdiomas().isEmpty() ? "N/A" : bookDTO.getIdiomas().get(0)));
            System.out.println("⬇️ Descargas:  " + bookDTO.getNumeroDescargas());
            if (bookDTO.getAutores() != null && !bookDTO.getAutores().isEmpty()) {
                System.out.println("✍️ Author(es):   " + bookDTO.getAutores().stream()
                        .map(AuthorDTO::getNombre)
                        .collect(Collectors.joining(", ")));
            } else {
                System.out.println("✍️ Author(es):   No disponible");
            }
            System.out.println("-------------------------------------------");
            System.out.println("--- ¿Qué quieres hacer con este book? ---");
            System.out.println("1. Guardar en la base de datos ✅");
            System.out.println("2. Ver el siguiente book ⏭️");
            System.out.println("3. Volver al menú main ❌");
            System.out.print("Ingresa tu opción: ");

            int opcion = leerOpcionEntero();
            if (opcion == 1) {
                guardarLibro(bookDTO);
                return;
            } else if (opcion == 3) {
                System.out.println("Volviendo al menú main...");
                return;
            }
        }
        System.out.println("\n--- Fin de la lista de resultados de la API. ---");
    }

    private void guardarLibro(BookDTO bookDTO) {
        Optional<Book> libroExiste = libroService.findByTitle(bookDTO.getTitulo());
        if (libroExiste.isPresent()) {
            System.out.println("\n❌ Book '" + libroExiste.get().getTitulo() + "' ya está registrado en la base de datos.");
        } else {
            Book book = new Book();
            book.setTitulo(bookDTO.getTitulo());
            book.setDescargas(bookDTO.getNumeroDescargas());
            book.setIdioma(bookDTO.getIdiomas().isEmpty() ? "Desconocido" : bookDTO.getIdiomas().get(0));

            if (!bookDTO.getAutores().isEmpty()) {
                Author authorPrincipal = procesarAutor(bookDTO.getAutores().get(0));
                book.setAutor(authorPrincipal);
            } else {
                System.out.println("Advertencia: Book sin información de autor.");
                book.setAutor(null);
            }

            Book bookGuardadoEnDB = libroService.saveBook(book);
            System.out.println("\n✅ Book guardado exitosamente: ");
            System.out.println("ID_GUTENDEX: " + bookDTO.getId_libro() + " -> " + bookGuardadoEnDB);
        }
    }

    private Author procesarAutor(AuthorDTO authorDTO) {
        Optional<Author> autorExistente = authorService.findAuthorByName(authorDTO.getNombre());
        if (autorExistente.isPresent()) {
            return autorExistente.get();
        } else {
            Author nuevoAuthor = new Author();
            nuevoAuthor.setNombre(authorDTO.getNombre());
            nuevoAuthor.setNacimiento(authorDTO.getNacimiento());
            nuevoAuthor.setFallecimiento(authorDTO.getFallecimiento());
            return authorRepository.save(nuevoAuthor);
        }
    }

    private void imprimirLibros(List<Book> books) {
        books.forEach(book -> {
            System.out.println("-------------------------------------------");
            System.out.println("📚 Título:     " + book.getTitulo());
            System.out.println("👤 Author:      " + (book.getAutor() != null ? book.getAutor().getNombre() : "N/A"));
            System.out.println("🌐 Idioma:     " + book.getIdioma());
            System.out.println("⬇️ Descargas:  " + book.getDescargas());
        });
        System.out.println("-------------------------------------------\n");
    }

    private void imprimirAutores(List<Author> autores) {
        autores.forEach(author -> {
            System.out.println("-------------------------------------------");
            System.out.println("👤 Nombre:         " + author.getNombre());
            System.out.println("🗓️ Nacimiento:     " + (author.getNacimiento() != null ? author.getNacimiento() : "N/A"));
            System.out.println("⚰️ Fallecimiento:  " + (author.getFallecimiento() != null ? author.getFallecimiento() : "N/A"));
            if (author.getLibros() != null && !author.getLibros().isEmpty()) {
                System.out.println("📚 Libros:         " + author.getLibros().stream()
                        .map(Book::getTitulo)
                        .collect(Collectors.joining("; ")));
            }
        });
        System.out.println("-------------------------------------------\n");
    }

    private int leerOpcionEntero() {
        try {
            int opcion = teclado.nextInt();
            teclado.nextLine();
            return opcion;
        } catch (InputMismatchException e) {
            System.out.println("❌ Entrada inválida. Se esperaba un número.");
            teclado.nextLine();
            return -1;
        }
    }
}



