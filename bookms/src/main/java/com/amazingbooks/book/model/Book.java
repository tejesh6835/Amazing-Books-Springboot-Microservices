package com.amazingbooks.book.model;

import com.amazingbooks.book.validation.Create;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Book {

    @Id
    @NotBlank(groups = Create.class)
    private String isbn;

    @NotBlank
    private String title;

    @NotBlank
    private String author;

    private LocalDate publishedDate;

    @Min(0)
    private int totalCopies;

    @Min(0)
    private int issuedCopies;
}
