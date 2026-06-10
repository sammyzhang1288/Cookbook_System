package com.mealplanner.controller;

import com.mealplanner.entity.SpecialDate;
import com.mealplanner.service.SpecialDateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/special-dates")
public class SpecialDateController {

    private final SpecialDateService specialDateService;

    public SpecialDateController(SpecialDateService specialDateService) {
        this.specialDateService = specialDateService;
    }

    @GetMapping
    public ResponseEntity<List<SpecialDate>> list() {
        return ResponseEntity.ok(specialDateService.list());
    }

    @PostMapping
    public ResponseEntity<SpecialDate> create(@Valid @RequestBody SpecialDate specialDate) {
        return ResponseEntity.ok(specialDateService.save(specialDate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        specialDateService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
