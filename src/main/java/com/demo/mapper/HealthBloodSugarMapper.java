package com.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface HealthBloodSugarMapper {

    @Select("""
        SELECT blood_sugar, measure_time
        FROM health_blood_sugar
        WHERE resident_id = #{residentId}
        ORDER BY measure_time DESC
        LIMIT 1
    """)
    Map<String, Object> getLatestByResidentId(Integer residentId);
}
