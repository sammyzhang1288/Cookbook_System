package com.mealplanner.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mealplanner.entity.Dish;
import com.mealplanner.mapper.DishMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DishService {

    private final DishMapper dishMapper;

    public DishService(DishMapper dishMapper) {
        this.dishMapper = dishMapper;
    }

    public Page<Dish> page(int current, int size, String category, String keyword) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .eq(Dish::getIsActive, 1)
                .eq(category != null && !category.isEmpty(), Dish::getCategory, category)
                .like(keyword != null && !keyword.isEmpty(), Dish::getName, keyword)
                .orderByDesc(Dish::getUpdatedAt);
        return dishMapper.selectPage(new Page<>(current, size), wrapper);
    }

    public Dish getById(Long id) {
        return dishMapper.selectById(id);
    }

    public Dish save(Dish dish) {
        dish.setIsActive(1);
        dishMapper.insert(dish);
        return dish;
    }

    public Dish update(Dish dish) {
        dishMapper.updateById(dish);
        return dish;
    }

    public void delete(Long id) {
        dishMapper.deleteById(id);
    }

    public List<Dish> findRandomByCategory(String category, int limit) {
        return dishMapper.findRandomByCategory(category, limit);
    }
}
