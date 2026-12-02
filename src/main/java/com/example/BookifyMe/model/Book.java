package com.example.BookifyMe.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Data
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String googleBooksId;

    @Column(columnDefinition = "TEXT")
    private String title;

    @ElementCollection
    private List<String> authors;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    private List<String> categories;

    private Double averageRating;

    private Integer pageCount;

    @Column(columnDefinition = "TEXT")
    private String thumbnail;

    /* =========================
       DTO CONVERTER
       ========================= */
    public Map<String, Object> toDto() {
        Map<String, Object> imageLinks = new HashMap<>();
        imageLinks.put("thumbnail", this.thumbnail);

        Map<String, Object> volumeInfo = new HashMap<>();
        volumeInfo.put("title", this.title);
        volumeInfo.put("authors", this.authors != null ? this.authors : List.of());
        volumeInfo.put("description", this.description);
        volumeInfo.put("categories", this.categories != null ? this.categories : List.of());
        volumeInfo.put("averageRating", this.averageRating);
        volumeInfo.put("pageCount", this.pageCount);
        volumeInfo.put("imageLinks", imageLinks);

        Map<String, Object> dto = new HashMap<>();
        dto.put("id", this.googleBooksId);
        dto.put("volumeInfo", volumeInfo);
        return dto;
    }

    /* =========================
       GOOGLE BOOKS MAPPER
       ========================= */
    @SuppressWarnings("unchecked")
    public static Book fromGoogleBooks(Map<String, Object> item) {

        Map<String, Object> volumeInfo
                = (Map<String, Object>) item.get("volumeInfo");

        Book book = new Book();
        book.setGoogleBooksId((String) item.get("id"));
        book.setTitle((String) volumeInfo.get("title"));
        book.setDescription((String) volumeInfo.getOrDefault("description", ""));
        book.setAverageRating(
                volumeInfo.get("averageRating") != null
                ? ((Number) volumeInfo.get("averageRating")).doubleValue()
                : null
        );
        book.setPageCount(
                volumeInfo.get("pageCount") != null
                ? ((Number) volumeInfo.get("pageCount")).intValue()
                : null
        );

        // authors
        Object authorsObj = volumeInfo.get("authors");
        if (authorsObj instanceof List<?>) {
            book.setAuthors((List<String>) authorsObj);
        }

        // categories
        Object categoriesObj = volumeInfo.get("categories");
        if (categoriesObj instanceof List<?>) {
            book.setCategories((List<String>) categoriesObj);
        }

        // thumbnail
        Object imageLinksObj = volumeInfo.get("imageLinks");
        if (imageLinksObj instanceof Map<?, ?> imageLinks) {
            book.setThumbnail((String) imageLinks.get("thumbnail"));
        }

        return book;
    }
}
