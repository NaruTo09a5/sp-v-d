package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.NursingContent;
import com.demo.pojo.NursingLevel;
import com.demo.pojo.NursingRecord;
import com.demo.service.NursingContentService;
import com.demo.service.NursingLevelService;
import com.demo.service.NursingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 护理管理Controller
 */
@RestController
@RequestMapping({"/nursing", "/api/nursing"})
@CrossOrigin(origins = "*", maxAge = 3600)
public class NursingController {

    @Autowired
    private NursingLevelService nursingLevelService;
    
    @Autowired
    private NursingContentService nursingContentService;
    
    @Autowired
    private NursingRecordService nursingRecordService;

    // ================== 护理级别管理 ==================

    // 完全独立的路径设计，避免任何冲突
    
    /**
     * 获取护理级别选项（用于前端下拉选择，返回value-label格式）
     */
    @GetMapping("/nursing-level-options")
    public Map<String, Object> getNursingLevelOptions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<NursingLevel> allLevels = nursingLevelService.getAll();
            
            // 转换为前端所需的value-label格式
            List<Map<String, Object>> options = new ArrayList<>();
            for (NursingLevel level : allLevels) {
                Map<String, Object> option = new HashMap<>();
                option.put("value", level.getLevel()); // 使用level字段作为值
                option.put("label", level.getName());   // 使用name字段作为显示文本
                options.add(option);
            }
            
            result.put("success", true);
            result.put("data", options);
            result.put("message", "获取护理级别选项成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理级别选项失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    
    /**
     * 获取所有护理级别（用于下拉选择）
     */
    @GetMapping("/nursing-level-all")
    public Map<String, Object> getAllNursingLevels() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<NursingLevel> allLevels = nursingLevelService.getAll();
            result.put("success", true);
            result.put("data", allLevels);
            result.put("message", "获取所有护理级别成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取所有护理级别失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取护理级别列表（支持分页、名称搜索）
     */
    @GetMapping({"/level/list", "/levels"})
    public Map<String, Object> getNursingLevels(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<NursingLevel> nursingLevelList = nursingLevelService.getNursingLevelList(name, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", nursingLevelList.getRecords());
            data.put("total", nursingLevelList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取护理级别列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理级别列表失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据ID获取护理级别
     */
    @GetMapping({"/level/{id}", "/levels/{id}"})
    public Map<String, Object> getNursingLevelById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            NursingLevel nursingLevel = nursingLevelService.getById(id);
            if (nursingLevel != null) {
                result.put("success", true);
                result.put("data", nursingLevel);
                result.put("message", "获取护理级别成功");
            } else {
                result.put("success", false);
                result.put("message", "护理级别不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理级别失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加护理级别
     */
    @PostMapping({"/levels", "/level", "/level/add"})
    public Map<String, Object> addNursingLevel(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 转换请求参数
            NursingLevel nursingLevel = new NursingLevel();
            nursingLevel.setName((String) request.get("name"));

            // 直接使用字符串级别值
            nursingLevel.setLevel((String) request.get("level"));

            nursingLevel.setDescription((String) request.get("description"));

            // 处理基础费用 - 转换为BigDecimal
            Object baseCostObj = request.get("baseCost");
            BigDecimal baseCost;
            if (baseCostObj instanceof String) {
                baseCost = new BigDecimal((String) baseCostObj);
            } else if (baseCostObj instanceof Number) {
                baseCost = new BigDecimal(baseCostObj.toString());
            } else {
                baseCost = BigDecimal.ZERO;
            }
            nursingLevel.setBaseCost(baseCost);

            // 设置默认状态
            nursingLevel.setStatus(1);

            boolean success = nursingLevelService.save(nursingLevel);
            result.put("success", success);
            if (success) {
                result.put("message", "添加护理级别成功");
            } else {
                result.put("message", "添加护理级别失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加护理级别失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 更新护理级别
     */
    @PutMapping({"/levels/{id}", "/level/{id}"})
    public Map<String, Object> updateNursingLevel(@PathVariable("id") Integer id, @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 转换请求参数
            NursingLevel nursingLevel = nursingLevelService.getById(id);
            if (nursingLevel == null) {
                result.put("success", false);
                result.put("message", "更新护理级别失败：护理级别不存在");
                return result;
            }
            
            // 更新级别名称
            if (request.containsKey("name")) {
                nursingLevel.setName((String) request.get("name"));
            }
            
            // 直接使用字符串级别值
            if (request.containsKey("level")) {
                nursingLevel.setLevel((String) request.get("level"));
            }
            
            // 更新级别描述
            if (request.containsKey("description")) {
                nursingLevel.setDescription((String) request.get("description"));
            }
            
            // 处理基础费用 - 转换为BigDecimal
            if (request.containsKey("baseCost")) {
                Object baseCostObj = request.get("baseCost");
                BigDecimal baseCost;
                if (baseCostObj instanceof String) {
                    baseCost = new BigDecimal((String) baseCostObj);
                } else if (baseCostObj instanceof Number) {
                    baseCost = new BigDecimal(baseCostObj.toString());
                } else {
                    baseCost = BigDecimal.ZERO;
                }
                nursingLevel.setBaseCost(baseCost);
            }
            
            // 更新状态
            if (request.containsKey("status")) {
                nursingLevel.setStatus(((Number) request.get("status")).intValue());
            }
            
            boolean success = nursingLevelService.updateById(nursingLevel);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理级别成功");
            } else {
                result.put("message", "更新护理级别失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理级别失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    
    /**
     * 更新护理级别（从请求体获取ID）
     */
    @PutMapping({"/levels/update", "/level/update"})
    public Map<String, Object> updateNursingLevel(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (!request.containsKey("id")) {
                result.put("success", false);
                result.put("message", "更新护理级别失败：ID不能为空");
                return result;
            }
            
            Integer id = ((Number) request.get("id")).intValue();
            // 转换请求参数
            NursingLevel nursingLevel = nursingLevelService.getById(id);
            if (nursingLevel == null) {
                result.put("success", false);
                result.put("message", "更新护理级别失败：护理级别不存在");
                return result;
            }
            
            // 更新级别名称
            if (request.containsKey("name")) {
                nursingLevel.setName((String) request.get("name"));
            }
            
            // 直接使用字符串级别值
            if (request.containsKey("level")) {
                nursingLevel.setLevel((String) request.get("level"));
            }
            
            // 更新级别描述
            if (request.containsKey("description")) {
                nursingLevel.setDescription((String) request.get("description"));
            }
            
            // 处理基础费用 - 转换为BigDecimal
            if (request.containsKey("baseCost")) {
                Object baseCostObj = request.get("baseCost");
                BigDecimal baseCost;
                if (baseCostObj instanceof String) {
                    baseCost = new BigDecimal((String) baseCostObj);
                } else if (baseCostObj instanceof Number) {
                    baseCost = new BigDecimal(baseCostObj.toString());
                } else {
                    baseCost = BigDecimal.ZERO;
                }
                nursingLevel.setBaseCost(baseCost);
            }
            
            // 更新状态
            if (request.containsKey("status")) {
                nursingLevel.setStatus(((Number) request.get("status")).intValue());
            }
            
            boolean success = nursingLevelService.updateById(nursingLevel);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理级别成功");
            } else {
                result.put("message", "更新护理级别失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理级别失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除护理级别
     */
    @DeleteMapping({"/levels/{id}", "/level/{id}", "/level/delete/{id}"})
    public Map<String, Object> deleteNursingLevel(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 确保使用正确的删除方法
            boolean success = nursingLevelService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除护理级别成功");
                // 确保返回的数据结构一致
                result.put("data", null);
            } else {
                result.put("message", "删除护理级别失败：未找到对应记录");
                result.put("data", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "删除护理级别失败：" + e.getMessage());
            result.put("data", null);
        }
        return result;
    }

    // ================== 护理内容管理 ==================

    /**
     * 获取护理内容列表（支持分页、名称和类别搜索）
     */
    @GetMapping({"/contents", "/content/list"})
    public Map<String, Object> getNursingContents(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "category", required = false) Integer category,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<NursingContent> nursingContentList = nursingContentService.getNursingContentList(name, category, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", nursingContentList.getRecords());
            data.put("total", nursingContentList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取护理内容列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理内容列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据ID获取护理内容
     */
    @GetMapping({"/contents/{id}", "/content/{id}"})
    public Map<String, Object> getNursingContentById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            NursingContent nursingContent = nursingContentService.getById(id);
            if (nursingContent != null) {
                result.put("success", true);
                result.put("data", nursingContent);
                result.put("message", "获取护理内容成功");
            } else {
                result.put("success", false);
                result.put("message", "护理内容不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理内容失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加护理内容
     */
    @PostMapping({"/contents", "/content"})
    public Map<String, Object> addNursingContent(@RequestBody NursingContent nursingContent) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = nursingContentService.save(nursingContent);
            result.put("success", success);
            if (success) {
                result.put("message", "添加护理内容成功");
            } else {
                result.put("message", "添加护理内容失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加护理内容失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新护理内容
     */
    @PutMapping({"/contents/{id}", "/content/{id}"})
    public Map<String, Object> updateNursingContent(@PathVariable("id") Integer id, @RequestBody NursingContent nursingContent) {
        Map<String, Object> result = new HashMap<>();
        try {
            nursingContent.setId(id);
            boolean success = nursingContentService.updateById(nursingContent);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理内容成功");
            } else {
                result.put("message", "更新护理内容失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理内容失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新护理内容（从请求体获取ID）
     */
    @PutMapping({"/contents/update", "/content/update"})
    public Map<String, Object> updateNursingContent(@RequestBody NursingContent nursingContent) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (nursingContent.getId() == null) {
                result.put("success", false);
                result.put("message", "更新护理内容失败：ID不能为空");
                return result;
            }
            boolean success = nursingContentService.updateById(nursingContent);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理内容成功");
            } else {
                result.put("message", "更新护理内容失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理内容失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除护理内容
     */
    @DeleteMapping({"/contents/{id}", "/content/{id}"})
    public Map<String, Object> deleteNursingContent(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = nursingContentService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除护理内容成功");
            } else {
                result.put("message", "删除护理内容失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除护理内容失败：" + e.getMessage());
        }
        return result;
    }

    // ================== 护理记录管理 ==================

    /**
     * 获取护理记录列表（支持分页、老人姓名和完成状态搜索）
     */
    @GetMapping({"/records", "/record/list"})
    public Map<String, Object> getNursingRecords(
            @RequestParam(name = "residentName", defaultValue = "") String residentName,
            @RequestParam(name = "completed", required = false) Integer completed,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<NursingRecord> nursingRecordList = nursingRecordService.getNursingRecordList(residentName, completed, page, pageSize);
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", nursingRecordList.getRecords());
            data.put("total", nursingRecordList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取护理记录列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理记录列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据ID获取护理记录
     */
    @GetMapping({"/records/{id}", "/record/{id}"})
    public Map<String, Object> getNursingRecordById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            NursingRecord nursingRecord = nursingRecordService.getById(id);
            if (nursingRecord != null) {
                result.put("success", true);
                result.put("data", nursingRecord);
                result.put("message", "获取护理记录成功");
            } else {
                result.put("success", false);
                result.put("message", "护理记录不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取护理记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加护理记录
     */
    @PostMapping({"/records", "/record"})
    public Map<String, Object> addNursingRecord(@RequestBody NursingRecord nursingRecord) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = nursingRecordService.save(nursingRecord);
            result.put("success", success);
            if (success) {
                result.put("message", "添加护理记录成功");
            } else {
                result.put("message", "添加护理记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加护理记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新护理记录（支持带ID路径参数和不带路径参数两种方式）
     */
    @PutMapping({"/records/{id}", "/record/{id}"})
    public Map<String, Object> updateNursingRecord(@PathVariable("id") Integer id, @RequestBody NursingRecord nursingRecord) {
        Map<String, Object> result = new HashMap<>();
        try {
            nursingRecord.setId(id);
            boolean success = nursingRecordService.updateById(nursingRecord);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理记录成功");
            } else {
                result.put("message", "更新护理记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理记录失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新护理记录（从请求体获取ID）
     */
    @PutMapping({"/records/update", "/record/update"})
    public Map<String, Object> updateNursingRecord(@RequestBody NursingRecord nursingRecord) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (nursingRecord.getId() == null) {
                result.put("success", false);
                result.put("message", "更新护理记录失败：ID不能为空");
                return result;
            }
            boolean success = nursingRecordService.updateById(nursingRecord);
            result.put("success", success);
            if (success) {
                result.put("message", "更新护理记录成功");
            } else {
                result.put("message", "更新护理记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新护理记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除护理记录
     */
    @DeleteMapping({"/records/{id}", "/record/{id}"})
    public Map<String, Object> deleteNursingRecord(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = nursingRecordService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除护理记录成功");
            } else {
                result.put("message", "删除护理记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除护理记录失败：" + e.getMessage());
        }
        return result;
    }
}