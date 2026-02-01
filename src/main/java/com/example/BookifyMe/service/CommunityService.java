package com.example.BookifyMe.service;

import com.example.BookifyMe.model.GroupMember;
import com.example.BookifyMe.model.ReadingGroup;
import com.example.BookifyMe.model.User;
import com.example.BookifyMe.repository.GroupMemberRepository;
import com.example.BookifyMe.repository.GroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CommunityService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;

    public CommunityService(
            GroupRepository groupRepository,
            GroupMemberRepository groupMemberRepository
    ) {
        this.groupRepository = groupRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    /* ============================
       GET ALL PUBLIC GROUPS
       ============================ */
    public List<ReadingGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    /* ============================
       CREATE GROUP (OPTIONAL)
       ============================ */
    public ReadingGroup createGroup(String name, String description, User owner) {

        Optional<ReadingGroup> existing =
                groupRepository.findByName(name);

        if (existing.isPresent()) {
            throw new RuntimeException("Group already exists");
        }

        ReadingGroup group = new ReadingGroup();
        group.setName(name);
        group.setDescription(description);
        group.setCreatedBy(owner);

        return groupRepository.save(group);
    }

    /* ============================
       JOIN GROUP
       ============================ */
    public void joinGroup(User user, Long groupId) {

        ReadingGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        // prevent duplicate join
        Optional<GroupMember> existing =
                groupMemberRepository.findByGroupAndUser(group, user);

        if (existing.isPresent()) {
            return;
        }

        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUser(user);

        groupMemberRepository.save(member);
    }

    /* ============================
       LEAVE GROUP
       ============================ */
    public void leaveGroup(User user, Long groupId) {

        ReadingGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        groupMemberRepository.findByGroupAndUser(group, user)
                .ifPresent(groupMemberRepository::delete);
    }

    /* ============================
       USER GROUPS
       ============================ */
    public List<GroupMember> getUserGroups(Long userId) {
        return groupMemberRepository.findByUserId(userId);
    }
}
