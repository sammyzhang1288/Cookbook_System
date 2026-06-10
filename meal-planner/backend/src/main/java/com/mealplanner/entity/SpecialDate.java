package com.mealplanner.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("special_dates")
public class SpecialDate {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("special_date")
    private LocalDate specialDate;

    private String type;

    private String label;

    private Integer importance;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
