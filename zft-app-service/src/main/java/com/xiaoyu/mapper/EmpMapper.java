package com.xiaoyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyu.domain.Emp;
import com.xiaoyu.domain.dto.EmpDto;
import com.xiaoyu.domain.vo.EmpVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EmpMapper extends BaseMapper<Emp> {

    /**
     * 查询员工列表
     *
     * @param empDto 查询参数
     * @return 员工列表
     */
    List<EmpVo> selectEmpVoList(@Param("empDto") EmpDto empDto);

    /**
     * 根据用户名查询员工信息
     * @param userName 用户名
     * @return 员工信息
     */
    EmpVo selectEmpVoByUserName(@Param("userName") String userName);
}
