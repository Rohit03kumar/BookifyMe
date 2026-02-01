package com.example.BookifyMe.controller;

import com.example.BookifyMe.service.GoogleBooksService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/books")
@CrossOrigin
public class BooksController {

    private final GoogleBooksService googleBooksService;

    public BooksController(GoogleBooksService googleBooksService) {
        this.googleBooksService = googleBooksService;
    }

    @GetMapping("/search")
    public Map<String, Object> searchBooks(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return googleBooksService.searchBooks(q, limit);
    }
}
