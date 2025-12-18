package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.Emp;
import com.xiaoyu.manage.domain.vo.EmpVo;

import java.util.List;

/**
 * 人员列表Service接口
 *
 * @author xiaoyu
 * @date 2025-08-08
 */
public interface IEmpService {

    /**
     * 查询人员列表
     *
     * @param id 人员列表主键
     * @return 人员列表
     */
    Emp selectEmpById(Long id);

    /**
     * 查询人员列表列表
     *
     * @param emp 人员列表
     * @return 人员列表集合
     */
    List<Emp> selectEmpList(Emp emp);

    /**
     * 新增人员列表
     *
     * @param emp 人员列表
     * @return 结果
     */
    int insertEmp(Emp emp);

    /**
     * 修改人员列表
     *
     * @param emp 人员列表
     * @return 结果
     */
    int updateEmp(Emp emp);

    /**
     * 批量删除人员列表
     *
     * @param ids 需要删除的人员列表主键集合
     * @return 结果
     */
    int deleteEmpByIds(Long[] ids);

    /**
     * 删除人员列表信息
     *
     * @param id 人员列表主键
     * @return 结果
     */
    int deleteEmpById(Long id);

    /**
     * 查询人员列表列表
     *
     * @param emp 人员列表
     * @return 人员列表集合
     */
    List<EmpVo> selectEmpVoList(Emp emp);

    /**
     * 根据售货机编号查询运营人员列表
     *
     * @param innerCode 售货机编号
     * @return 人员列表集合
     */
    List<EmpVo> businessList(String innerCode);

    /**
     * 根据售货机编号查询维修人员列表
     *
     * @param innerCode 售货机编号
     * @return 人员列表集合
     */
    List<EmpVo> operationList(String innerCode);

    /**
     * 查询当前区域下的人员列表
     *
     * @param regionId 区域id
     * @return 区域下的人员列表集合
     */
    List<Emp> selectEmpByRegionId(Long regionId);
}
