package com.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.mapper.DietRequirementMapper;
import com.demo.pojo.DietRequirement;
import com.demo.service.DietRequirementService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 膳食需求表服务实现类
 */
@Service
public class DietRequirementServiceImpl extends ServiceImpl<DietRequirementMapper, DietRequirement> implements DietRequirementService {

    /**
     * 获取膳食需求列表（支持分页、名称和膳食类型筛选）
     * @param name 姓名
     * @param dietType 膳食类型
     * @param page 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public Page<DietRequirement> getDietList(String name, String dietType, Integer page, Integer pageSize) {
        Page<DietRequirement> dietPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<DietRequirement> wrapper = new LambdaQueryWrapper<>();
        
        // 根据姓名模糊查询
        if (name != null && !name.isEmpty()) {
            wrapper.like(DietRequirement::getResidentName, name);
        }
        
        // 根据膳食类型精确查询
        if (dietType != null && !dietType.isEmpty()) {
            wrapper.eq(DietRequirement::getDietType, dietType);
        }
        
        // 按id升序排序
        wrapper.orderByAsc(DietRequirement::getId);
        
        return this.page(dietPage, wrapper);
    }
    
    /**
     * 获取所有膳食需求列表
     * @return 膳食需求列表
     */
    @Override
    public List<DietRequirement> getAll() {
        LambdaQueryWrapper<DietRequirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(DietRequirement::getId);
        return this.list(wrapper);
    }
}