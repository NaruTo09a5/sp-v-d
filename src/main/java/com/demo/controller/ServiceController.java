package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.ServicePackage;
import com.demo.pojo.ServicePurchaseRecord;
import com.demo.service.ServicePackageService;
import com.demo.service.ServicePurchaseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/service")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ServiceController {

    @Autowired
    private ServicePackageService servicePackageService;
    
    @Autowired
    private ServicePurchaseRecordService servicePurchaseRecordService;

    /**
     * 获取服务套餐列表（支持分页、名称和级别搜索）
     */
    @GetMapping("/packages")
    public Map<String, Object> getServicePackageList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "level", defaultValue = "") String level,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<ServicePackage> packageList = servicePackageService.getServicePackageList(name, level, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", packageList.getRecords());
            data.put("total", packageList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取服务套餐列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取服务套餐列表失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取服务购买记录列表（支持分页、老人姓名搜索）
     */
    @GetMapping("/purchase/records")
    public Map<String, Object> getPurchaseRecords(
            @RequestParam(name = "residentName", defaultValue = "") String residentName,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<ServicePurchaseRecord> recordList = servicePurchaseRecordService.getPurchaseRecordList(residentName, page, pageSize);
            Map<String, Object> data = new HashMap<>();
            data.put("list", recordList.getRecords());
            data.put("total", recordList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取服务购买记录列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取服务购买记录列表失败：" + e.getMessage());
        }
        return result;
    }
}