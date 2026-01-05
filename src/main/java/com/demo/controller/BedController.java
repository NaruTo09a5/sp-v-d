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
    public Map<String, Object> addBed(@RequestBody Bed bed){
        Map<String, Object> result = new HashMap<>();
        try {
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
    public Map<String, Object> updateBed(@RequestBody Bed bed){
        Map<String, Object> result = new HashMap<>();
        try {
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
            
            // 更新新床位信息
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
        }
        return result;
    }
}
