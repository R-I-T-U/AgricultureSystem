package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.dto.FarmGuideDTO;
import org.agro.agriculturesystem.model.FarmGuide;
import org.agro.agriculturesystem.service.FarmGuideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class FarmGuideController {

    @Autowired
    private FarmGuideService farmGuideService;

    @PostMapping("/createFarmGuide")
    public ResponseEntity<FarmGuide> createFarmGuide(@RequestBody FarmGuideDTO farmGuideDTO) {
        try {
            FarmGuide createdGuide = farmGuideService.addFarmGuide(farmGuideDTO);
            return ResponseEntity.ok(createdGuide);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // Optional: Health check or test endpoint
    @GetMapping("/ping")
    public String ping() {
        return "FarmGuide API is alive! 🌱";
    }
}
