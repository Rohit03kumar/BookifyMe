package com.example.BookifyMe.service;

import com.example.BookifyMe.model.Bookshelf;
import com.example.BookifyMe.repository.BookshelfRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class StatisticsService {

    private final BookshelfRepository bookshelfRepository;

    public StatisticsService(BookshelfRepository bookshelfRepository) {
        this.bookshelfRepository = bookshelfRepository;
    }

    /* ============================
       USER READING STATISTICS
       ============================ */
    public StatsResponse getUserStats(Long userId) {

        List<Bookshelf> shelves = bookshelfRepository.findByUserId(userId);

        long totalBooksRead = shelves.stream()
                .filter(s -> s.getShelfType() == Bookshelf.ShelfType.FINISHED)
                .count();

        int totalPagesRead = shelves.stream()
                .filter(s -> s.getShelfType() == Bookshelf.ShelfType.FINISHED)
                .map(s -> s.getBook().getPageCount())
                .filter(p -> p != null)
                .mapToInt(Integer::intValue)
                .sum();

        Set<String> uniqueGenres = new HashSet<>();

        shelves.stream()
                .map(s -> s.getBook().getCategories())
                .filter(c -> c != null)
                .forEach(uniqueGenres::addAll);

        return new StatsResponse(
                totalBooksRead,
                totalPagesRead,
                uniqueGenres.size()
        );
    }

    /* ============================
       RESPONSE DTO
       ============================ */
    public record StatsResponse(
            long total_books_read,
            int total_pages_read,
            int unique_genres
    ) {}
}
