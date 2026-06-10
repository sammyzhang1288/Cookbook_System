package com.mealplanner.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mealplanner.entity.Dish;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface DishMapper extends BaseMapper<Dish> {

    @Select("SELECT * FROM dishes WHERE is_active = 1 AND category = #{category} ORDER BY RAND() LIMIT #{limit}")
    List<Dish> findRandomByCategory(@Param("category") String category, @Param("limit") int limit);

    @Select("SELECT * FROM dishes WHERE is_active = 1 AND health_score >= #{minScore} ORDER BY RAND() LIMIT #{limit}")
    List<Dish> findRandomByMinHealthScore(@Param("minScore") int minScore, @Param("limit") int limit);
}
