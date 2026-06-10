package com.mealplanner.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class MealPlanVO {
    private Long id;
    private LocalDate weekStart;
    private String mood;
    private String status;
    private Map<Integer, DayPlan> days;
    private NutritionSummaryDTO nutritionSummary;

    @Data
    public static class DayPlan {
        private int dayOfWeek;
        private LocalDate date;
        private String dayType;
        private Meal breakfast;
        private Meal lunch;
        private Meal dinner;
    }

    @Data
    public static class Meal {
        private String mealType;
        private boolean eatOut;
        private List<DishVO> dishes;
    }

    @Data
    public static class DishVO {
        private Long id;
        private String name;
        private String category;
        private int healthScore;
        private int skillLevel;
        private int tasteScore;
        private String tags;
    }
}
