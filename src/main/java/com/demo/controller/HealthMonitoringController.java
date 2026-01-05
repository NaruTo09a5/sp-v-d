package com.demo.controller;

import com.demo.pojo.BloodPressure;
import com.demo.pojo.BloodSugar;
import com.demo.pojo.HeartRate;
import com.demo.service.BloodPressureService;
import com.demo.service.BloodSugarService;
import com.demo.service.HeartRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 健康监测控制器
 */
@RestController
@RequestMapping("/health-monitoring")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HealthMonitoringController {

    @Autowired
    private BloodPressureService bloodPressureService;

    @Autowired
    private BloodSugarService bloodSugarService;

    @Autowired
    private HeartRateService heartRateService;

    /**
     * 获取血压记录列表
     */
    @GetMapping("/blood-pressure")
    public Map<String, Object> getBloodPressureRecords() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BloodPressure> records = bloodPressureService.getAllBloodPressureRecords();
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取血压记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取血压记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加血压记录
     */
    @PostMapping("/blood-pressure")
    public Map<String, Object> addBloodPressureRecord(@RequestBody BloodPressure bloodPressure) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = bloodPressureService.addBloodPressureRecord(bloodPressure);
            result.put("success", success);
            if (success) {
                result.put("message", "添加血压记录成功");
            } else {
                result.put("message", "添加血压记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加血压记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取血糖记录列表
     */
    @GetMapping("/blood-sugar")
    public Map<String, Object> getBloodSugarRecords() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BloodSugar> records = bloodSugarService.getAllBloodSugarRecords();
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取血糖记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取血糖记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加血糖记录
     */
    @PostMapping("/blood-sugar")
    public Map<String, Object> addBloodSugarRecord(@RequestBody BloodSugar bloodSugar) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = bloodSugarService.addBloodSugarRecord(bloodSugar);
            result.put("success", success);
            if (success) {
                result.put("message", "添加血糖记录成功");
            } else {
                result.put("message", "添加血糖记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加血糖记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取心率记录列表
     */
    @GetMapping("/heart-rate")
    public Map<String, Object> getHeartRateRecords() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<HeartRate> records = heartRateService.getAllHeartRateRecords();
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取心率记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取心率记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加心率记录
     */
    @PostMapping("/heart-rate")
    public Map<String, Object> addHeartRateRecord(@RequestBody HeartRate heartRate) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = heartRateService.addHeartRateRecord(heartRate);
            result.put("success", success);
            if (success) {
                result.put("message", "添加心率记录成功");
            } else {
                result.put("message", "添加心率记录失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加心率记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 获取健康预警
     */
    @GetMapping("/alerts")
    public Map<String, Object> getHealthAlerts() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> alerts = new ArrayList<>();
            
            // 获取最新的血压记录并检查异常
            List<BloodPressure> bloodPressureList = bloodPressureService.getAllBloodPressureRecords();
            if (!bloodPressureList.isEmpty()) {
                BloodPressure latestBP = bloodPressureList.get(bloodPressureList.size() - 1);
                if (latestBP.getSystolic() > 140 || latestBP.getDiastolic() > 90) {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("type", "danger");
                    alert.put("title", "血压异常警告");
                    alert.put("description", latestBP.getResidentName() + "的血压值过高：" + latestBP.getSystolic() + "/" + latestBP.getDiastolic() + " mmHg");
                    alert.put("time", new Date());
                    alerts.add(alert);
                }
            }
            
            // 获取最新的血糖记录并检查异常
            List<BloodSugar> bloodSugarList = bloodSugarService.getAllBloodSugarRecords();
            if (!bloodSugarList.isEmpty()) {
                BloodSugar latestBS = bloodSugarList.get(bloodSugarList.size() - 1);
                if (("空腹".equals(latestBS.getStatus()) && latestBS.getLevel() > 7.0) || 
                    ("餐后".equals(latestBS.getStatus()) && latestBS.getLevel() > 10.0) ||
                    latestBS.getLevel() < 3.9) {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("type", "danger");
                    alert.put("title", "血糖异常警告");
                    alert.put("description", latestBS.getResidentName() + "的血糖值异常：" + latestBS.getLevel() + " mmol/L");
                    alert.put("time", new Date());
                    alerts.add(alert);
                }
            }
            
            // 获取最新的心率记录并检查异常
            List<HeartRate> heartRateList = heartRateService.getAllHeartRateRecords();
            if (!heartRateList.isEmpty()) {
                HeartRate latestHR = heartRateList.get(heartRateList.size() - 1);
                if (latestHR.getRate() > 100 || latestHR.getRate() < 60) {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("type", "danger");
                    alert.put("title", "心率异常警告");
                    alert.put("description", latestHR.getResidentName() + "的心率异常：" + latestHR.getRate() + " 次/分");
                    alert.put("time", new Date());
                    alerts.add(alert);
                }
            }
            
            result.put("success", true);
            result.put("data", alerts);
            result.put("message", "获取健康预警成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取健康预警失败：" + e.getMessage());
        }
        return result;
    }
}
