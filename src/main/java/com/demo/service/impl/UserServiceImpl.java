package com.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.demo.mapper.UserMapper;
import com.demo.mapper.ResidentMapper;
import com.demo.mapper.HealthRecordMapper;
import com.demo.pojo.User;
import com.demo.pojo.Resident;
import com.demo.pojo.HealthRecord;
import com.demo.service.UserService;
import com.demo.utils.SecureUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ResidentMapper residentMapper;
    
    @Autowired
    private HealthRecordMapper healthRecordMapper;
    
    // 使用 MD5 加密，不再需要 BCryptPasswordEncoder

    
    @Override
    public User login(String username, String password) {
        try {
            System.out.println("登录尝试: username=" + username + ", password=" + password);
            User user = userMapper.selectByUsername(username);
            System.out.println("用户查询结果: " + (user != null ? "存在" : "不存在"));
            if (user != null) {
                System.out.println("用户密码: " + user.getPassword());
                System.out.println("密码长度: " + user.getPassword().length());
                System.out.println("密码是否为BCrypt格式: " + user.getPassword().startsWith("$2a$"));
                System.out.println("用户角色: " + user.getRole());
                
                boolean passwordMatch = false;
                
                // 特殊处理elder角色的密码验证
                if ("elder".equals(user.getRole())) {
                    System.out.println("Elder角色登录，尝试身份证后六位验证");
                    // 使用用户自身的idCard字段进行验证
                    if (user.getIdCard() != null && user.getIdCard().length() >= 6) {
                        // 提取身份证后六位
                        String idCardLastSix = user.getIdCard().substring(user.getIdCard().length() - 6);
                        System.out.println("身份证后六位: " + idCardLastSix);
                        // 验证密码是否为身份证后六位
                        if (password.equals(idCardLastSix)) {
                            System.out.println("身份证后六位验证成功");
                            passwordMatch = true;
                        }
                    } else {
                    System.out.println("用户身份证信息为空或长度不足，跳过身份证后六位验证");
                }
                }
                
                // 如果身份证后六位验证失败，尝试常规密码验证
                if (!passwordMatch) {
                    // 检查密码是否为BCrypt格式
                    if (user.getPassword().startsWith("$2a$")) {
                        // 使用BCrypt验证密码
                        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                        passwordMatch = passwordEncoder.matches(password, user.getPassword());
                        System.out.println("使用BCrypt验证密码，结果: " + passwordMatch);
                    } else {
                        // 使用MD5加密后比较（适用于新注册的用户）
                        String md5Password = SecureUtil.md5(password);
                        passwordMatch = md5Password != null && md5Password.equals(user.getPassword());
                        System.out.println("使用MD5验证密码，结果: " + passwordMatch);
                    }
                }
                
                // 验证密码和用户状态
                if (passwordMatch && user.getStatus() == 1) {
                    System.out.println("密码验证成功");
                    return user;
                } else {
                    System.out.println("密码验证失败");
                    System.out.println("用户状态: " + user.getStatus());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public boolean register(String username, String password, String realName, String phone, String role) {
        try {
            System.out.println("开始注册用户: username=" + username + ", realName=" + realName + ", phone=" + phone + ", role=" + role);
            
            // 检查用户名是否已存在
            System.out.println("检查用户名是否已存在");
            User existingUser = userMapper.selectByUsername(username);
            System.out.println("用户名检查结果: " + (existingUser != null ? "已存在" : "不存在"));
            if (existingUser != null) {
                return false; // 用户名已存在
            }
            
            // 创建新用户
            System.out.println("创建新用户");
            User newUser = new User();
            newUser.setUsername(username);
            // 使用MD5加密密码，并检查返回值
            String encryptedPassword = SecureUtil.md5(password);
            if (encryptedPassword == null) {
                System.out.println("密码加密失败");
                return false;
            }
            newUser.setPassword(encryptedPassword); // 使用MD5加密密码
            newUser.setRole(role);
            newUser.setStatus(1); // 默认状态为启用
            newUser.setRealName(realName);
            newUser.setPhone(phone);
            newUser.setCreatedAt(new Date()); // 设置创建时间
            newUser.setUpdatedAt(new Date()); // 设置更新时间
            newUser.setDeleted(0); // 设置默认删除状态为0
            
            System.out.println("准备保存用户: " + newUser);
            
            // 保存用户
            int result = userMapper.insert(newUser);
            System.out.println("用户保存结果: " + result);
            return result > 0;
        } catch (Exception e) {
            System.out.println("注册过程中发生异常");
            e.printStackTrace();
            return false;
        }
    }
    
    @Transactional
    @Override
    public boolean registerElder(String username, String password, String realName, String idCard, String phone) {
        try {
            // 检查用户名是否已存在
            User existingUser = userMapper.selectByUsername(username);
            if (existingUser != null) {
                return false; // 用户名已存在
            }
            
            // 创建新用户
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(SecureUtil.md5(password)); // 使用MD5加密密码
            newUser.setRole("elder"); // 老人角色
            newUser.setStatus(1); // 默认状态为启用
            newUser.setRealName(realName);
            newUser.setIdCard(idCard);
            newUser.setPhone(phone);
            newUser.setCreatedAt(new Date()); // 设置创建时间
            newUser.setUpdatedAt(new Date()); // 设置更新时间
            newUser.setDeleted(0); // 设置默认删除状态为0
            
            // 保存用户
            int userResult = userMapper.insert(newUser);
            if (userResult <= 0) {
                return false;
            }
            
            // 创建老人档案
            Resident resident = new Resident();
            resident.setName(realName);
            resident.setIdCard(idCard != null ? idCard : ""); // 当idCard为null时，设置为空字符串
            resident.setGender("未知"); // 设置默认性别
            resident.setAge(0); // 设置默认年龄
            resident.setPhone(phone);
            resident.setEmergencyContact("无"); // 设置默认紧急联系人
            resident.setEmergencyPhone("无"); // 设置默认紧急联系人电话
            resident.setEntryDate(new Date());
            resident.setExitDate(null); // 设置默认退房日期
            resident.setRoomNumber("无"); // 设置默认房间号
            resident.setBedNumber("无"); // 设置默认床位号
            resident.setStatus("入住");
            resident.setCreateTime(new Date());
            resident.setUpdateTime(new Date());
            resident.setUserId(newUser.getId()); // 设置用户ID，建立关联
            
            // 保存老人档案
            int residentResult = residentMapper.insert(resident);
            if (residentResult <= 0) {
                return false;
            }
            
            // 创建健康档案
            HealthRecord healthRecord = new HealthRecord();
            healthRecord.setResidentId(resident.getId());
            healthRecord.setResidentName(realName);
            healthRecord.setRoomNumber("无"); // 设置默认房间号
            healthRecord.setBedNumber("无"); // 设置默认床位号
            healthRecord.setMedicalHistory("无"); // 设置默认既往病史
            healthRecord.setAllergyHistory("无"); // 设置默认过敏史
            healthRecord.setBloodType("未知"); // 设置默认血型
            healthRecord.setHeight(0.0); // 设置默认身高
            healthRecord.setWeight(0.0); // 设置默认体重
            healthRecord.setHealthNotes("无"); // 设置默认健康状况
            healthRecord.setUpdateTime(new Date());
            
            // 保存健康档案
            int healthRecordResult = healthRecordMapper.insert(healthRecord);
            return healthRecordResult > 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("注册失败：" + e.getMessage());
        }
    }
    
    // 实现测试方法
    @Override
    public String test() {
        System.out.println("测试方法被调用");
        return "测试成功";
    }
}