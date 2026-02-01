package com.example.BookifyMe.service;

import com.example.BookifyMe.model.Book;
import com.example.BookifyMe.repository.BookRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GoogleBooksService {

    @Value("${google.books.api.key}")
    private String apiKey;

    @Value("${google.books.base.url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final BookRepository bookRepository;

    public GoogleBooksService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> searchBooks(String query, int limit) {

        String url = baseUrl +
                "?q=" + query +
                "&maxResults=" + limit +
                "&key=" + apiKey;

        Map<String, Object> googleResponse =
                restTemplate.getForObject(url, Map.class);

        List<Map<String, Object>> frontendItems = new ArrayList<>();

        if (googleResponse != null && googleResponse.containsKey("items")) {

            List<Map<String, Object>> items =
                    (List<Map<String, Object>>) googleResponse.get("items");

            for (Map<String, Object> item : items) {

                // 1️⃣ Save to DB if not exists
                String googleId = (String) item.get("id");
                bookRepository.findByGoogleBooksId(googleId)
                        .orElseGet(() -> bookRepository.save(
                                Book.fromGoogleBooks(item)
                        ));

                // 2️⃣ Send RAW Google-style object to frontend
                frontendItems.add(item);
            }
        }

        // ⚠️ KEY POINT: return "items", not "books"
        return Map.of("items", frontendItems);
    }
}
