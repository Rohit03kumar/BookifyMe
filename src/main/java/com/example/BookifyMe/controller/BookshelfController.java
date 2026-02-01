package com.example.BookifyMe.controller;

import com.example.BookifyMe.model.User;
import com.example.BookifyMe.service.BookshelfService;
import com.example.BookifyMe.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookshelf")
@CrossOrigin
public class BookshelfController {

    private final BookshelfService bookshelfService;
    private final UserService userService;

    public BookshelfController(
            BookshelfService bookshelfService,
            UserService userService
    ) {
        this.bookshelfService = bookshelfService;
        this.userService = userService;
    }

    @GetMapping
    public Map<String, Object> getShelf(@RequestHeader("Authorization") String auth) {
        User user = userService.getUserFromToken(auth);
        return Map.of(
                "bookshelves",
                bookshelfService.getUserBookshelf(user.getId())
        );
    }

    @PostMapping("/add")
    public Map<String, String> addToShelf(
            @RequestHeader("Authorization") String auth,
            @RequestBody Map<String, String> body
    ) {
        User user = userService.getUserFromToken(auth);

        bookshelfService.addOrMoveBook(
                user,
                body.get("book_id"),
                body.get("shelf_type")
        );

        return Map.of("message", "Book added successfully");
    }

}
