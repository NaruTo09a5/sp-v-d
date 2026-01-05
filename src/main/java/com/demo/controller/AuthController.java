package com.demo.controller;

import com.demo.pojo.User;
import com.demo.service.UserService;
import org.example.springboot_vaue_demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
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
            
            // 验证用户
            User user = userService.login(username, password);
            if (user != null) {
                // 生成token
                String token = JwtUtil.generateToken(user.getUsername(), user.getRole());
                
                result.put("success", true);
                result.put("data", Map.of(
                    "token", token,
                    "username", user.getUsername(),
                    "role", user.getRole()
                ));
                result.put("message", "登录成功");
            } else {
                result.put("success", false);
                result.put("message", "用户名或密码错误");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登录失败：" + e.getMessage());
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
                    String role = JwtUtil.getRoleFromToken(token);
                    
                    result.put("success", true);
                    result.put("data", Map.of(
                        "username", username,
                        "role", role
                    ));
                    result.put("message", "获取用户信息成功");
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
}