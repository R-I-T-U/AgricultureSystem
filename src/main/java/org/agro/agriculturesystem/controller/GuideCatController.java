package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.dto.GuideDTO;
import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.service.GuideCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class GuideCatController {

    @Autowired
    private GuideCategoryService guideCategoryService;

    @PostMapping("/addGuideCategory")
    public String addGuideCatgory(@ModelAttribute("guide") GuideDTO guideDTO) {
        try{
            guideCategoryService.saveGuideCat(guideDTO);
            return "adminGuides";
        }catch (Exception e){
            return "error"+e.getMessage();
        }
    }

    @GetMapping
    public String showGuideCategories(Model model) {
        List<GuideCategory> categories = guideCategoryService.getAllCategories();
        System.out.println("Categories found: " + categories.size());

        model.addAttribute("categories",categories);
        return "adminGuides";
    }
}
