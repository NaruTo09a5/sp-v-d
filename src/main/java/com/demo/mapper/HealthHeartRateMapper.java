package com.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface HealthHeartRateMapper {

    @Select("""
        SELECT heart_rate, measure_time
        FROM health_heart_rate
        WHERE resident_id = #{residentId}
        ORDER BY measure_time DESC
        LIMIT 1
    """)
    Map<String, Object> getLatestByResidentId(Integer residentId);
}
