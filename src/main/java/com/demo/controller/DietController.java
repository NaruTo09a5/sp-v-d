package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.DietRequirement;
import com.demo.service.DietRequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/diet")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DietController {

    @Autowired
    private DietRequirementService dietRequirementService;

    /**
     * 获取膳食需求列表（支持分页、名称和膳食类型筛选）
     */
    @GetMapping("/list")
    public Map<String, Object> getDietList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "dietType", defaultValue = "") String dietType,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<DietRequirement> dietListPage = dietRequirementService.getDietList(name, dietType, page, pageSize);
            
            // 生成连续的显示序号
            int startIndex = (int) ((page - 1) * pageSize + 1);
            int index = startIndex;
            for (DietRequirement diet : dietListPage.getRecords()) {
                diet.setDisplayId(index++);
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", dietListPage.getRecords());
            data.put("total", dietListPage.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取膳食需求列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取膳食需求列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取所有膳食需求列表
     */
    @GetMapping("/all")
    public Map<String, Object> getAll(@RequestParam(required = false) String dietType) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<DietRequirement> dietList = dietRequirementService.getAll(dietType);
            result.put("success", true);
            result.put("data", dietList);
            result.put("message", "获取所有膳食需求列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取所有膳食需求列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据ID获取膳食需求
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            DietRequirement diet = dietRequirementService.getById(id);
            if (diet != null) {
                result.put("success", true);
                result.put("data", diet);
                result.put("message", "获取膳食需求成功");
            } else {
                result.put("success", false);
                result.put("message", "膳食需求不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取膳食需求失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加膳食需求
     */
    @PostMapping("/add")
    public Map<String, Object> addDiet(@RequestBody DietRequirement diet) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = dietRequirementService.save(diet);
            result.put("success", success);
            if (success) {
                result.put("message", "添加膳食需求成功");
            } else {
                result.put("message", "添加膳食需求失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加膳食需求失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新膳食需求
     */
    @PutMapping("/update")
    public Map<String, Object> updateDiet(@RequestBody DietRequirement diet) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 先查询原有记录，保留不可修改的字段
            DietRequirement existingDiet = dietRequirementService.getById(diet.getId());
            if (existingDiet == null) {
                result.put("success", false);
                result.put("message", "膳食需求不存在");
                return result;
            }
            
            // 只允许更新饮食类型和详细说明，保留原有老人信息
            existingDiet.setDietType(diet.getDietType());
            existingDiet.setDescription(diet.getDescription());
            
            boolean success = dietRequirementService.updateById(existingDiet);
            result.put("success", success);
            if (success) {
                result.put("message", "更新膳食需求成功");
            } else {
                result.put("message", "更新膳食需求失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新膳食需求失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除膳食需求
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteDiet(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = dietRequirementService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除膳食需求成功");
            } else {
                result.put("message", "删除膳食需求失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除膳食需求失败：" + e.getMessage());
        }
        return result;
    }
}