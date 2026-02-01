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

    private String title;

    @ElementCollection
    private List<String> authors;

    @Column(length = 5000)
    private String description;

    @ElementCollection
    private List<String> categories;

    private Double averageRating;

    private Integer pageCount;

    private String thumbnail;

    /* =========================
       DTO CONVERTER
       ========================= */
    public Map<String, Object> toDto() {
        return Map.of(
                "id", this.googleBooksId,
                "volumeInfo", Map.of(
                        "title", this.title,
                        "authors", this.authors != null ? this.authors : List.of(),
                        "description", this.description,
                        "categories", this.categories,
                        "averageRating", this.averageRating,
                        "pageCount", this.pageCount,
                        "imageLinks", Map.of(
                                "thumbnail", this.thumbnail
                        )
                )
        );
    }

    /* =========================
       GOOGLE BOOKS MAPPER
       ========================= */
    @SuppressWarnings("unchecked")
    public static Book fromGoogleBooks(Map<String, Object> item) {

        Map<String, Object> volumeInfo =
                (Map<String, Object>) item.get("volumeInfo");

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
