package com.amazingbooks.issue.dto;

import lombok.Data;

@Data
public class BookDto {

    private String isbn;
    private String title;
    private String author;
    private int totalCopies;
    private int issuedCopies;
}
