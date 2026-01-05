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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 护理管理Controller
 */
@RestController
@RequestMapping("/nursing")
@CrossOrigin(origins = "*", maxAge = 3600)
public class NursingController {

    @Autowired
    private NursingLevelService nursingLevelService;
    
    @Autowired
    private NursingContentService nursingContentService;
    
    @Autowired
    private NursingRecordService nursingRecordService;

    // ================== 护理级别管理 ==================

    /**
     * 获取护理级别列表（支持分页、名称搜索）
     */
    @GetMapping({"/levels", "/level/list"})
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
    @GetMapping({"/levels/{id}", "/level/{id}"})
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
    @PostMapping({"/levels", "/level"})
    public Map<String, Object> addNursingLevel(@RequestBody NursingLevel nursingLevel) {
        Map<String, Object> result = new HashMap<>();
        try {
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
        }
        return result;
    }

    /**
     * 更新护理级别
     */
    @PutMapping({"/levels/{id}", "/level/{id}"})
    public Map<String, Object> updateNursingLevel(@PathVariable("id") Integer id, @RequestBody NursingLevel nursingLevel) {
        Map<String, Object> result = new HashMap<>();
        try {
            nursingLevel.setId(id);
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
        }
        return result;
    }
    
    /**
     * 更新护理级别（从请求体获取ID）
     */
    @PutMapping({"/levels/update", "/level/update"})
    public Map<String, Object> updateNursingLevel(@RequestBody NursingLevel nursingLevel) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (nursingLevel.getId() == null) {
                result.put("success", false);
                result.put("message", "更新护理级别失败：ID不能为空");
                return result;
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
        }
        return result;
    }

    /**
     * 删除护理级别
     */
    @DeleteMapping({"/levels/{id}", "/level/{id}"})
    public Map<String, Object> deleteNursingLevel(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = nursingLevelService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除护理级别成功");
            } else {
                result.put("message", "删除护理级别失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除护理级别失败：" + e.getMessage());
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