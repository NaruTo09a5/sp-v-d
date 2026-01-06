package com.demo.controller;

import com.demo.pojo.BloodPressure;
import com.demo.pojo.BloodSugar;
import com.demo.pojo.HeartRate;
import com.demo.pojo.Resident;
import com.demo.service.BloodPressureService;
import com.demo.service.BloodSugarService;
import com.demo.service.HeartRateService;
import com.demo.service.ResidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
     * 健康监测控制器
     */
@RestController
@RequestMapping("/health-monitoring")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HealthMonitoringController {

    /**
     * 解析日期字符串
     * @param dateStr 日期字符串
     * @return 解析后的Date对象
     */
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return new Date();
        }
        
        // 尝试多种日期格式
        String[] formats = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd"
        };
        
        for (String format : formats) {
            try {
                return new SimpleDateFormat(format).parse(dateStr);
            } catch (ParseException e) {
                // 格式不匹配，继续尝试下一种
            }
        }
        
        return new Date();
    }

    @Autowired
    private BloodPressureService bloodPressureService;

    @Autowired
    private BloodSugarService bloodSugarService;

    @Autowired
    private HeartRateService heartRateService;

    @Autowired
    private ResidentService residentService;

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
     * 根据老人ID获取血压记录
     */
    @GetMapping("/blood-pressure/{residentId}")
    public Map<String, Object> getBloodPressureRecordsByResidentId(@PathVariable("residentId") Integer residentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BloodPressure> records = bloodPressureService.getBloodPressureRecordsByResidentId(residentId);
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取老人血压记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取老人血压记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加血压记录
     */
    @PostMapping("/blood-pressure")
    public Map<String, Object> addBloodPressureRecord(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建血压记录对象
            BloodPressure bloodPressure = new BloodPressure();
            
            // 设置老人信息
            Integer residentId = null;
            if (requestData.containsKey("residentId")) {
                Object residentIdObj = requestData.get("residentId");
                if (residentIdObj instanceof Integer) {
                    residentId = (Integer) residentIdObj;
                    bloodPressure.setResidentId(residentId);
                } else if (residentIdObj instanceof String) {
                    try {
                        residentId = Integer.parseInt((String) residentIdObj);
                        bloodPressure.setResidentId(residentId);
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "老人ID格式错误");
                        return result;
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "缺少老人ID");
                return result;
            }
            
            // 设置老人姓名
            if (requestData.containsKey("residentName")) {
                bloodPressure.setResidentName(requestData.get("residentName").toString());
            } else if (residentId != null) {
                // 自动根据residentId查询老人姓名
                try {
                    Resident resident = residentService.getById(residentId);
                    if (resident != null) {
                        bloodPressure.setResidentName(resident.getName());
                    }
                } catch (Exception e) {
                    // 查询失败不影响保存
                }
            }
            
            // 设置血压值
            if (requestData.containsKey("systolic")) {
                Object systolicObj = requestData.get("systolic");
                if (systolicObj instanceof Integer) {
                    bloodPressure.setSystolic((Integer) systolicObj);
                } else if (systolicObj instanceof String) {
                    try {
                        bloodPressure.setSystolic(Integer.parseInt((String) systolicObj));
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "收缩压格式错误");
                        return result;
                    }
                }
            }
            
            if (requestData.containsKey("diastolic")) {
                Object diastolicObj = requestData.get("diastolic");
                if (diastolicObj instanceof Integer) {
                    bloodPressure.setDiastolic((Integer) diastolicObj);
                } else if (diastolicObj instanceof String) {
                    try {
                        bloodPressure.setDiastolic(Integer.parseInt((String) diastolicObj));
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "舒张压格式错误");
                        return result;
                    }
                }
            }
            
            // 设置测量时间
            if (requestData.containsKey("measureTime")) {
                Object measureTimeObj = requestData.get("measureTime");
                if (measureTimeObj instanceof String) {
                    bloodPressure.setMeasureTime(parseDate((String) measureTimeObj));
                } else if (measureTimeObj instanceof Date) {
                    bloodPressure.setMeasureTime((Date) measureTimeObj);
                }
            } else {
                bloodPressure.setMeasureTime(new Date());
            }
            
            // 设置备注
            if (requestData.containsKey("notes")) {
                bloodPressure.setNotes(requestData.get("notes").toString());
            }
            
            // 设置创建和更新时间
            bloodPressure.setCreateTime(new Date());
            bloodPressure.setUpdateTime(new Date());
            
            // 保存记录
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
     * 根据老人ID获取血糖记录
     */
    @GetMapping("/blood-sugar/{residentId}")
    public Map<String, Object> getBloodSugarRecordsByResidentId(@PathVariable("residentId") Integer residentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BloodSugar> records = bloodSugarService.getBloodSugarRecordsByResidentId(residentId);
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取老人血糖记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取老人血糖记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加血糖记录
     */
    @PostMapping("/blood-sugar")
    public Map<String, Object> addBloodSugarRecord(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建血糖记录对象
            BloodSugar bloodSugar = new BloodSugar();
            
            // 设置老人信息
            Integer residentId = null;
            if (requestData.containsKey("residentId")) {
                Object residentIdObj = requestData.get("residentId");
                if (residentIdObj instanceof Integer) {
                    residentId = (Integer) residentIdObj;
                    bloodSugar.setResidentId(residentId);
                } else if (residentIdObj instanceof String) {
                    try {
                        residentId = Integer.parseInt((String) residentIdObj);
                        bloodSugar.setResidentId(residentId);
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "老人ID格式错误");
                        return result;
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "缺少老人ID");
                return result;
            }
            
            // 设置老人姓名
            if (requestData.containsKey("residentName")) {
                bloodSugar.setResidentName(requestData.get("residentName").toString());
            } else if (residentId != null) {
                // 自动根据residentId查询老人姓名
                try {
                    Resident resident = residentService.getById(residentId);
                    if (resident != null) {
                        bloodSugar.setResidentName(resident.getName());
                    }
                } catch (Exception e) {
                    // 查询失败不影响保存
                }
            }
            
            // 设置血糖值
            if (requestData.containsKey("level")) {
                Object levelObj = requestData.get("level");
                if (levelObj instanceof Double) {
                    bloodSugar.setLevel((Double) levelObj);
                } else if (levelObj instanceof Integer) {
                    bloodSugar.setLevel(((Integer) levelObj).doubleValue());
                } else if (levelObj instanceof String) {
                    try {
                        bloodSugar.setLevel(Double.parseDouble((String) levelObj));
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "血糖值格式错误");
                        return result;
                    }
                }
            }
            
            // 设置测量状态
            if (requestData.containsKey("status")) {
                bloodSugar.setStatus(requestData.get("status").toString());
            }
            
            // 设置测量时间
            if (requestData.containsKey("measureTime")) {
                Object measureTimeObj = requestData.get("measureTime");
                if (measureTimeObj instanceof String) {
                    bloodSugar.setMeasureTime(parseDate((String) measureTimeObj));
                } else if (measureTimeObj instanceof Date) {
                    bloodSugar.setMeasureTime((Date) measureTimeObj);
                }
            } else {
                bloodSugar.setMeasureTime(new Date());
            }
            
            // 设置备注
            if (requestData.containsKey("notes")) {
                bloodSugar.setNotes(requestData.get("notes").toString());
            }
            
            // 设置创建和更新时间
            bloodSugar.setCreateTime(new Date());
            bloodSugar.setUpdateTime(new Date());
            
            // 保存记录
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
     * 根据老人ID获取心率记录
     */
    @GetMapping("/heart-rate/{residentId}")
    public Map<String, Object> getHeartRateRecordsByResidentId(@PathVariable("residentId") Integer residentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<HeartRate> records = heartRateService.getHeartRateRecordsByResidentId(residentId);
            result.put("success", true);
            result.put("data", records);
            result.put("message", "获取老人心率记录成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取老人心率记录失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加心率记录
     */
    @PostMapping("/heart-rate")
    public Map<String, Object> addHeartRateRecord(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建心率记录对象
            HeartRate heartRate = new HeartRate();
            
            // 设置老人信息
            Integer residentId = null;
            if (requestData.containsKey("residentId")) {
                Object residentIdObj = requestData.get("residentId");
                if (residentIdObj instanceof Integer) {
                    residentId = (Integer) residentIdObj;
                    heartRate.setResidentId(residentId);
                } else if (residentIdObj instanceof String) {
                    try {
                        residentId = Integer.parseInt((String) residentIdObj);
                        heartRate.setResidentId(residentId);
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "老人ID格式错误");
                        return result;
                    }
                }
            } else {
                result.put("success", false);
                result.put("message", "缺少老人ID");
                return result;
            }
            
            // 设置老人姓名
            if (requestData.containsKey("residentName")) {
                heartRate.setResidentName(requestData.get("residentName").toString());
            } else if (residentId != null) {
                // 自动根据residentId查询老人姓名
                try {
                    Resident resident = residentService.getById(residentId);
                    if (resident != null) {
                        heartRate.setResidentName(resident.getName());
                    }
                } catch (Exception e) {
                    // 查询失败不影响保存
                }
            }
            
            // 设置心率值
            if (requestData.containsKey("rate")) {
                Object rateObj = requestData.get("rate");
                if (rateObj instanceof Integer) {
                    heartRate.setRate((Integer) rateObj);
                } else if (rateObj instanceof String) {
                    try {
                        heartRate.setRate(Integer.parseInt((String) rateObj));
                    } catch (NumberFormatException e) {
                        result.put("success", false);
                        result.put("message", "心率值格式错误");
                        return result;
                    }
                }
            }
            
            // 设置测量时间
            if (requestData.containsKey("measureTime")) {
                Object measureTimeObj = requestData.get("measureTime");
                if (measureTimeObj instanceof String) {
                    heartRate.setMeasureTime(parseDate((String) measureTimeObj));
                } else if (measureTimeObj instanceof Date) {
                    heartRate.setMeasureTime((Date) measureTimeObj);
                }
            } else {
                heartRate.setMeasureTime(new Date());
            }
            
            // 设置备注
            if (requestData.containsKey("notes")) {
                heartRate.setNotes(requestData.get("notes").toString());
            }
            
            // 设置创建和更新时间
            heartRate.setCreateTime(new Date());
            heartRate.setUpdateTime(new Date());
            
            // 保存记录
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
