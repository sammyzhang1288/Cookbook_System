package com.mealplanner.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class WeeklyPlanRequest {
    @NotNull(message = "周起始日期不能为空")
    private LocalDate weekStart;

    private String mood = "normal";
}
