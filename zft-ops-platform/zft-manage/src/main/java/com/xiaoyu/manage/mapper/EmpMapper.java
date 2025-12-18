package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.Emp;
import com.xiaoyu.manage.domain.vo.EmpVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 人员列表Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-08
 */
@Mapper
public interface EmpMapper {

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
     * 删除人员列表
     *
     * @param id 人员列表主键
     * @return 结果
     */
    int deleteEmpById(Long id);

    /**
     * 批量删除人员列表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteEmpByIds(Long[] ids);

    /**
     * 查询人员列表列表
     *
     * @param emp 人员列表
     * @return 人员列表集合
     */
    List<EmpVo> selectEmpVoList(Emp emp);

    /**
     * 根据区域id查询人员列表
     *
     * @param regionId 区域id
     * @param status   状态
     * @param roleCode 角色编码
     * @return 人员列表
     */
    List<EmpVo> selectBusinessList(@Param("regionId") Long regionId, @Param("roleCode") String roleCode, @Param("status") Long status);

    /**
     * 根据区域id查询人员列表
     *
     * @param regionId 区域id
     * @return 人员列表
     */
    List<Emp> selectEmpByRegionId(Long regionId);
}
