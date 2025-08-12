package org.agro.agriculturesystem.controller;

import org.agro.agriculturesystem.model.WeatherImpact;
import org.agro.agriculturesystem.service.WeatherImpactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/weather-impact")
public class WeatherImpactController {
    @Autowired
    private WeatherImpactService service;

    @GetMapping
    public String listWeatherImpacts(Model model) {
        model.addAttribute("impacts", service.getAllWeatherImpacts());
        return "admin/weather-impact/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("impact", new WeatherImpact());
        return "admin/weather-impact/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        WeatherImpact impact = service.getWeatherImpactById(id);
        if (impact == null) {
            return "redirect:/admin/weather-impact";
        }
        model.addAttribute("impact", impact);
        return "admin/weather-impact/form";
    }

    @PostMapping("/save")
    public String saveWeatherImpact(@ModelAttribute WeatherImpact impact,
                                    BindingResult result,
                                    RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/weather-impact/form";
        }

        try {
            if (impact.getId() == null) {
                service.createWeatherImpact(impact);
                redirectAttributes.addFlashAttribute("success", "Weather impact created successfully");
            } else {
                service.updateWeatherImpact(impact.getId(), impact);
                redirectAttributes.addFlashAttribute("success", "Weather impact updated successfully");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/weather-impact/add";
        }

        return "redirect:/admin/weather-impact";
    }

    @GetMapping("/delete/{id}")
    public String deleteWeatherImpact(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.deleteWeatherImpact(id);
        redirectAttributes.addFlashAttribute("success", "Weather impact deleted successfully");
        return "redirect:/admin/weather-impact";
    }
}