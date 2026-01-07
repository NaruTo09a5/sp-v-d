package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.pojo.Resident;
import com.demo.pojo.ResidentHistory;
import com.demo.pojo.Bed;
import com.demo.pojo.HealthRecord;
import com.demo.service.ResidentService;
import com.demo.service.ResidentHistoryService;
import com.demo.service.BedService;
import com.demo.service.HealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resident")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResidentController {

    /**
     * 解析日期字符串为Date对象
     * @param dateStr 日期字符串
     * @return Date对象
     */
    private Date parseDate(Object dateStr) {
        if (dateStr == null) {
            return null;
        }
        
        if (dateStr instanceof Date) {
            return (Date) dateStr;
        }
        
        String dateString = dateStr.toString();
        if (dateString.isEmpty()) {
            return null;
        }
        
        // 支持多种日期格式
        String[] formats = {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",  // ISO格式
            "yyyy-MM-dd'T'HH:mm:ss",        // ISO格式（无毫秒）
            "yyyy-MM-dd",                  // 简单日期格式
            "yyyy/MM/dd",                  // 斜杠分隔格式
            "MM/dd/yyyy"                   // 月/日/年格式
        };
        
        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                return sdf.parse(dateString);
            } catch (ParseException e) {
                // 尝试下一种格式
            }
        }
        
        return null;
    }

    @Autowired
    private ResidentService residentService;
    
    @Autowired
    private ResidentHistoryService residentHistoryService;
    
    @Autowired
    private BedService bedService;
    
    @Autowired
    private HealthRecordService healthRecordService;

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
    public Map<String, Object> addResident(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 解析入住信息
            Resident resident = new Resident();
            resident.setName((String) data.get("name"));
            resident.setIdCard((String) data.get("idCard"));
            resident.setGender((String) data.get("gender"));
            
            // 处理年龄字段，支持字符串和数字类型
            Object ageObj = data.get("age");
            if (ageObj != null) {
                if (ageObj instanceof Integer) {
                    resident.setAge((Integer) ageObj);
                } else if (ageObj instanceof String) {
                    try {
                        resident.setAge(Integer.parseInt((String) ageObj));
                    } catch (NumberFormatException e) {
                        resident.setAge(0);
                    }
                }
            }
            
            resident.setPhone((String) data.get("phone"));
            resident.setEmergencyContact((String) data.get("emergencyContact"));
            resident.setEmergencyPhone((String) data.get("emergencyPhone"));
            resident.setEntryDate(parseDate(data.get("entryDate")));
            resident.setRoomNumber((String) data.get("roomNumber"));
            resident.setBedNumber((String) data.get("bedNumber"));
            resident.setStatus((String) data.get("status"));
            
            // 检查身份证号是否已存在
            Resident existingResident = residentService.getByidCard(resident.getIdCard());
            if (existingResident != null) {
                result.put("success", false);
                result.put("message", "该身份证号已存在，请检查");
                return result;
            }
            
            // 保存入住信息
            boolean success = residentService.save(resident);
            if (success) {
                // 查找对应的床位（根据床位号和房间号）
                LambdaQueryWrapper<Bed> bedWrapper = new LambdaQueryWrapper<>();
                bedWrapper.eq(Bed::getBedNumber, resident.getBedNumber());
                Bed bed = bedService.getOne(bedWrapper);
                
                // 将床位设置为已占用状态
                if (bed != null) {
                    bed.setStatus(2); // 2表示已占用（与数据库一致）
                    bed.setResidentId(resident.getId());
                    bedService.updateById(bed);
                }
                
                // 处理健康信息 - 无论是否提供健康信息，都创建健康档案
                HealthRecord healthRecord = new HealthRecord();
                healthRecord.setResidentId(resident.getId());
                healthRecord.setResidentName(resident.getName());
                healthRecord.setRoomNumber(resident.getRoomNumber());
                healthRecord.setBedNumber(resident.getBedNumber());
                healthRecord.setUpdateTime(new Date());
                
                // 如果提供了健康信息，填充相应字段
                if (data.containsKey("healthRecord")) {
                    Map<String, Object> healthData = (Map<String, Object>) data.get("healthRecord");
                    healthRecord.setMedicalHistory((String) healthData.get("medicalHistory"));
                    healthRecord.setAllergyHistory((String) healthData.get("allergyHistory"));
                    healthRecord.setBloodType((String) healthData.get("bloodType"));
                    
                    // 处理身高和体重字段，支持字符串和数字类型
                    Object heightObj = healthData.get("height");
                    if (heightObj != null) {
                        if (heightObj instanceof Double) {
                            healthRecord.setHeight((Double) heightObj);
                        } else if (heightObj instanceof String) {
                            try {
                                healthRecord.setHeight(Double.parseDouble((String) heightObj));
                            } catch (NumberFormatException e) {
                                healthRecord.setHeight(0.0);
                            }
                        }
                    }
                    
                    Object weightObj = healthData.get("weight");
                    if (weightObj != null) {
                        if (weightObj instanceof Double) {
                            healthRecord.setWeight((Double) weightObj);
                        } else if (weightObj instanceof String) {
                            try {
                                healthRecord.setWeight(Double.parseDouble((String) weightObj));
                            } catch (NumberFormatException e) {
                                healthRecord.setWeight(0.0);
                            }
                        }
                    }
                    
                    healthRecord.setHealthNotes((String) healthData.get("healthNotes"));
                }
                
                // 保存健康档案
                healthRecordService.save(healthRecord);
                
                result.put("message", "添加入住登记成功");
            } else {
                result.put("message", "添加入住登记失败");
            }
            result.put("success", success);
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
    public Map<String, Object> updateResident(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 解析入住信息
            Integer residentId = (Integer) data.get("id");
            if (residentId == null) {
                result.put("success", false);
                result.put("message", "入住登记ID不能为空");
                return result;
            }
            
            // 获取原始入住信息
            Resident originalResident = residentService.getById(residentId);
            if (originalResident == null) {
                result.put("success", false);
                result.put("message", "入住登记不存在");
                return result;
            }
            
            // 更新入住信息
            Resident resident = new Resident();
            resident.setId(residentId);
            resident.setName((String) data.get("name"));
            resident.setIdCard((String) data.get("idCard"));
            resident.setGender((String) data.get("gender"));
            
            // 处理年龄字段，支持字符串和数字类型
            Object ageObj = data.get("age");
            if (ageObj != null) {
                if (ageObj instanceof Integer) {
                    resident.setAge((Integer) ageObj);
                } else if (ageObj instanceof String) {
                    try {
                        resident.setAge(Integer.parseInt((String) ageObj));
                    } catch (NumberFormatException e) {
                        resident.setAge(0);
                    }
                }
            }
            
            resident.setPhone((String) data.get("phone"));
            resident.setEmergencyContact((String) data.get("emergencyContact"));
            resident.setEmergencyPhone((String) data.get("emergencyPhone"));
            resident.setEntryDate(parseDate(data.get("entryDate")));
            resident.setExitDate(parseDate(data.get("exitDate")));
            resident.setRoomNumber((String) data.get("roomNumber"));
            resident.setBedNumber((String) data.get("bedNumber"));
            resident.setStatus((String) data.get("status"));
            
            // 检查身份证号是否与其他老人冲突
            if (!originalResident.getIdCard().equals(resident.getIdCard())) {
                Resident existingResident = residentService.getByidCard(resident.getIdCard());
                if (existingResident != null) {
                    result.put("success", false);
                    result.put("message", "该身份证号已存在，请检查");
                    return result;
                }
            }
            
            boolean success = residentService.updateById(resident);
            
            if (success) {
                // 检查房间号或床位号是否发生变化
                if (!originalResident.getRoomNumber().equals(resident.getRoomNumber()) || 
                    !originalResident.getBedNumber().equals(resident.getBedNumber())) {
                    
                    // 1. 查找老人当前占用的所有床位
                    LambdaQueryWrapper<Bed> oldBedWrapper = new LambdaQueryWrapper<>();
                    oldBedWrapper.eq(Bed::getResidentId, resident.getId());
                    List<Bed> oldBeds = bedService.list(oldBedWrapper);
                    
                    // 2. 将原床位设置为可用状态
                    for (Bed oldBed : oldBeds) {
                        oldBed.setStatus(0); // 0表示空闲（与数据库一致）
                        oldBed.setResidentId(null);
                        bedService.updateById(oldBed);
                    }
                    
                    // 3. 查找新床位（根据床位号）
                    LambdaQueryWrapper<Bed> newBedWrapper = new LambdaQueryWrapper<>();
                    newBedWrapper.eq(Bed::getBedNumber, resident.getBedNumber());
                    Bed newBed = bedService.getOne(newBedWrapper);
                    
                    // 4. 将新床位设置为已占用状态
                    if (newBed != null) {
                        newBed.setStatus(2); // 2表示已占用（与数据库一致）
                        newBed.setResidentId(resident.getId());
                        bedService.updateById(newBed);
                    }
                }
                
                // 处理健康信息
                // 查找现有的健康档案
                LambdaQueryWrapper<HealthRecord> healthWrapper = new LambdaQueryWrapper<>();
                healthWrapper.eq(HealthRecord::getResidentId, residentId);
                HealthRecord existingHealthRecord = healthRecordService.getOne(healthWrapper);
                
                if (existingHealthRecord != null) {
                    // 更新现有健康档案
                    existingHealthRecord.setResidentName(resident.getName());
                    existingHealthRecord.setRoomNumber(resident.getRoomNumber());
                    existingHealthRecord.setBedNumber(resident.getBedNumber());
                    existingHealthRecord.setMedicalHistory((String) data.get("medicalHistory"));
                    existingHealthRecord.setAllergyHistory((String) data.get("allergyHistory"));
                    existingHealthRecord.setBloodType((String) data.get("bloodType"));
                    
                    // 处理身高和体重字段，支持字符串和数字类型
                    Object heightObj = data.get("height");
                    if (heightObj != null) {
                        if (heightObj instanceof Double) {
                            existingHealthRecord.setHeight((Double) heightObj);
                        } else if (heightObj instanceof String) {
                            try {
                                existingHealthRecord.setHeight(Double.parseDouble((String) heightObj));
                            } catch (NumberFormatException e) {
                                existingHealthRecord.setHeight(0.0);
                            }
                        }
                    }
                    
                    Object weightObj = data.get("weight");
                    if (weightObj != null) {
                        if (weightObj instanceof Double) {
                            existingHealthRecord.setWeight((Double) weightObj);
                        } else if (weightObj instanceof String) {
                            try {
                                existingHealthRecord.setWeight(Double.parseDouble((String) weightObj));
                            } catch (NumberFormatException e) {
                                existingHealthRecord.setWeight(0.0);
                            }
                        }
                    }
                    
                    existingHealthRecord.setHealthNotes((String) data.get("healthStatus"));
                    existingHealthRecord.setUpdateTime(new Date());
                    
                    healthRecordService.updateById(existingHealthRecord);
                } else {
                    // 创建新健康档案
                    HealthRecord healthRecord = new HealthRecord();
                    healthRecord.setResidentId(resident.getId());
                    healthRecord.setResidentName(resident.getName());
                    healthRecord.setRoomNumber(resident.getRoomNumber());
                    healthRecord.setBedNumber(resident.getBedNumber());
                    healthRecord.setMedicalHistory((String) data.get("medicalHistory"));
                    healthRecord.setAllergyHistory((String) data.get("allergyHistory"));
                    healthRecord.setBloodType((String) data.get("bloodType"));
                    
                    // 处理身高和体重字段，支持字符串和数字类型
                    Object heightObj = data.get("height");
                    if (heightObj != null) {
                        if (heightObj instanceof Double) {
                            healthRecord.setHeight((Double) heightObj);
                        } else if (heightObj instanceof String) {
                            try {
                                healthRecord.setHeight(Double.parseDouble((String) heightObj));
                            } catch (NumberFormatException e) {
                                healthRecord.setHeight(0.0);
                            }
                        }
                    }
                    
                    Object weightObj = data.get("weight");
                    if (weightObj != null) {
                        if (weightObj instanceof Double) {
                            healthRecord.setWeight((Double) weightObj);
                        } else if (weightObj instanceof String) {
                            try {
                                healthRecord.setWeight(Double.parseDouble((String) weightObj));
                            } catch (NumberFormatException e) {
                                healthRecord.setWeight(0.0);
                            }
                        }
                    }
                    
                    healthRecord.setHealthNotes((String) data.get("healthStatus"));
                    healthRecord.setUpdateTime(new Date());
                    
                    healthRecordService.save(healthRecord);
                }
                
                result.put("message", "更新入住登记成功");
                result.put("success", true);
            } else {
                result.put("message", "更新入住登记失败");
                result.put("success", false);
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
     * 根据老人ID获取健康信息
     */
    @GetMapping("/health/{residentId}")
    public Map<String, Object> getHealthByResidentId(@PathVariable("residentId") Integer residentId) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查找老人的健康档案
            LambdaQueryWrapper<HealthRecord> healthWrapper = new LambdaQueryWrapper<>();
            healthWrapper.eq(HealthRecord::getResidentId, residentId);
            HealthRecord healthRecord = healthRecordService.getOne(healthWrapper);
            
            result.put("success", true);
            result.put("data", healthRecord);
            result.put("message", "获取健康信息成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取健康信息失败：" + e.getMessage());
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
    
    /**
     * 老人出院操作
     */
    @PostMapping("/discharge")
    public Map<String, Object> dischargeResident(
            @RequestParam(name = "residentId") Integer residentId,
            @RequestParam(name = "reason") String reason,
            @RequestParam(name = "operator") String operator) {
        Map<String, Object> result = new HashMap<>();
        try {
            residentService.dischargeResident(residentId, reason, operator);
            result.put("success", true);
            result.put("message", "出院操作成功");
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "出院操作失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 根据身份证号查询老人信息
     */
    @GetMapping("/getByIdCard")
    public Map<String, Object> getResidentByIdCard(
            @RequestParam(name = "idCard") String idCard) {
        Map<String, Object> result = new HashMap<>();
        try {
            Resident resident = residentService.getByidCard(idCard);
            result.put("success", true);
            result.put("data", resident);
            result.put("message", "获取老人信息成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取老人信息失败：" + e.getMessage());
        }
        return result;
    }
}