package com.mealplanner.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dishes")
public class Dish {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String category;

    @TableField("health_score")
    private Integer healthScore;

    @TableField("skill_level")
    private Integer skillLevel;

    @TableField("taste_score")
    private Integer tasteScore;

    @TableField("cooking_time")
    private Integer cookingTime;

    private String tags;

    private String source;

    @TableField("is_active")
    @TableLogic
    private Integer isActive;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
