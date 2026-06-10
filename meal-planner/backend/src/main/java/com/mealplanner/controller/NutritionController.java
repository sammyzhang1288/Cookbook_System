package com.mealplanner.controller;

import com.mealplanner.dto.NutritionSummaryDTO;
import com.mealplanner.service.NutritionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/nutrition")
public class NutritionController {

    private final NutritionService nutritionService;

    public NutritionController(NutritionService nutritionService) {
        this.nutritionService = nutritionService;
    }

    @GetMapping("/{planId}")
    public ResponseEntity<NutritionSummaryDTO> getSummary(@PathVariable Long planId) {
        return ResponseEntity.ok(nutritionService.calculate(planId));
    }
}
