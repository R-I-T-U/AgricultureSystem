package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.FarmGuideDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.service.FarmGuideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class FarmGuideController {

    @Autowired
    private FarmGuideService farmGuideService;

    @PostMapping(value = "/createFarmGuide")
    public String createFarmGuide(@ModelAttribute("farmGuide") FarmGuideDTO farmGuideDTO, HttpSession session) {
        try{
            Integer userId = (Integer) session.getAttribute("userId");

            farmGuideService.addFarmGuide(farmGuideDTO, userId);
            return "redirect:/adminGuides";
        }catch (Exception e){
            return "redirect:/adminGuides?error=" + e.getMessage();
        }
    }

    // DELETE category
    @DeleteMapping("/deleteFarmGuide/{id}")
    public ResponseEntity<String> deleteFarmGuide(@PathVariable int id) {
        try {
            farmGuideService.deleteFarmGuide(id);
            return ResponseEntity.ok("Guide deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/getFarmGuide/{id}")
    @ResponseBody
    public FarmGuide getFarmGuideById(@PathVariable int id) {
        return farmGuideService.getFarmGuideById(id);
    }

    @PostMapping("/updateFarmGuide/{id}")
    public String updateFarmGuideById(@PathVariable int id, @ModelAttribute("guide") FarmGuideDTO farmGuideDTO, HttpSession session) {
        try{
            Integer userId = (Integer) session.getAttribute("userId");

            farmGuideService.addFarmGuide(farmGuideDTO, userId);

            farmGuideService.updateFarmGuide(farmGuideDTO, id, userId);
            return "redirect:/adminGuides";
        }catch (Exception e){
            return "redirect:/adminGuides?error=" + e.getMessage();
        }

    }

    @GetMapping("/guides/{slug}")
    public String viewGuideBySlug(@PathVariable String slug, Model model) {
        FarmGuide guide = farmGuideService.getFarmGuideBySlug(slug);
        model.addAttribute("guide", guide);
        return "admin/readAGuide";
    }
}