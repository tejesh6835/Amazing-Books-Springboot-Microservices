package com.amazingbooks.book.service;

import com.amazingbooks.book.model.Book;
import com.amazingbooks.book.repo.BookRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public List<Book> list() {
        return repo.findAll();
    }

    public Book get(String isbn) {
        return repo.findById(isbn)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Book not found: " + isbn
                        )
                );
    }

    @Transactional
    public Book create(Book book) {
        if (book.getIssuedCopies() > book.getTotalCopies()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Issued copies cannot exceed total copies"
            );
        }

        return repo.save(book);
    }

    @Transactional
    public Book update(String isbn, Book book) {
        Book existing = get(isbn);

        if (book.getIssuedCopies() > book.getTotalCopies()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Issued copies cannot exceed total copies"
            );
        }

        book.setIsbn(existing.getIsbn());
        return repo.save(book);
    }

    @Transactional
    public void delete(String isbn) {
        Book book = get(isbn);

        if (book.getIssuedCopies() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete book with issued copies"
            );
        }

        repo.deleteById(isbn);
    }

    @Transactional
    public Book issueCopies(String isbn, int copies) {
        if (copies <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "copies must be greater than 0"
            );
        }

        Book book = get(isbn);
        int available = book.getTotalCopies() - book.getIssuedCopies();

        if (copies > available) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough copies. Available=" + available
            );
        }

        book.setIssuedCopies(book.getIssuedCopies() + copies);
        return repo.save(book);
    }

    @Transactional
    public Book returnCopies(String isbn, int copies) {
        if (copies <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "copies must be greater than 0"
            );
        }

        Book book = get(isbn);
        book.setIssuedCopies(
                Math.max(0, book.getIssuedCopies() - copies)
        );

        return repo.save(book);
    }
}
