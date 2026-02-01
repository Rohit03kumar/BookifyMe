package com.example.BookifyMe.repository;

import com.example.BookifyMe.model.GroupMember;
import com.example.BookifyMe.model.ReadingGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupRepository extends JpaRepository<ReadingGroup, Long> {

    Optional<ReadingGroup> findByName(String name);
}