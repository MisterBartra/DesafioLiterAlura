package com.bartra.desafio.model;

import com.bartra.desafio.dto.AuthorDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name= "autores")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private Integer nacimiento;
    private Integer fallecimiento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Book> books = new ArrayList<>();

    public Author(AuthorDTO authorDTO) {
        this.nombre = String.valueOf(authorDTO.getNombre());
        this.nacimiento = Integer.valueOf(authorDTO.getNacimiento());
        this.fallecimiento = Integer.valueOf(authorDTO.getFallecimiento());
    }

    @Override
    public String toString() {
        return " nombre='" + nombre + '\'' + ", nacimiento=" + nacimiento + ", fallecimiento=" + fallecimiento;
    }
}