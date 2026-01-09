package com.demo.controller;

import com.demo.pojo.User;
import com.demo.service.UserService;
import org.example.springboot_vaue_demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping({"/auth", "/user"})
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            // 用户名登录
            User user = userService.login(username, password);
            
            if (user != null) {
                // 生成token
                String token = JwtUtil.generateToken(user.getUsername(), user.getRole());
                
                result.put("success", true);
                result.put("code", "200"); // 添加code字段以兼容前端
                result.put("data", Map.of(
                    "token", token,
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "role", user.getRole(),
                    "name", user.getName()
                ));
                result.put("message", "登录成功");
                result.put("msg", "登录成功"); // 添加msg字段以兼容前端
            } else {
                result.put("success", false);
                result.put("code", "500"); // 添加code字段以兼容前端
                result.put("message", "用户名或密码错误");
                result.put("msg", "用户名或密码错误"); // 添加msg字段以兼容前端
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("code", "500"); // 添加code字段以兼容前端
            result.put("message", "登录失败：" + e.getMessage());
            result.put("msg", "登录失败：" + e.getMessage()); // 添加msg字段以兼容前端
        }
        
        return result;
    }
    
    @GetMapping("/current")
    public Map<String, Object> getCurrentUser(@RequestHeader("Authorization") String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证token
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                if (JwtUtil.validateToken(token)) {
                    String username = JwtUtil.getUsernameFromToken(token);
                    
                    // 获取完整的用户信息
                    User user = userService.getUserByUsername(username);
                    if (user != null) {
                        result.put("success", true);
                        result.put("data", Map.of(
                            "username", user.getUsername(),
                            "role", user.getRole(),
                            "realName", user.getRealName(),
                            "idCard", user.getIdCard(),
                            "phone", user.getPhone()
                        ));
                        result.put("message", "获取用户信息成功");
                    } else {
                        result.put("success", false);
                        result.put("message", "用户不存在");
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "token无效");
                }
            } else {
                result.put("success", false);
                result.put("message", "token不存在");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户信息失败：" + e.getMessage());
        }
        
        return result;
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> registerRequest) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            System.out.println("接收到注册请求: " + registerRequest);
            
            String username = (String) registerRequest.get("username");
            String password = (String) registerRequest.get("password");
            
            System.out.println("注册请求参数: username=" + username + ", password=" + password);
            
            // 1. 判空
            if (username == null || password == null) {
                result.put("success", false);
                result.put("code", "500");
                result.put("message", "账号或密码不能为空");
                result.put("msg", "账号或密码不能为空");
                return result;
            }
            
            // 2. 检查是否已存在
            User existUser = userService.getUserByUsername(username);
            if (existUser != null) {
                result.put("success", false);
                result.put("code", "500");
                result.put("message", "该手机号已注册");
                result.put("msg", "该手机号已注册");
                return result;
            }
            
            // 3. 获取并校验名字
            String name = (String) registerRequest.get("name");
            if (name == null || name.trim().isEmpty()) {
                result.put("success", false);
                result.put("code", "500");
                result.put("message", "请输入老人姓名");
                result.put("msg", "请输入老人姓名");
                return result;
            }
            
            // 4. 调用服务层进行注册
            // 这里使用默认角色 elder
            boolean success = userService.register(username, password, name, username, "elder");
            
            System.out.println("注册结果: " + success);
            
            if (success) {
                result.put("success", true);
                result.put("code", "200");
                result.put("message", "注册成功");
                result.put("msg", "注册成功");
            } else {
                result.put("success", false);
                result.put("code", "500");
                result.put("message", "注册失败");
                result.put("msg", "注册失败");
            }
        } catch (Exception e) {
            System.out.println("注册失败: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("code", "500");
            result.put("message", "注册失败：" + e.getMessage());
            result.put("msg", "注册失败：" + e.getMessage());
        }
        
        System.out.println("返回注册结果: " + result);
        return result;
    }
}