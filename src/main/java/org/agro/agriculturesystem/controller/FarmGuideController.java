package org.agro.agriculturesystem.controller;

import jakarta.servlet.http.HttpSession;
import org.agro.agriculturesystem.dto.FarmGuideDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.model.GuideCategory;
import org.agro.agriculturesystem.service.FarmGuideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class FarmGuideController {

    @Autowired
    private FarmGuideService farmGuideService;

    @PostMapping(value = "/createFarmGuide")
    public String createFarmGuide(@ModelAttribute("farmGuide") FarmGuideDTO farmGuideDTO) {
        try{
            farmGuideService.addFarmGuide(farmGuideDTO);
            return "redirect:/adminGuides";
        }catch (Exception e){
            return "error"+e.getMessage();
        }
    }

}