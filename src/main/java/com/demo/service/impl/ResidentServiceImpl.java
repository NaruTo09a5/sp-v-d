package com.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.mapper.ResidentMapper;
import com.demo.pojo.Resident;
import com.demo.service.ResidentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 入住登记表服务实现类
 */
@Service
public class ResidentServiceImpl extends ServiceImpl<ResidentMapper, Resident> implements ResidentService {

    /**
     * 获取入住登记列表（支持分页、姓名和身份证号搜索）
     * @param name 姓名
     * @param idCard 身份证号
     * @param page 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public Page<Resident> getResidentList(String name, String idCard, Integer page, Integer pageSize) {
        Page<Resident> residentPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        
        // 根据姓名模糊查询
        if (name != null && !name.isEmpty()) {
            wrapper.like(Resident::getName, name);
        }
        
        // 根据身份证号模糊查询
        if (idCard != null && !idCard.isEmpty()) {
            wrapper.like(Resident::getIdCard, idCard);
        }
        
        // 按id升序排序
        wrapper.orderByAsc(Resident::getId);
        
        return this.page(residentPage, wrapper);
    }
    
    /**
     * 获取所有入住登记列表
     * @return 入住登记列表
     */
    @Override
    public List<Resident> getAll() {
        LambdaQueryWrapper<Resident> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Resident::getId);
        return this.list(wrapper);
    }
}