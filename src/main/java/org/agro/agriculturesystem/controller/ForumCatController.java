package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.ForumCatDTO;
import org.agro.agriculturesystem.model.ForumCategory;
import org.agro.agriculturesystem.service.ForumCatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ForumCatController {

    @Autowired
    private ForumCatService forumCatService;

    @PostMapping("/addForumCategory")
    public String addForumCategory(@ModelAttribute("forum") ForumCatDTO forumCatDTO) {
        forumCatService.addForumCat(forumCatDTO);
        return "redirect:/forums";
    }

    @GetMapping("forums")
    public String forums(HttpSession session, Model model) {
//        if (session.getAttribute("userId") == null || session.getAttribute("role") == null) {
//            return "admin/login";
//        }
        List<ForumCategory> forumCategories = forumCatService.getAllCategories();
        model.addAttribute("fcategories", forumCategories);
        return "admin/forums";
    }


    @DeleteMapping("/deleteForumCategory/{id}")
    public ResponseEntity<String> deleteForumCategory(@PathVariable int id) {
        try {
            forumCatService.deleteForumCategory(id);
            return ResponseEntity.ok("Forum category deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/getForumCategory/{id}")
    @ResponseBody
    public ForumCategory getForumCategoryById(@PathVariable int id) {
        return forumCatService.getCategoryById(id);
    }

    @PostMapping("/updateForumCategory/{id}")
    public String updateForumCategory(@PathVariable int id, @ModelAttribute("forum") ForumCatDTO forumCatDTO) {
        forumCatService.updateForumCategory(id, forumCatDTO);
        return "redirect:/adminForums";
    }
}