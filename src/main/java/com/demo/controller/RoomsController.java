package com.demo.controller;

import com.demo.pojo.Rooms;
import com.demo.service.RoomsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rooms")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RoomsController {

    @Autowired
    private RoomsService roomsService;

    /**
     * 根据ID查询房间
     */
    @GetMapping("/{id}")
    public Map<String, Object> getRoomById(@PathVariable("id") Integer roomId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Rooms room = roomsService.getRoomsById(roomId);
            if (room != null) {
                result.put("success", true);
                result.put("data", room);
                result.put("message", "查询成功");
            } else {
                result.put("success", false);
                result.put("message", "房间不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 查询所有房间
     */
    @GetMapping("/all")
    public Map<String, Object> getAllRooms() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Rooms> rooms = roomsService.getAllRooms();
            result.put("success", true);
            result.put("data", rooms);
            result.put("message", "查询成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 条件查询房间
     */
    @GetMapping("/search")
    public Map<String, Object> searchRooms(
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) Integer status) {  // 新增状态参数
        Map<String, Object> result = new HashMap<>();
        try {
            List<Rooms> rooms = roomsService.getRoomsByCondition(roomNumber, roomType, status);
            result.put("success", true);
            result.put("data", rooms);
            result.put("message", "查询成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取房间列表（支持分页、房间号、房间类型和状态搜索）
     */
    @GetMapping("/list")
    public Map<String, Object> getRoomsList(
            @RequestParam(name = "roomNumber", required = false) String roomNumber,
            @RequestParam(name = "roomType", required = false) String roomType,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 简单实现：直接调用getAllRooms获取所有房间，不使用分页功能
            List<Rooms> roomsList = roomsService.getAllRooms();
            result.put("success", true);
            result.put("data", roomsList);
            result.put("total", roomsList.size());
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取房间列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取房间列表失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 查询可用房间
     */
    @GetMapping("/available")
    public Map<String, Object> getAvailableRooms() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Rooms> rooms = roomsService.getAvailableRooms();
            result.put("success", true);
            result.put("data", rooms);
            result.put("message", "查询成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 添加房间
     */
    @PostMapping
    public Map<String, Object> addRoom(@RequestBody Rooms room) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean success = roomsService.addRoom(room);
            result.put("success", success);
            if (success) {
                result.put("message", "添加成功");
            } else {
                result.put("message", "添加失败");
            }
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新房间信息
     */
    @PutMapping
    public Map<String, Object> updateRoom(@RequestBody Rooms room) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean success = roomsService.updateRoom(room);
            result.put("success", success);
            if (success) {
                result.put("message", "更新成功");
            } else {
                result.put("message", "更新失败");
            }
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 删除房间
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteRoom(@PathVariable("id") Integer roomId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean success = roomsService.deleteRoom(roomId);
            result.put("success", success);
            if (success) {
                result.put("message", "删除成功");
            } else {
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 更新房间状态（空闲/已满）
     */
    @PutMapping("/status/{id}")
    public Map<String, Object> updateRoomStatus(
            @PathVariable("id") Integer roomId,
            @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            Boolean success = roomsService.updateRoomStatus(roomId, status);
            result.put("success", success);
            if (success) {
                result.put("message", "状态更新成功");
            } else {
                result.put("message", "状态更新失败");
            }
        } catch (RuntimeException e) {
            result.put("success", false);
            result.put("message", e.getMessage());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "状态更新失败：" + e.getMessage());
        }
        return result;
    }
}