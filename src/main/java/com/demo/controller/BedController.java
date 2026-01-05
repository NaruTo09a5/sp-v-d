package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.pojo.Bed;
import com.demo.pojo.Resident;
import com.demo.service.BedService;
import com.demo.service.ResidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/beds")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BedController {
    @Autowired
    private BedService bedService;
    
    @Autowired
    private ResidentService residentService;

    @GetMapping("/by-resident")
    public Map<String, Object> getBedByResidentId(@RequestParam("residentId") Integer residentId){
        Map<String, Object> result = new HashMap<>();
        try {
            LambdaQueryWrapper<Bed> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Bed::getResidentId, residentId);
            Bed bed = this.bedService.getOne(wrapper);
            result.put("success", true);
            result.put("data", bed);
            result.put("message", "获取床位信息成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取床位信息失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据房间ID获取床位列表，包含入住人信息
     */
    @GetMapping("/{roomId}")
    public Map<String, Object> getBedsByRoomId(@PathVariable("roomId") Integer roomId){
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取房间下的所有床位
            List<Bed> bedList = this.bedService.list(new LambdaQueryWrapper<Bed>().eq(Bed::getRoomId, roomId).orderByAsc(Bed::getId));
            List<Map<String, Object>> bedInfoList = bedList.stream().map(bed -> {
                Map<String, Object> bedInfo = new HashMap<>();
                bedInfo.put("id", bed.getId());
                bedInfo.put("bedNumber", bed.getBedNumber());
                bedInfo.put("status", bed.getStatus());
                bedInfo.put("residentId", bed.getResidentId());
                bedInfo.put("createTime", bed.getCreateTime());
                bedInfo.put("updateTime", bed.getUpdateTime());
                
                // 添加备注字段，默认为"无备注"
                bedInfo.put("notes", "无备注");
                
                // 如果有入住人，获取入住人信息
                if (bed.getResidentId() != null) {
                    // 根据residentId查询Resident信息
                    Resident resident = this.residentService.getById(bed.getResidentId());
                    if (resident != null) {
                        bedInfo.put("residentName", resident.getName());
                        bedInfo.put("residentPhone", resident.getPhone());
                        bedInfo.put("checkInDate", resident.getEntryDate());
                        bedInfo.put("checkOutDate", resident.getExitDate());
                    } else {
                        bedInfo.put("residentName", "暂无住户");
                        bedInfo.put("residentPhone", "");
                        bedInfo.put("checkInDate", "");
                        bedInfo.put("checkOutDate", "");
                    }
                } else {
                    bedInfo.put("residentName", "暂无住户");
                    bedInfo.put("residentPhone", "");
                    bedInfo.put("checkInDate", "");
                    bedInfo.put("checkOutDate", "");
                }
                return bedInfo;
            }).collect(Collectors.toList());
            result.put("data", bedInfoList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取床位列表失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取所有床位
     */
    @GetMapping("/all")
    public Map<String, Object> getAll(){
        Map<String, Object> result = new HashMap<>();
        try {
            List<Bed> bedList = this.bedService.getAll();
            // 获取床位详细信息，包含入住人信息
            List<Map<String, Object>> bedInfoList = bedList.stream().map(bed -> {
                Map<String, Object> bedInfo = new HashMap<>();
                bedInfo.put("id", bed.getId());
                bedInfo.put("bedNumber", bed.getBedNumber());
                bedInfo.put("status", bed.getStatus());
                bedInfo.put("roomId", bed.getRoomId());
                bedInfo.put("residentId", bed.getResidentId());
                bedInfo.put("createTime", bed.getCreateTime());
                bedInfo.put("updateTime", bed.getUpdateTime());
                
                // 添加备注字段，默认为"无备注"
                bedInfo.put("notes", "无备注");
                
                // 如果有入住人，获取入住人信息
                if (bed.getResidentId() != null) {
                    // 根据residentId查询Resident信息
                    Resident resident = this.residentService.getById(bed.getResidentId());
                    if (resident != null) {
                        bedInfo.put("residentName", resident.getName());
                        bedInfo.put("residentPhone", resident.getPhone());
                        bedInfo.put("checkInDate", resident.getEntryDate());
                        bedInfo.put("checkOutDate", resident.getExitDate());
                    } else {
                        bedInfo.put("residentName", "暂无住户");
                        bedInfo.put("residentPhone", "");
                        bedInfo.put("checkInDate", "");
                        bedInfo.put("checkOutDate", "");
                    }
                } else {
                    bedInfo.put("residentName", "暂无住户");
                    bedInfo.put("residentPhone", "");
                    bedInfo.put("checkInDate", "");
                    bedInfo.put("checkOutDate", "");
                }
                return bedInfo;
            }).collect(Collectors.toList());
            result.put("data", bedInfoList);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取所有床位失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取床位列表（支持分页、房间ID和状态搜索）
     */
    @GetMapping("/list")
    public Map<String, Object> getBedList(
            @RequestParam(name = "roomId", required = false) Integer roomId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<Bed> bedList = bedService.getBedList(roomId, status, page, pageSize);
            result.put("success", true);
            result.put("data", bedList.getRecords());
            result.put("total", bedList.getTotal());
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取床位列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取床位列表失败：" + e.getMessage());
        }
        return result;
    }
    
    @PostMapping
    public Map<String, Object> addBed(@RequestBody Map<String, Object> bedData){
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 创建Bed对象
            Bed bed = new Bed();
            bed.setBedNumber((String) bedData.get("bedNumber"));
            bed.setRoomId((Integer) bedData.get("roomId"));
            bed.setStatus((Integer) bedData.get("status"));
            
            // 2. 处理居民信息
            if (bed.getStatus() == 1) {
                // 床位已占用，创建居民信息
                Resident resident = new Resident();
                resident.setName((String) bedData.get("residentName"));
                resident.setPhone((String) bedData.get("residentPhone"));
                
                // 处理入住和离院时间
                if (bedData.get("checkInDate") != null) {
                    // 转换日期格式
                    String checkInDateStr = (String) bedData.get("checkInDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    resident.setEntryDate(sdf.parse(checkInDateStr));
                }
                if (bedData.get("checkOutDate") != null) {
                    String checkOutDateStr = (String) bedData.get("checkOutDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    resident.setExitDate(sdf.parse(checkOutDateStr));
                }
                
                // 设置居民状态
                resident.setStatus("入住");
                
                // 保存居民信息
                residentService.save(resident);
                
                // 关联居民ID到床位
                bed.setResidentId(resident.getId());
            }
            
            // 3. 保存床位信息
            boolean success = this.bedService.save(bed);
            result.put("success", success);
            if (success) {
                result.put("message", "添加床位成功");
            } else {
                result.put("message", "添加床位失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加床位失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
    
    @DeleteMapping
    public Map<String, Object> deleteBedById(@RequestParam("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = this.bedService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除床位成功");
            } else {
                result.put("message", "删除床位失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除床位失败：" + e.getMessage());
        }
        return result;
    }
    
    @PutMapping
    public Map<String, Object> updateBed(@RequestBody Map<String, Object> bedData){
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 获取Bed对象
            Integer bedId = (Integer) bedData.get("id");
            if (bedId == null) {
                result.put("success", false);
                result.put("message", "更新床位失败：ID不能为空");
                return result;
            }
            Bed bed = bedService.getById(bedId);
            if (bed == null) {
                result.put("success", false);
                result.put("message", "更新床位失败：床位不存在");
                return result;
            }
            
            // 处理老人换床位的情况
            if (bed.getResidentId() != null) {
                // 查找该老人当前所在的床位
                LambdaQueryWrapper<Bed> oldBedWrapper = new LambdaQueryWrapper<>();
                oldBedWrapper.eq(Bed::getResidentId, bed.getResidentId());
                oldBedWrapper.ne(Bed::getId, bed.getId()); // 排除当前要更新的床位
                Bed oldBed = this.bedService.getOne(oldBedWrapper);
                
                // 如果该老人已经在其他床位，将原来的床位设置为空闲
                if (oldBed != null) {
                    oldBed.setStatus(0); // 0表示空闲
                    oldBed.setResidentId(null); // 清空住户ID
                    this.bedService.updateById(oldBed);
                }
            }
            
            // 2. 更新床位基本信息
            bed.setBedNumber((String) bedData.get("bedNumber"));
            bed.setRoomId((Integer) bedData.get("roomId"));
            bed.setStatus((Integer) bedData.get("status"));
            
            // 3. 处理居民信息
            Integer newStatus = (Integer) bedData.get("status");
            if (newStatus == 1) {
                // 床位已占用
                Integer residentId = bed.getResidentId();
                Resident resident;
                
                if (residentId != null) {
                    // 更新现有居民信息
                    resident = residentService.getById(residentId);
                    if (resident == null) {
                        // 居民不存在，创建新的
                        resident = new Resident();
                    }
                } else {
                    // 创建新居民信息
                    resident = new Resident();
                }
                
                // 更新居民信息
                resident.setName((String) bedData.get("residentName"));
                resident.setPhone((String) bedData.get("residentPhone"));
                
                // 处理入住和离院时间
                if (bedData.get("checkInDate") != null) {
                    String checkInDateStr = (String) bedData.get("checkInDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    resident.setEntryDate(sdf.parse(checkInDateStr));
                }
                if (bedData.get("checkOutDate") != null) {
                    String checkOutDateStr = (String) bedData.get("checkOutDate");
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    resident.setExitDate(sdf.parse(checkOutDateStr));
                }
                
                // 设置居民状态
                resident.setStatus("入住");
                
                // 保存居民信息
                if (residentId != null) {
                    residentService.updateById(resident);
                } else {
                    residentService.save(resident);
                    residentId = resident.getId();
                    bed.setResidentId(residentId);
                }
            } else {
                // 床位空闲，清空居民ID
                bed.setResidentId(null);
            }
            
            // 4. 保存床位信息
            boolean success = this.bedService.updateById(bed);
            result.put("success", success);
            if (success) {
                result.put("message", "更新床位成功");
            } else {
                result.put("message", "更新床位失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新床位失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }
}
