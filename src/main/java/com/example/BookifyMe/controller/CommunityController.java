package com.example.BookifyMe.controller;

import com.example.BookifyMe.model.User;
import com.example.BookifyMe.service.CommunityService;
import com.example.BookifyMe.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/community")
@CrossOrigin
public class CommunityController {

    private final CommunityService communityService;
    private final UserService userService;

    public CommunityController(
            CommunityService communityService,
            UserService userService
    ) {
        this.communityService = communityService;
        this.userService = userService;
    }

    @GetMapping("/groups")
    public Object getGroups() {
        return communityService.getAllGroups();
    }

    @PostMapping("/join/{groupId}")
    public void joinGroup(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long groupId
    ) {
        User user = userService.getUserFromToken(auth);
        communityService.joinGroup(user, groupId);
    }

    @PostMapping("/leave/{groupId}")
    public void leaveGroup(
            @RequestHeader("Authorization") String auth,
            @PathVariable Long groupId
    ) {
        User user = userService.getUserFromToken(auth);
        communityService.leaveGroup(user, groupId);
    }
}
