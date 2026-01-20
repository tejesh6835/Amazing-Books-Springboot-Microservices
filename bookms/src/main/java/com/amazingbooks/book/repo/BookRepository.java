package com.amazingbooks.book.repo;

import com.amazingbooks.book.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, String> {}
