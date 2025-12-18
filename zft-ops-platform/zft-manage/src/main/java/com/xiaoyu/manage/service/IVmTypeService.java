package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.VmType;

import java.util.List;

/**
 * 设备类型管理Service接口
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
public interface IVmTypeService {
    /**
     * 查询设备类型管理
     *
     * @param id 设备类型管理主键
     * @return 设备类型管理
     */
    VmType selectVmTypeById(Long id);

    /**
     * 查询设备类型管理列表
     *
     * @param vmType 设备类型管理
     * @return 设备类型管理集合
     */
    List<VmType> selectVmTypeList(VmType vmType);

    /**
     * 新增设备类型管理
     *
     * @param vmType 设备类型管理
     * @return 结果
     */
    int insertVmType(VmType vmType);

    /**
     * 修改设备类型管理
     *
     * @param vmType 设备类型管理
     * @return 结果
     */
    int updateVmType(VmType vmType);

    /**
     * 批量删除设备类型管理
     *
     * @param ids 需要删除的设备类型管理主键集合
     * @return 结果
     */
    int deleteVmTypeByIds(Long[] ids);

    /**
     * 删除设备类型管理信息
     *
     * @param id 设备类型管理主键
     * @return 结果
     */
    int deleteVmTypeById(Long id);
}
