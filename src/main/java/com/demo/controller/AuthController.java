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
                    "role", user.getRole()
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
    public Map<String, Object> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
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
                        result.put("msg", "获取用户信息成功"); // 添加msg字段，与前端保持一致
                    } else {
                        result.put("success", false);
                        result.put("code", "404"); // 添加code字段，与前端保持一致
                        result.put("message", "用户不存在");
                        result.put("msg", "用户不存在"); // 添加msg字段，与前端保持一致
                    }
                } else {
                    result.put("success", false);
                    result.put("code", "401"); // 添加code字段，与前端保持一致
                    result.put("message", "token无效");
                    result.put("msg", "token无效"); // 添加msg字段，与前端保持一致
                }
            } else {
                result.put("success", false);
                result.put("code", "401"); // 添加code字段，与前端保持一致
                result.put("message", "token不存在");
                result.put("msg", "token不存在"); // 添加msg字段，与前端保持一致
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("code", "500"); // 添加code字段，与前端保持一致
            result.put("message", "获取用户信息失败：" + e.getMessage());
            result.put("msg", "获取用户信息失败：" + e.getMessage()); // 添加msg字段，与前端保持一致
        }
        
        return result;
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> registerRequest) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            System.out.println("==================== 开始处理注册请求 ====================");
            System.out.println("接收到注册请求: " + registerRequest);
            
            // 判空registerRequest
            if (registerRequest == null) {
                System.out.println("注册请求参数为null");
                result.put("success", false);
                result.put("code", "400"); // 使用更合理的 HTTP 状态码
                result.put("message", "请求参数不能为空");
                result.put("msg", "请求参数不能为空");
                return result;
            }
            
            String username = (String) registerRequest.get("username");
            String password = (String) registerRequest.get("password");
            
            System.out.println("注册请求参数: username=" + username + ", password=" + password);
            
            // 1. 判空
            if (username == null || password == null) {
                System.out.println("用户名或密码为空");
                result.put("success", false);
                result.put("code", "400"); // 使用更合理的 HTTP 状态码
                result.put("message", "账号或密码不能为空");
                result.put("msg", "账号或密码不能为空");
                return result;
            }
            
            // 2. 检查是否已存在
            System.out.println("检查用户是否已存在: " + username);
            User existUser = userService.getUserByUsername(username);
            System.out.println("用户检查结果: " + (existUser != null ? "已存在" : "不存在"));
            if (existUser != null) {
                result.put("success", false);
                result.put("code", "409"); // 409 Conflict - 资源已存在
                result.put("message", "该手机号已注册");
                result.put("msg", "该手机号已注册");
                return result;
            }
            
            // 3. 获取并校验名字
            String realName = (String) registerRequest.get("name");
            System.out.println("获取到的老人姓名: " + realName);
            if (realName == null || realName.trim().isEmpty()) {
                System.out.println("老人姓名为空");
                result.put("success", false);
                result.put("code", "400"); // 使用更合理的 HTTP 状态码
                result.put("message", "请输入老人姓名");
                result.put("msg", "请输入老人姓名");
                return result;
            }
            
            // 4. 密码强度验证
            System.out.println("验证密码强度: " + password);
            if (!validatePasswordStrength(password)) {
                System.out.println("密码强度不足");
                result.put("success", false);
                result.put("code", "400"); // 使用更合理的 HTTP 状态码
                result.put("message", "密码强度不足，至少8位，包含字母和数字");
                result.put("msg", "密码强度不足，至少8位，包含字母和数字");
                return result;
            }
            
            // 5. 调用服务层进行注册
            // 修正参数传递问题：name 作为 realName，username 作为 phone
            System.out.println("调用服务层进行注册: username=" + username + ", realName=" + realName + ", phone=" + username);
            // 对于老人角色，使用registerElder方法，自动创建老人档案和健康档案
            boolean success = userService.registerElder(username, password, realName, null, username);
            
            System.out.println("注册结果: " + success);
            
            if (success) {
                // 注册成功后返回用户信息
                User newUser = userService.getUserByUsername(username);
                if (newUser != null) {
                    result.put("success", true);
                    result.put("code", "200");
                    result.put("message", "注册成功");
                    result.put("msg", "注册成功");
                    // 返回用户信息，方便前端使用
                    result.put("data", Map.of(
                        "id", newUser.getId(),
                        "username", newUser.getUsername(),
                        "realName", newUser.getRealName(),
                        "phone", newUser.getPhone(),
                        "role", newUser.getRole(),
                        "status", newUser.getStatus()
                    ));
                } else {
                    result.put("success", false);
                    result.put("code", "500");
                    result.put("message", "注册成功但获取用户信息失败");
                    result.put("msg", "注册成功但获取用户信息失败");
                }
            } else {
                result.put("success", false);
                result.put("code", "500");
                result.put("message", "注册失败");
                result.put("msg", "注册失败");
            }
        } catch (IllegalArgumentException e) {
            // 处理参数验证异常
            System.out.println("注册参数错误: " + e.getMessage());
            result.put("success", false);
            result.put("code", "400");
            result.put("message", "参数错误: " + e.getMessage());
            result.put("msg", "参数错误: " + e.getMessage());
        } catch (Exception e) {
            // 处理其他异常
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
    
    /**
     * 密码强度验证
     * @param password 密码
     * @return 是否符合强度要求
     */
    private boolean validatePasswordStrength(String password) {
        // 密码长度至少8位
        if (password == null || password.length() < 8) {
            return false;
        }
        // 包含至少一个字母
        if (!password.matches(".*[a-zA-Z].*")) {
            return false;
        }
        // 包含至少一个数字
        if (!password.matches(".*\\d.*")) {
            return false;
        }
        return true;
    }
    
    // 添加测试接口
    @GetMapping("/test")
    public Map<String, Object> test() {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("接收到测试请求");
            String testResult = userService.test();
            System.out.println("测试结果: " + testResult);
            result.put("success", true);
            result.put("message", "测试成功");
            result.put("data", testResult);
        } catch (Exception e) {
            System.out.println("测试失败: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "测试失败: " + e.getMessage());
        }
        return result;
    }
}