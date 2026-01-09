package com.demo.service;

import java.util.Map;

public interface HealthAiService {

    /**
     * 获取老人最新健康数据（给 AI 用）
     */
    Map<String, Object> getLatestHealth(Integer residentId);
}
