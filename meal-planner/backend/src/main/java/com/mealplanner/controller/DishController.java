package com.mealplanner.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mealplanner.entity.Dish;
import com.mealplanner.service.DishService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping
    public ResponseEntity<Page<Dish>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(dishService.page(current, size, category, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dish> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dishService.getById(id));
    }

    @PostMapping
    public ResponseEntity<Dish> create(@Valid @RequestBody Dish dish) {
        return ResponseEntity.ok(dishService.save(dish));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Dish> update(@PathVariable Long id, @Valid @RequestBody Dish dish) {
        dish.setId(id);
        return ResponseEntity.ok(dishService.update(dish));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dishService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
