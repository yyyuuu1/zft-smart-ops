package com.xiaoyu.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.domain.Emp;
import com.xiaoyu.domain.dto.EmpDto;
import com.xiaoyu.domain.vo.EmpVo;
import com.xiaoyu.mapper.EmpMapper;
import com.xiaoyu.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpServiceImpl extends ServiceImpl<EmpMapper, Emp> implements EmpService {

    @Autowired
    private EmpMapper empMapper;

    /**
     * 查询员工列表
     *
     * @param empDto 查询参数
     * @return 员工列表
     */
    @Override
    public List<EmpVo> getEmpVoList(EmpDto empDto) {
        return empMapper.selectEmpVoList(empDto);
    }

    @Override
    public EmpVo getEmpVoByUserName(String userName) {
        return empMapper.selectEmpVoByUserName(userName);
    }
}
