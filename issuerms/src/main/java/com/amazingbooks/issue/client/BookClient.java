package com.amazingbooks.issue.client;

import com.amazingbooks.issue.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "bookms",
        configuration = {FeignConfig.class}
)
public interface BookClient {

    @GetMapping("/api/books/{isbn}")
    BookDto getBook(
            @PathVariable("isbn") String isbn
    );

    @PostMapping("/api/books/{isbn}/issue")
    BookDto issueCopies(
            @PathVariable("isbn") String isbn,
            @RequestParam("copies") int copies
    );

    @PostMapping("/api/books/{isbn}/return")
    BookDto returnCopies(
            @PathVariable("isbn") String isbn,
            @RequestParam("copies") int copies
    );
}
