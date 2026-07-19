package com.example.bookmanagement.controllers;

import com.example.bookmanagement.models.dto.BookCreateDTO;
import com.example.bookmanagement.models.dto.BookUpdateStockDTO;
import com.example.bookmanagement.models.entities.Book;
import com.example.bookmanagement.models.services.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<Book> createBook(@ModelAttribute BookCreateDTO dto) {
        Book book = bookService.createBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<Book> updateBookStock(@PathVariable Long id,
                                                 @Valid @RequestBody BookUpdateStockDTO dto) {
        Book book = bookService.updateStock(id, dto);
        return ResponseEntity.ok(book);
    }
}
