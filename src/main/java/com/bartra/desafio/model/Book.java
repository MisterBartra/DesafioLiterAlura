

package com.bartra.desafio.model;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name= "libros")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String idioma;
    private int descargas;

    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Author author;

    @Override
    public String toString() {
        return "Book{" +"id=" + id +", titulo='" + titulo + '\'' +", idioma='" + idioma + '\'' +
                ", descargas=" + descargas +", author=" + author;
    }
}