package com.mealplanner.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("meal_plan_items")
public class MealPlanItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("plan_id")
    private Long planId;

    @TableField("day_of_week")
    private Integer dayOfWeek;

    @TableField("meal_type")
    private String mealType;

    @TableField("dish_id")
    private Long dishId;

    @TableField("is_eat_out")
    private Integer isEatOut;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
