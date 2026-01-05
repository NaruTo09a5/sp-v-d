package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.HealthRecord;
import com.demo.service.HealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/health")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HealthController {

    @Autowired
    private HealthRecordService healthRecordService;

    /**
     * 获取健康档案列表（支持分页、姓名搜索）
     */
    @GetMapping("/list")
    public Map<String, Object> getHealthRecordList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<HealthRecord> healthList = healthRecordService.getHealthRecordList(name, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", healthList.getRecords());
            data.put("total", healthList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取健康档案列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取健康档案列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取所有健康档案列表
     */
    @GetMapping("/all")
    public Map<String, Object> getAll() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<HealthRecord> healthList = healthRecordService.getAll();
            result.put("success", true);
            result.put("data", healthList);
            result.put("message", "获取所有健康档案列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取所有健康档案列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据ID获取健康档案
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> getById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            HealthRecord healthRecord = healthRecordService.getById(id);
            if (healthRecord != null) {
                result.put("success", true);
                result.put("data", healthRecord);
                result.put("message", "获取健康档案成功");
            } else {
                result.put("success", false);
                result.put("message", "健康档案不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取健康档案失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加健康档案
     */
    @PostMapping("/add")
    public Map<String, Object> addHealthRecord(@RequestBody HealthRecord healthRecord) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = healthRecordService.save(healthRecord);
            result.put("success", success);
            if (success) {
                result.put("message", "添加健康档案成功");
            } else {
                result.put("message", "添加健康档案失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加健康档案失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新健康档案
     */
    @PutMapping("/update")
    public Map<String, Object> updateHealthRecord(@RequestBody HealthRecord healthRecord) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = healthRecordService.updateById(healthRecord);
            result.put("success", success);
            if (success) {
                result.put("message", "更新健康档案成功");
            } else {
                result.put("message", "更新健康档案失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新健康档案失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除健康档案
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteHealthRecord(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = healthRecordService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除健康档案成功");
            } else {
                result.put("message", "删除健康档案失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除健康档案失败：" + e.getMessage());
        }
        return result;
    }
}