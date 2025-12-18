package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.VendingMachine;
import com.xiaoyu.manage.domain.vo.VendingMachineVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 设备管理Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
@Mapper
public interface VendingMachineMapper {

    /**
     * 查询设备管理
     *
     * @param id 设备管理主键
     * @return 设备管理
     */
    VendingMachineVo selectVendingMachineById(Long id);

    /**
     * 查询设备管理列表
     *
     * @param vendingMachine 设备管理
     * @return 设备管理集合
     */
    List<VendingMachine> selectVendingMachineList(VendingMachine vendingMachine);

    /**
     * 新增设备管理
     *
     * @param vendingMachine 设备管理
     * @return 结果
     */
    int insertVendingMachine(VendingMachine vendingMachine);

    /**
     * 修改设备管理
     *
     * @param vendingMachine 设备管理
     * @return 结果
     */
    int updateVendingMachine(VendingMachine vendingMachine);

    /**
     * 删除设备管理
     *
     * @param id 设备管理主键
     * @return 结果
     */
    int deleteVendingMachineById(Long id);

    /**
     * 批量删除设备管理
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteVendingMachineByIds(Long[] ids);

    /**
     * 查询设备管理列表
     *
     * @param vendingMachine 设备管理
     * @return 设备管理集合
     */
    List<VendingMachineVo> selectVendingMachineVoList(VendingMachine vendingMachine);

    /**
     * 根据售货机编码查询售货机信息
     *
     * @param innerCode 售货机编码
     * @return 售货机信息
     */
    VendingMachineVo selectVendingMachineByInnerCode(String innerCode);
}
