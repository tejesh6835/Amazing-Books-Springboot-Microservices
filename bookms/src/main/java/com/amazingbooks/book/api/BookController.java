package com.amazingbooks.book.api;

import com.amazingbooks.book.model.Book;
import com.amazingbooks.book.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Books", description = "Book management APIs")
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @Operation(summary = "Get all books")
    @GetMapping
    public List<Book> list() {
        return service.list();
    }

    @Operation(summary = "Get book by ISBN")
    @GetMapping("/{isbn}")
    public Book get(@PathVariable String isbn) {
        return service.get(isbn);
    }

    @Operation(summary = "Create a new book")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody Book book) {
        return service.create(book);
    }

    @Operation(summary = "Update book details")
    @PutMapping("/{isbn}")
    public Book update(@PathVariable String isbn, @Valid @RequestBody Book book) {
        return service.update(isbn, book);
    }

    @Operation(summary = "Delete book by ISBN")
    @DeleteMapping("/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String isbn) {
        service.delete(isbn);
    }

    @Operation(summary = "Issue copies of a book")
    @PostMapping("/{isbn}/issue")
    public Book issueCopies(
            @PathVariable String isbn,
            @RequestParam @Min(1) int copies
    ) {
        return service.issueCopies(isbn, copies);
    }

    @Operation(summary = "Return copies of a book")
    @PostMapping("/{isbn}/return")
    public Book returnCopies(
            @PathVariable String isbn,
            @RequestParam @Min(1) int copies
    ) {
        return service.returnCopies(isbn, copies);
    }
}
