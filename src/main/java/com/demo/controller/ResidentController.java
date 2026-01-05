package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.Resident;
import com.demo.pojo.ResidentHistory;
import com.demo.service.ResidentService;
import com.demo.service.ResidentHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resident")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResidentController {

    @Autowired
    private ResidentService residentService;
    
    @Autowired
    private ResidentHistoryService residentHistoryService;

    /**
     * 获取入住登记列表（支持分页、姓名和身份证号搜索）
     */
    @GetMapping("/list")
    public Map<String, Object> getResidentList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "idCard", defaultValue = "") String idCard,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<Resident> residentList = residentService.getResidentList(name, idCard, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", residentList.getRecords());
            data.put("total", residentList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取入住登记列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取入住登记列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取所有入住登记列表
     */
    @GetMapping("/all")
    public Map<String, Object> getAll() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Resident> residentList = residentService.getAll();
            result.put("success", true);
            result.put("data", residentList);
            result.put("message", "获取所有入住登记列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取所有入住登记列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据ID获取入住登记
     */
    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Resident resident = residentService.getById(id);
            if (resident != null) {
                result.put("success", true);
                result.put("data", resident);
                result.put("message", "获取入住登记成功");
            } else {
                result.put("success", false);
                result.put("message", "入住登记不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取入住登记失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加入住登记
     */
    @PostMapping("/add")
    public Map<String, Object> addResident(@RequestBody Resident resident) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = residentService.save(resident);
            result.put("success", success);
            if (success) {
                result.put("message", "添加入住登记成功");
            } else {
                result.put("message", "添加入住登记失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加入住登记失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新入住登记
     */
    @PutMapping("/update")
    public Map<String, Object> updateResident(@RequestBody Resident resident) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = residentService.updateById(resident);
            result.put("success", success);
            if (success) {
                result.put("message", "更新入住登记成功");
            } else {
                result.put("message", "更新入住登记失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新入住登记失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除入住登记
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteResident(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = residentService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除入住登记成功");
            } else {
                result.put("message", "删除入住登记失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除入住登记失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 办理退房
     */
    @PutMapping("/checkout/{id}")
    public Map<String, Object> checkoutResident(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Resident resident = residentService.getById(id);
            if (resident != null) {
                // 设置退房状态
                resident.setStatus("退房");
                resident.setExitDate(new Date());
                boolean success = residentService.updateById(resident);
                result.put("success", success);
                if (success) {
                    result.put("message", "办理退房成功");
                } else {
                    result.put("message", "办理退房失败");
                }
            } else {
                result.put("success", false);
                result.put("message", "入住登记不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "办理退房失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取入住历史列表（支持分页、姓名和床位号搜索）
     */
    @GetMapping("/history")
    public Map<String, Object> getResidentHistoryList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "bedNumber", defaultValue = "") String bedNumber,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<ResidentHistory> historyList = residentHistoryService.getResidentHistoryList(name, bedNumber, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", historyList.getRecords());
            data.put("total", historyList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取入住历史列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取入住历史列表失败：" + e.getMessage());
        }
        return result;
    }
}