package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.constant.ZftContants;
import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.common.utils.uuid.UUIDUtils;
import com.xiaoyu.manage.domain.Channel;
import com.xiaoyu.manage.domain.VendingMachine;
import com.xiaoyu.manage.domain.VmType;
import com.xiaoyu.manage.domain.vo.VendingMachineVo;
import com.xiaoyu.manage.mapper.ChannelMapper;
import com.xiaoyu.manage.mapper.VendingMachineMapper;
import com.xiaoyu.manage.mapper.VmTypeMapper;
import com.xiaoyu.manage.service.IVendingMachineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 设备管理Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
@Service
public class VendingMachineServiceImpl implements IVendingMachineService {

    @Autowired
    private VendingMachineMapper vendingMachineMapper;

    @Autowired
    private VmTypeMapper vmTypeMapper;

    @Autowired
    private ChannelMapper channelMapper;

    /**
     * 查询设备管理
     *
     * @param id 设备管理主键
     * @return 设备管理
     */
    @Override
    public VendingMachineVo selectVendingMachineById(Long id) {
        return vendingMachineMapper.selectVendingMachineById(id);
    }

    /**
     * 查询设备管理列表
     *
     * @param vendingMachine 设备管理
     * @return 设备管理
     */
    @Override
    public List<VendingMachine> selectVendingMachineList(VendingMachine vendingMachine) {
        return vendingMachineMapper.selectVendingMachineList(vendingMachine);
    }

    /**
     * 新增设备管理
     *
     * @param vendingMachine 设备管理
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int insertVendingMachine(VendingMachine vendingMachine) {
        // 1.新增设备
        // 1.1 设置售货机编号
        vendingMachine.setInnerCode(UUIDUtils.getUUID());

        // 1.2 查询售货机类型表,设置设备容量
        VmType vmType = vmTypeMapper.selectVmTypeById(vendingMachine.getVmTypeId());
        vendingMachine.setChannelMaxCapacity(vmType.getChannelMaxCapacity());

        // 1.3 设备状态
        vendingMachine.setVmStatus(ZftContants.VM_STATUS_NODEPLOY); // 0 未投放
        vendingMachine.setCreateTime(DateUtils.getNowDate());
        vendingMachine.setUpdateTime(DateUtils.getNowDate());

        // 1.4 保存设备信息
        int result = vendingMachineMapper.insertVendingMachine(vendingMachine);

        // 2.新增货道
        // 2.1 声明一个存储货道的集合
        List<Channel> channelList = new ArrayList<>();
        // 2.2 双层for循环
        for (int i = 1; i <= vmType.getVmRow(); i++) {
            for (int j = 1; j <= vmType.getVmCol(); j++) {
                // 2.3 创建货道对象
                Channel channel = new Channel();
                channel.setChannelCode(i + "-" + j);
                channel.setVmId(vendingMachine.getId());
                channel.setInnerCode(vendingMachine.getInnerCode());
                channel.setMaxCapacity(vendingMachine.getChannelMaxCapacity());
                channel.setCreateTime(DateUtils.getNowDate());
                channel.setUpdateTime(DateUtils.getNowDate());
                channelList.add(channel);
            }
        }
        // 2.4 批量新增
        channelMapper.insertBatchChannel(channelList);

        return result;
    }

    /**
     * 修改设备管理
     *
     * @param vendingMachine 设备管理
     * @return 结果
     */
    @Override
    public int updateVendingMachine(VendingMachine vendingMachine) {
        vendingMachine.setUpdateTime(DateUtils.getNowDate());
        return vendingMachineMapper.updateVendingMachine(vendingMachine);
    }

    /**
     * 批量删除设备管理
     *
     * @param ids 需要删除的设备管理主键
     * @return 结果
     */
    @Override
    public int deleteVendingMachineByIds(Long[] ids) {
        return vendingMachineMapper.deleteVendingMachineByIds(ids);
    }

    /**
     * 删除设备管理信息
     *
     * @param id 设备管理主键
     * @return 结果
     */
    @Override
    public int deleteVendingMachineById(Long id) {
        return vendingMachineMapper.deleteVendingMachineById(id);
    }

    /**
     * 查询设备管理列表
     *
     * @param vendingMachine 设备管理
     * @return 设备管理集合
     */
    @Override
    public List<VendingMachineVo> selectVendingMachineVoList(VendingMachine vendingMachine) {
        return vendingMachineMapper.selectVendingMachineVoList(vendingMachine);
    }

    /**
     * 根据售货机编号查询售货机信息
     *
     * @param innerCode 售货机编号
     * @return 售货机信息
     */
    @Override
    public VendingMachine selectVendingMachineByInnerCode(String innerCode) {
        return vendingMachineMapper.selectVendingMachineByInnerCode(innerCode);
    }
}
