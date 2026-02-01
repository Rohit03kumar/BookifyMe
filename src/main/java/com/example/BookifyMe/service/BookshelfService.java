package com.example.BookifyMe.service;

import com.example.BookifyMe.model.Book;
import com.example.BookifyMe.model.Bookshelf;
import com.example.BookifyMe.model.User;
import com.example.BookifyMe.repository.BookRepository;
import com.example.BookifyMe.repository.BookshelfRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookshelfService {

    private final BookshelfRepository bookshelfRepository;
    private final BookRepository bookRepository;

    public BookshelfService(
            BookshelfRepository bookshelfRepository,
            BookRepository bookRepository
    ) {
        this.bookshelfRepository = bookshelfRepository;
        this.bookRepository = bookRepository;
    }

    /* ============================
       GET USER BOOKSHELF
       ============================ */
    public Map<String, List<Map<String, Object>>> getUserBookshelf(Long userId) {

        List<Bookshelf> shelves = bookshelfRepository.findByUserId(userId);

        return shelves.stream()
                .collect(Collectors.groupingBy(
                        shelf -> shelf.getShelfType().name().toLowerCase(),
                        Collectors.mapping(
                                shelf -> Map.of(
                                        "book", shelf.getBook().toDto(),
                                        "shelf_type", shelf.getShelfType().name().toLowerCase()
                                ),
                                Collectors.toList()
                        )
                ));
    }

    /* ============================
       ADD OR MOVE BOOK
       ============================ */
    public void addOrMoveBook(
            User user,
            String googleBookId,
            String shelfType
    ) {

        // 1️⃣ Find book (must already exist from GoogleBooksService)
        Book book = bookRepository.findByGoogleBooksId(googleBookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        // 2️⃣ Remove existing shelf entry (move logic)
        bookshelfRepository.findByUserAndBook(user, book)
                .ifPresent(bookshelfRepository::delete);

        // 3️⃣ Create new shelf entry
        Bookshelf shelf = new Bookshelf();
        shelf.setUser(user);
        shelf.setBook(book);
        shelf.setShelfType(
                Bookshelf.ShelfType.valueOf(shelfType.toUpperCase())
        );

        bookshelfRepository.save(shelf);
    }

    /* ============================
       READING STATS
       ============================ */
    public Map<String, Object> getStats(Long userId) {

        List<Bookshelf> shelves = bookshelfRepository.findByUserId(userId);

        long reading = shelves.stream()
                .filter(s -> s.getShelfType() == Bookshelf.ShelfType.READING)
                .count();

        long finished = shelves.stream()
                .filter(s -> s.getShelfType() == Bookshelf.ShelfType.FINISHED)
                .count();

        long wantToRead = shelves.stream()
                .filter(s -> s.getShelfType() == Bookshelf.ShelfType.WANTTOREAD)
                .count();

        return Map.of(
                "reading", reading,
                "finished", finished,
                "wantToRead", wantToRead,
                "total", shelves.size()
        );
    }
}
