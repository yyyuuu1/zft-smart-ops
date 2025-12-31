package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.domain.Policy;
import com.xiaoyu.domain.Sku;
import com.xiaoyu.domain.VendingMachine;
import com.xiaoyu.domain.vo.SkuVo;
import com.xiaoyu.mapper.SkuMapper;
import com.xiaoyu.service.PolicyService;
import com.xiaoyu.service.SkuService;
import com.xiaoyu.service.VendingMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl extends ServiceImpl<SkuMapper, Sku> implements SkuService {

    private final PolicyService policyService;
    private final VendingMachineService vendingMachineService;

    @Override
    public List<SkuVo> findSkuByInnerCode(String innerCode) {
        // 查询商品列表
        List<SkuVo> skuVOList = baseMapper.findSkuByInnerCode(innerCode);
        // 查询设备
        VendingMachine vm = vendingMachineService.getVendingMachineByInnerCode(innerCode);
        // 查询该售货机的策略
        Policy policy = policyService.getById(vm.getPolicyId());
        int discount = 100; // 折扣率
        if (policy != null) {
            discount = policy.getDiscount();
        }
        // 循环,得到真实价格
        for (SkuVo skuVO : skuVOList) {
            skuVO.setRealPrice(skuVO.getPrice() * discount / 100); // 真实价格
            if (skuVO.getRealPrice() < skuVO.getPrice()) {
                skuVO.setDiscount(true);
            } else {
                skuVO.setDiscount(false);
            }
        }
        return skuVOList;
    }
}
