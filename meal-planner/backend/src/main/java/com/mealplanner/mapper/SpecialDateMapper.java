package com.mealplanner.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mealplanner.entity.SpecialDate;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

public interface SpecialDateMapper extends BaseMapper<SpecialDate> {

    @Select("SELECT * FROM special_dates WHERE special_date BETWEEN #{start} AND #{end} ORDER BY importance DESC")
    List<SpecialDate> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);
}