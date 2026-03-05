package com.xiaoyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyu.domain.Emp;
import com.xiaoyu.domain.dto.EmpDto;
import com.xiaoyu.domain.vo.EmpVo;

import java.io.IOException;
import java.util.List;


public interface EmpService extends IService<Emp> {
    /**
     * 查询员工列表
     *
     * @param empDto 查询参数
     * @return 员工列表
     */
    List<EmpVo> getEmpVoList(EmpDto empDto);


    /**
     * 根据用户名查询员工信息
     *
     * @param userName 用户名
     * @return 员工信息
     */
    EmpVo getEmpVoByUserName(String userName);


}
