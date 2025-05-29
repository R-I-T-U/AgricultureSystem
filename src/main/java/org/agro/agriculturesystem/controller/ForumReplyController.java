package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.ForumReplyDTO;
import org.agro.agriculturesystem.model.ForumReply;
import org.agro.agriculturesystem.service.ForumReplyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/forum/replies")
public class ForumReplyController {
    private final ForumReplyService forumReplyService;

    public ForumReplyController(ForumReplyService forumReplyService) {
        this.forumReplyService = forumReplyService;
    }

    @PostMapping
    public ResponseEntity<?> addForumReply(@RequestBody ForumReplyDTO forumReply, HttpSession session) {
        int userId = (Integer) session.getAttribute("userId");
        if(userId == 0) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", "error",
                    "message", "user not logged in"
            ));
        }
        forumReply.setUserId(userId);

        try{

        }
    }
}
