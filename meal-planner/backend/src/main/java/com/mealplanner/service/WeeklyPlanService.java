package com.mealplanner.service;

import com.mealplanner.dto.MealPlanVO;
import com.mealplanner.dto.NutritionSummaryDTO;
import com.mealplanner.entity.Dish;
import com.mealplanner.entity.MealPlanItem;
import com.mealplanner.entity.SpecialDate;
import com.mealplanner.entity.WeeklyPlan;
import com.mealplanner.mapper.MealPlanItemMapper;
import com.mealplanner.mapper.WeeklyPlanMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WeeklyPlanService {

    private final WeeklyPlanMapper weeklyPlanMapper;
    private final MealPlanItemMapper mealPlanItemMapper;
    private final DishService dishService;
    private final SpecialDateService specialDateService;
    private final NutritionService nutritionService;

    // 荤菜在午餐和晚餐中各餐需要的数量
    private static final int MEAT_PER_MEAL = 1;
    private static final int VEG_PER_MEAL = 1;
    private static final int SOUP_MEALS = 1; // soup only for lunch or dinner
    private static final int MAX_UNHEALTHY_PER_WEEK = 3;

    public WeeklyPlanService(WeeklyPlanMapper weeklyPlanMapper,
                             MealPlanItemMapper mealPlanItemMapper,
                             DishService dishService,
                             SpecialDateService specialDateService,
                             NutritionService nutritionService) {
        this.weeklyPlanMapper = weeklyPlanMapper;
        this.mealPlanItemMapper = mealPlanItemMapper;
        this.dishService = dishService;
        this.specialDateService = specialDateService;
        this.nutritionService = nutritionService;
    }

    public MealPlanVO getPlanById(Long id) {
        WeeklyPlan plan = weeklyPlanMapper.selectById(id);
        if (plan == null) return null;
        return buildVO(plan);
    }

    public MealPlanVO getPlanByWeek(LocalDate weekStart) {
        WeeklyPlan plan = weeklyPlanMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WeeklyPlan>()
                        .eq(WeeklyPlan::getWeekStart, weekStart));
        if (plan == null) return null;
        return buildVO(plan);
    }

    @Transactional
    public MealPlanVO generatePlan(LocalDate weekStart, String mood) {
        // 1. 创建或获取周计划
        WeeklyPlan plan = weeklyPlanMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WeeklyPlan>()
                        .eq(WeeklyPlan::getWeekStart, weekStart));
        if (plan == null) {
            plan = new WeeklyPlan();
            plan.setWeekStart(weekStart);
            plan.setMood(mood);
            plan.setStatus("draft");
            weeklyPlanMapper.insert(plan);
        } else {
            // 清除旧安排
            mealPlanItemMapper.delete(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MealPlanItem>()
                            .eq(MealPlanItem::getPlanId, plan.getId()));
            plan.setMood(mood);
            weeklyPlanMapper.updateById(plan);
        }

        // 2. 获取本周菜品数据和特殊日期
        List<Dish> allDishes = getAllActiveDishes();
        LocalDate weekEnd = weekStart.plusDays(6);
        List<SpecialDate> specialDates = specialDateService.findByDateRange(weekStart, weekEnd);

        Set<String> specialDateSet = specialDates.stream()
                .map(sd -> sd.getSpecialDate().toString())
                .collect(Collectors.toSet());

        // 3. 为每天生成三餐
        int unhealthyCount = 0;
        Map<String, Integer> dishFrequency = new HashMap<>();

        // 按心情调整健康分门槛
        int minHealthScore = switch (mood) {
            case "casual" -> 2;
            case "serious" -> 3;
            default -> 2;
        };

        List<MealPlanItem> allItems = new ArrayList<>();

        for (int day = 1; day <= 7; day++) {
            LocalDate currentDate = weekStart.plusDays(day - 1);
            boolean isWeekend = (day >= 6);
            boolean isSpecialDay = specialDateSet.contains(currentDate.toString());

            // 周末一般有一顿外出吃饭（默认周六晚餐）
            boolean weekendEatOut = isWeekend && day == 6;

            // 早餐
            allItems.add(createMealItem(plan.getId(), day, "breakfast",
                    pickDish(allDishes, "breakfast", dishFrequency, minHealthScore), 0));

            // 午餐
            if (isWeekend && day == 6) {
                // 周六午餐正常做
                List<Dish> lunchDishes = pickDishesForMeal(allDishes, "lunch", dishFrequency, minHealthScore, isSpecialDay);
                int order = 0;
                for (Dish d : lunchDishes) {
                    allItems.add(createMealItem(plan.getId(), day, "lunch", d, order++));
                }
            } else {
                List<Dish> lunchDishes = pickDishesForMeal(allDishes, "lunch", dishFrequency, minHealthScore, isSpecialDay);
                int order = 0;
                for (Dish d : lunchDishes) {
                    allItems.add(createMealItem(plan.getId(), day, "lunch", d, order++));
                }
            }

            // 晚餐
            if (weekendEatOut) {
                MealPlanItem eatOut = new MealPlanItem();
                eatOut.setPlanId(plan.getId());
                eatOut.setDayOfWeek(day);
                eatOut.setMealType("dinner");
                eatOut.setIsEatOut(1);
                eatOut.setSortOrder(0);
                allItems.add(eatOut);
            } else {
                List<Dish> dinnerDishes = pickDishesForMeal(allDishes, "dinner", dishFrequency, minHealthScore, isSpecialDay);
                int order = 0;
                for (Dish d : dinnerDishes) {
                    allItems.add(createMealItem(plan.getId(), day, "dinner", d, order++));
                }
            }
        }

        // 批量插入
        for (MealPlanItem item : allItems) {
            mealPlanItemMapper.insert(item);
        }

        return buildVO(plan);
    }

    @Transactional
    public MealPlanVO.Meal refreshMeal(Long planId, int dayOfWeek, String mealType, String mood) {
        // 删除原有安排
        mealPlanItemMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MealPlanItem>()
                        .eq(MealPlanItem::getPlanId, planId)
                        .eq(MealPlanItem::getDayOfWeek, dayOfWeek)
                        .eq(MealPlanItem::getMealType, mealType));

        // 重新生成
        List<Dish> allDishes = getAllActiveDishes();
        Map<String, Integer> dishFrequency = getCurrentDishFrequency(planId);
        int minHealthScore = switch (mood != null ? mood : "normal") {
            case "casual" -> 2;
            case "serious" -> 3;
            default -> 2;
        };

        List<Dish> dishes = pickDishesForMeal(allDishes, mealType, dishFrequency, minHealthScore, false);
        List<MealPlanItem> items = new ArrayList<>();
        int order = 0;
        for (Dish d : dishes) {
            items.add(createMealItem(planId, dayOfWeek, mealType, d, order++));
        }
        for (MealPlanItem item : items) {
            mealPlanItemMapper.insert(item);
        }

        // 返回新安排的菜品
        MealPlanVO.Meal meal = new MealPlanVO.Meal();
        meal.setMealType(mealType);
        meal.setEatOut(false);
        meal.setDishes(dishes.stream().map(this::toDishVO).collect(Collectors.toList()));
        return meal;
    }

    @Transactional
    public void confirmPlan(Long planId) {
        WeeklyPlan plan = weeklyPlanMapper.selectById(planId);
        if (plan != null) {
            plan.setStatus("confirmed");
            weeklyPlanMapper.updateById(plan);
        }
    }

    // ========== 私有辅助方法 ==========

    private List<Dish> getAllActiveDishes() {
        return dishService.page(1, 9999, null, null).getRecords();
    }

    private Map<String, Integer> getCurrentDishFrequency(Long planId) {
        List<MealPlanItem> items = mealPlanItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MealPlanItem>()
                        .eq(MealPlanItem::getPlanId, planId));
        Map<String, Integer> freq = new HashMap<>();
        for (MealPlanItem item : items) {
            if (item.getDishId() != null) {
                Dish dish = dishService.getById(item.getDishId());
                if (dish != null) {
                    freq.merge(dish.getName(), 1, Integer::sum);
                }
            }
        }
        return freq;
    }

    /**
     * 为某一餐挑选菜品组合
     */
    private List<Dish> pickDishesForMeal(List<Dish> allDishes, String mealType,
                                          Map<String, Integer> dishFrequency,
                                          int minHealthScore, boolean isSpecialDay) {
        List<Dish> result = new ArrayList<>();
        List<Dish> available = allDishes.stream()
                .filter(d -> !"breakfast".equals(d.getCategory()))
                .filter(d -> d.getHealthScore() >= minHealthScore)
                .filter(d -> dishFrequency.getOrDefault(d.getName(), 0) < 2)
                .collect(Collectors.toList());

        // 荤菜
        List<Dish> meats = filterByCategory(available, "meat");
        if (!meats.isEmpty()) {
            result.add(meats.get(new Random().nextInt(meats.size())));
        }

        // 素菜
        List<Dish> veggies = filterByCategory(available, "vegetable");
        if (!veggies.isEmpty()) {
            result.add(veggies.get(new Random().nextInt(veggies.size())));
        }

        // 汤
        List<Dish> soups = filterByCategory(available, "soup");
        if (!soups.isEmpty() && new Random().nextBoolean()) {
            result.add(soups.get(new Random().nextInt(soups.size())));
        }

        // 特殊日期加菜
        if (isSpecialDay && !available.isEmpty()) {
            List<Dish> extras = available.stream()
                    .filter(d -> result.stream().noneMatch(r -> r.getId().equals(d.getId())))
                    .collect(Collectors.toList());
            if (!extras.isEmpty()) {
                result.add(extras.get(new Random().nextInt(extras.size())));
            }
        }

        // 记录频率
        for (Dish d : result) {
            dishFrequency.merge(d.getName(), 1, Integer::sum);
        }

        return result;
    }

    private Dish pickDish(List<Dish> allDishes, String category,
                           Map<String, Integer> dishFrequency, int minHealthScore) {
        List<Dish> candidates = allDishes.stream()
                .filter(d -> category.equals(d.getCategory()))
                .filter(d -> d.getHealthScore() >= minHealthScore)
                .filter(d -> dishFrequency.getOrDefault(d.getName(), 0) < 2)
                .collect(Collectors.toList());
        if (candidates.isEmpty()) {
            // 放宽条件
            candidates = allDishes.stream()
                    .filter(d -> category.equals(d.getCategory()))
                    .collect(Collectors.toList());
        }
        if (candidates.isEmpty()) return null;
        Dish picked = candidates.get(new Random().nextInt(candidates.size()));
        dishFrequency.merge(picked.getName(), 1, Integer::sum);
        return picked;
    }

    private List<Dish> filterByCategory(List<Dish> dishes, String category) {
        List<Dish> filtered = dishes.stream()
                .filter(d -> category.equals(d.getCategory()))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) return filtered;
        return List.of(filtered.get(new Random().nextInt(filtered.size())));
    }

    private MealPlanItem createMealItem(Long planId, int dayOfWeek, String mealType, Dish dish, int order) {
        MealPlanItem item = new MealPlanItem();
        item.setPlanId(planId);
        item.setDayOfWeek(dayOfWeek);
        item.setMealType(mealType);
        if (dish != null) {
            item.setDishId(dish.getId());
        }
        item.setIsEatOut(0);
        item.setSortOrder(order);
        return item;
    }

    private MealPlanVO buildVO(WeeklyPlan plan) {
        MealPlanVO vo = new MealPlanVO();
        vo.setId(plan.getId());
        vo.setWeekStart(plan.getWeekStart());
        vo.setMood(plan.getMood());
        vo.setStatus(plan.getStatus());

        // 查询当周的安排
        List<MealPlanItem> items = mealPlanItemMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MealPlanItem>()
                        .eq(MealPlanItem::getPlanId, plan.getId())
                        .orderByAsc(MealPlanItem::getDayOfWeek, MealPlanItem::getMealType, MealPlanItem::getSortOrder));

        LocalDate weekEnd = plan.getWeekStart().plusDays(6);
        List<SpecialDate> specialDates = specialDateService.findByDateRange(plan.getWeekStart(), weekEnd);
        Set<String> specialDateSet = specialDates.stream()
                .map(sd -> sd.getSpecialDate().toString())
                .collect(Collectors.toSet());

        Map<Integer, MealPlanVO.DayPlan> days = new LinkedHashMap<>();
        for (int d = 1; d <= 7; d++) {
            MealPlanVO.DayPlan dayPlan = new MealPlanVO.DayPlan();
            LocalDate date = plan.getWeekStart().plusDays(d - 1);
            dayPlan.setDayOfWeek(d);
            dayPlan.setDate(date);
            dayPlan.setDayType(specialDateSet.contains(date.toString()) ? "special" :
                    (d >= 6 ? "weekend" : "weekday"));
            days.put(d, dayPlan);
        }

        for (MealPlanItem item : items) {
            MealPlanVO.DayPlan dayPlan = days.get(item.getDayOfWeek());
            if (dayPlan == null) continue;

            MealPlanVO.Meal meal = switch (item.getMealType()) {
                case "breakfast" -> {
                    if (dayPlan.getBreakfast() == null) dayPlan.setBreakfast(new MealPlanVO.Meal());
                    yield dayPlan.getBreakfast();
                }
                case "lunch" -> {
                    if (dayPlan.getLunch() == null) dayPlan.setLunch(new MealPlanVO.Meal());
                    yield dayPlan.getLunch();
                }
                case "dinner" -> {
                    if (dayPlan.getDinner() == null) dayPlan.setDinner(new MealPlanVO.Meal());
                    yield dayPlan.getDinner();
                }
                default -> null;
            };
            if (meal == null) continue;

            meal.setMealType(item.getMealType());
            meal.setEatOut(item.getIsEatOut() == 1);
            if (item.getDishId() != null && !meal.isEatOut()) {
                Dish dish = dishService.getById(item.getDishId());
                if (dish != null) {
                    if (meal.getDishes() == null) meal.setDishes(new ArrayList<>());
                    meal.getDishes().add(toDishVO(dish));
                }
            }
        }

        vo.setDays(days);
        vo.setNutritionSummary(nutritionService.calculate(plan.getId()));
        return vo;
    }

    private MealPlanVO.DishVO toDishVO(Dish dish) {
        MealPlanVO.DishVO vo = new MealPlanVO.DishVO();
        vo.setId(dish.getId());
        vo.setName(dish.getName());
        vo.setCategory(dish.getCategory());
        vo.setHealthScore(dish.getHealthScore());
        vo.setSkillLevel(dish.getSkillLevel());
        vo.setTasteScore(dish.getTasteScore());
        vo.setTags(dish.getTags());
        return vo;
    }
}
