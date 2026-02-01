package com.example.BookifyMe.repository;

import com.example.BookifyMe.model.GroupMember;
import com.example.BookifyMe.model.ReadingGroup;
import com.example.BookifyMe.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    Optional<GroupMember> findByGroupAndUser(ReadingGroup group, User user);

    List<GroupMember> findByUserId(Long userId);

    List<GroupMember> findByGroupId(Long groupId);
}
