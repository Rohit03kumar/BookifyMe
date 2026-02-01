package com.example.BookifyMe.repository;

import com.example.BookifyMe.model.Bookshelf;
import com.example.BookifyMe.model.Book;
import com.example.BookifyMe.model.User;
import com.example.BookifyMe.model.Bookshelf.ShelfType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookshelfRepository extends JpaRepository<Bookshelf, Long> {

    List<Bookshelf> findByUserId(Long userId);

    Optional<Bookshelf> findByUserAndBook(User user, Book book);

    List<Bookshelf> findByUserIdAndShelfType(Long userId, ShelfType shelfType);

    void deleteByUserIdAndBookId(Long userId, Long bookId);
}
