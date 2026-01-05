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
    public Bed getBedByResidentId(@RequestParam("residentId") Integer residentId){
        LambdaQueryWrapper<Bed> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Bed::getResidentId, residentId);
        return this.bedService.getOne(wrapper);
    }
    
    /**
     * 根据房间ID获取床位列表，包含入住人信息
     */
    @GetMapping("/{roomId}")
    public List<Map<String, Object>> getBedsByRoomId(@PathVariable("roomId") Integer roomId){
        // 获取房间下的所有床位
        List<Bed> bedList = this.bedService.list(new LambdaQueryWrapper<Bed>().eq(Bed::getRoomId, roomId).orderByAsc(Bed::getId));
        return bedList.stream().map(bed -> {
            Map<String, Object> result = new HashMap<>();
            result.put("id", bed.getId());
            result.put("bedNumber", bed.getBedNumber());
            result.put("status", bed.getStatus());
            result.put("residentId", bed.getResidentId());
            result.put("createTime", bed.getCreateTime());
            result.put("updateTime", bed.getUpdateTime());
            
            // 添加备注字段，默认为"无备注"
            result.put("notes", "无备注");
            
            // 如果有入住人，获取入住人信息
            if (bed.getResidentId() != null) {
                // 根据residentId查询Resident信息
                Resident resident = this.residentService.getById(bed.getResidentId());
                if (resident != null) {
                    result.put("residentName", resident.getName());
                    result.put("residentPhone", resident.getPhone());
                    result.put("checkInDate", resident.getEntryDate());
                    result.put("checkOutDate", resident.getExitDate());
                } else {
                    result.put("residentName", "暂无住户");
                    result.put("residentPhone", "");
                    result.put("checkInDate", "");
                    result.put("checkOutDate", "");
                }
            } else {
                result.put("residentName", "暂无住户");
                result.put("residentPhone", "");
                result.put("checkInDate", "");
                result.put("checkOutDate", "");
            }
            return result;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取所有床位
     */
    @GetMapping("/all")
    public List<Bed> getAll(){
        return this.bedService.getAll();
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
    public Boolean addBed(@RequestBody Bed bed){
        return this.bedService.save(bed);
    }
    
    @DeleteMapping
    public Boolean deleteBedById(@RequestParam("id") Integer id) {
        return this.bedService.removeById(id);
    }
    
    @PutMapping
    public Boolean updateBed(@RequestBody Bed bed){
        return this.bedService.updateById(bed);
    }
}
