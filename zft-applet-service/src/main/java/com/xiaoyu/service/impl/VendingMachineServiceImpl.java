package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.domain.VendingMachine;
import com.xiaoyu.mapper.VendingMachineMapper;
import com.xiaoyu.service.VendingMachineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VendingMachineServiceImpl extends ServiceImpl<VendingMachineMapper, VendingMachine> implements VendingMachineService {

    /**
     * 根据innerCode查询售货机
     *
     * @param innerCode 设备编号
     * @return 售货机
     */
    @Override
    public VendingMachine getVendingMachineByInnerCode(String innerCode) {
        return this.lambdaQuery().eq(VendingMachine::getInnerCode, innerCode).one();
    }
}
