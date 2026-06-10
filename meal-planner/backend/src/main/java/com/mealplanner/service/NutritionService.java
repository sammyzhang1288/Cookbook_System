package com.mealplanner.service;

import com.mealplanner.dto.NutritionSummaryDTO;
import com.mealplanner.entity.Dish;
import com.mealplanner.entity.MealPlanItem;
import com.mealplanner.mapper.MealPlanItemMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NutritionService {

    private final MealPlanItemMapper mealPlanItemMapper;
    private final DishService dishService;

    public NutritionService(MealPlanItemMapper mealPlanItemMapper, DishService dishService) {
        this.mealPlanItemMapper = mealPlanItemMapper;
        this.dishService = dishService;
    }

    public NutritionSummaryDTO calculate(Long planId) {
        List<MealPlanItem> items = mealPlanItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MealPlanItem>()
                        .eq(MealPlanItem::getPlanId, planId)
                        .isNotNull(MealPlanItem::getDishId));

        List<Dish> dishes = new ArrayList<>();
        Map<String, Integer> dishFreq = new HashMap<>();
        Map<String, Integer> mealScore = new HashMap<>(); // mealType -> total score for health checks

        for (MealPlanItem item : items) {
            if (item.getDishId() != null) {
                Dish dish = dishService.getById(item.getDishId());
                if (dish != null) {
                    dishes.add(dish);
                    dishFreq.merge(dish.getName(), 1, Integer::sum);
                    String mealKey = item.getMealType();
                    mealScore.merge(mealKey, dish.getHealthScore(), Integer::sum);
                }
            }
        }

        if (dishes.isEmpty()) {
            NutritionSummaryDTO empty = new NutritionSummaryDTO();
            empty.setAverageHealthScore(0);
            empty.setHighHealthMeals(0);
            empty.setLowHealthMeals(0);
            empty.setSuggestion("本周暂无菜品数据");
            return empty;
        }

        // 平均健康评分
        double avg = dishes.stream().mapToInt(Dish::getHealthScore).average().orElse(0);

        // 高健康（4-5分）和低健康（1-2分）餐数
        long highCount = dishes.stream().filter(d -> d.getHealthScore() >= 4).count();
        long lowCount = dishes.stream().filter(d -> d.getHealthScore() <= 2).count();

        // 出现最多的菜品
        List<NutritionSummaryDTO.DishFrequency> topDishes = dishFreq.entrySet().stream()
                .map(e -> {
                    NutritionSummaryDTO.DishFrequency df = new NutritionSummaryDTO.DishFrequency();
                    df.setDishName(e.getKey());
                    df.setCount(e.getValue());
                    return df;
                })
                .sorted((a, b) -> Integer.compare(b.getCount(), a.getCount()))
                .limit(3)
                .collect(Collectors.toList());

        // 建议
        String suggestion;
        if (avg >= 4.0) {
            suggestion = "本周饮食非常健康！继续保持！";
        } else if (avg >= 3.0) {
            suggestion = "本周饮食基本健康，可以适当增加蔬菜比例。";
        } else if (avg >= 2.0) {
            suggestion = "本周有较多低健康评分的菜品，建议下周多安排一些清淡健康的菜。";
        } else {
            suggestion = "本周饮食健康评分偏低，建议减少油炸、重油菜品，增加蔬菜和高蛋白菜品。";
        }

        // 如果有低健康餐提醒
        if (lowCount > 3) {
            suggestion += " 低健康评分菜品出现" + lowCount + "次，建议控制在一周不超过3次。";
        }

        NutritionSummaryDTO dto = new NutritionSummaryDTO();
        dto.setAverageHealthScore(Math.round(avg * 10) / 10.0);
        dto.setHighHealthMeals((int) highCount);
        dto.setLowHealthMeals((int) lowCount);
        dto.setTopDishes(topDishes);
        dto.setSuggestion(suggestion);

        return dto;
    }
}
