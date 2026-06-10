package com.mealplanner.dto;

import lombok.Data;
import java.util.List;

@Data
public class NutritionSummaryDTO {
    private double averageHealthScore;
    private int highHealthMeals;
    private int lowHealthMeals;
    private List<DishFrequency> topDishes;
    private String suggestion;

    @Data
    public static class DishFrequency {
        private String dishName;
        private int count;
    }
}
