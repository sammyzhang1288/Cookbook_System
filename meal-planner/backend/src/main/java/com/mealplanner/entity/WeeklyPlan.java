package com.mealplanner.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("weekly_plans")
public class WeeklyPlan {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("week_start")
    private LocalDate weekStart;

    private String mood;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
