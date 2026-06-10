package com.mealplanner.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mealplanner.entity.SpecialDate;
import com.mealplanner.mapper.SpecialDateMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class SpecialDateService {

    private final SpecialDateMapper specialDateMapper;

    public SpecialDateService(SpecialDateMapper specialDateMapper) {
        this.specialDateMapper = specialDateMapper;
    }

    public List<SpecialDate> list() {
        return specialDateMapper.selectList(null);
    }

    public SpecialDate save(SpecialDate specialDate) {
        specialDateMapper.insert(specialDate);
        return specialDate;
    }

    public void delete(Long id) {
        specialDateMapper.deleteById(id);
    }

    public List<SpecialDate> findByDateRange(LocalDate start, LocalDate end) {
        return specialDateMapper.findByDateRange(start, end);
    }
}
