package com.mealplanner.controller;

import com.mealplanner.dto.MealPlanVO;
import com.mealplanner.dto.WeeklyPlanRequest;
import com.mealplanner.service.WeeklyPlanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/plans")
public class WeeklyPlanController {

    private final WeeklyPlanService weeklyPlanService;

    public WeeklyPlanController(WeeklyPlanService weeklyPlanService) {
        this.weeklyPlanService = weeklyPlanService;
    }

    @PostMapping("/generate")
    public ResponseEntity<MealPlanVO> generate(@Valid @RequestBody WeeklyPlanRequest request) {
        return ResponseEntity.ok(weeklyPlanService.generatePlan(request.getWeekStart(), request.getMood()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MealPlanVO> getById(@PathVariable Long id) {
        MealPlanVO plan = weeklyPlanService.getPlanById(id);
        if (plan == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/by-week")
    public ResponseEntity<MealPlanVO> getByWeek(@RequestParam("weekStart") LocalDate weekStart) {
        return ResponseEntity.ok(weeklyPlanService.getPlanByWeek(weekStart));
    }

    @PostMapping("/{planId}/refresh")
    public ResponseEntity<MealPlanVO.Meal> refreshMeal(
            @PathVariable Long planId,
            @RequestParam int dayOfWeek,
            @RequestParam String mealType,
            @RequestParam(required = false, defaultValue = "normal") String mood) {
        return ResponseEntity.ok(weeklyPlanService.refreshMeal(planId, dayOfWeek, mealType, mood));
    }

    @PostMapping("/{planId}/confirm")
    public ResponseEntity<Void> confirm(@PathVariable Long planId) {
        weeklyPlanService.confirmPlan(planId);
        return ResponseEntity.ok().build();
    }
}