package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.GuideDTO;
import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.service.GuideCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class GuideCatController {

    @Autowired
    private GuideCategoryService guideCategoryService;

    @PostMapping("/addGuideCategory")
    public String addGuideCatgory(@ModelAttribute("guide") GuideDTO guideDTO) {
        try{
            guideCategoryService.saveGuideCat(guideDTO);
            return "redirect:/adminGuides";
        }catch (Exception e){
            return "error"+e.getMessage();
        }
    }

    @Autowired
    public GuideCatController(GuideCategoryService categoryService) {
        this.guideCategoryService = categoryService;
    }

    @GetMapping("adminGuides")
    public String adminGuides(Model model, HttpSession session) {
        List<GuideCategory> categories = guideCategoryService.getAllCategories();
        model.addAttribute("categories", categories);
//        if (session.getAttribute("userId") == null || session.getAttribute("role") == null) {
//            return "admin/login";
//        }
        return "admin/guides";
    }

    @DeleteMapping("/deleteGuideCategory/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteGuideCategory(@PathVariable("id") int id,
                                                 @RequestHeader("X-CSRF-TOKEN") String csrfToken) {
        try {
            guideCategoryService.deleteGuideCategory(id);
            return ResponseEntity.ok().body(Map.of(
                    "status", "success",
                    "message", "Category deleted successfully"
            ));
        } catch (GuideCategoryService.CategoryDeletionException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to delete category"
            ));
        }
    }

}
