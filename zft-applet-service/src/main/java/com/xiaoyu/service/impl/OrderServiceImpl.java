package com.xiaoyu.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.common.constant.VmSystemConstant;
import com.xiaoyu.common.exception.LogicException;
import com.xiaoyu.domain.*;
import com.xiaoyu.domain.dto.PayDto;
import com.xiaoyu.domain.vo.SkuVo;
import com.xiaoyu.enums.PayType;
import com.xiaoyu.mapper.OrderMapper;
import com.xiaoyu.mapper.ChannelMapper;
import com.xiaoyu.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final SkuService skuService;
    private final VendingMachineService vendingMachineService;
    private final NodeService nodeService;
    private final RegionService regionService;
    private final ChannelMapper channelMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(PayDto dto) {
        // 1.参数校验
        if (dto == null || dto.getInnerCode() == null || dto.getSkuId() == null || dto.getPayType() == null) {
            throw new LogicException("参数错误");
        }

        // 2.构建订单对象填充需要的参数
        Order order = new Order();
        String innerCode = dto.getInnerCode();
        VendingMachine vm = vendingMachineService.getOne(new LambdaQueryWrapper<VendingMachine>().eq(VendingMachine::getInnerCode, innerCode));
        if (vm == null) {
            throw new LogicException("售货机不存在");
        }
        // addr字段 应该是根据innerCode查询设备表 获取里面的nodeId 在根据nodeId去查询node表 获取nodeName
        // nodeName字段根据 nodeId查询nodeService去获取
        Node node = nodeService.getById(vm.getNodeId());
        Optional.ofNullable(node).ifPresent(n -> {
            order.setNodeName(n.getNodeName()); // 设置点位名称
            order.setAddr(n.getNodeName()); // 设置售货机地址
            order.setBusinessType(n.getBusinessType()); // 售货机所属商圈
            order.setPartnerId(n.getPartnerId()); // 售货机所属商户
            order.setRegionId(n.getRegionId()); // 售货机所属区域Id
        });
        // regionId 应该根据售货机编号查询设备信息  得到 regionId
        // regionName 根据regionID去查询regionService去获取
        if (node != null && node.getRegionId() != null) {
            Region region = regionService.getById(node.getRegionId());
            if (region != null) {
                order.setRegionName(region.getRegionName());
            }
        }
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setBill(0);

        // 3.支付方式 映射转换
        String payTypeStr;
        Integer payType = dto.getPayType();
        try {
            PayType payTypeEnum = PayType.getByCode(payType);
            payTypeStr = payTypeEnum.getValue();
        } catch (IllegalArgumentException e) {
            throw new LogicException("支付方式错误");
        }
        order.setPayType(payTypeStr);

        Long skuId = dto.getSkuId();
        Sku sku = skuService.getById(skuId);
        if (sku == null) {
            throw new LogicException("商品不存在");
        }
        List<SkuVo> list = skuService.findSkuByInnerCode(innerCode);
        SkuVo target = null;
        for (SkuVo vo : list) {
            if (vo.getSkuId() == skuId) {
                target = vo;
                break;
            }
        }
        if (target == null) {
            throw new LogicException("该售货机无此商品");
        }
        if (target.getCapacity() <= 0) {
            throw new LogicException("库存不足");
        }

        // 选择一个可用货道
        Channel availableChannel = channelMapper.selectAvailableChannel(innerCode, skuId);
        if (availableChannel == null) {
            throw new LogicException("库存不足");
        }

        int realPrice = target.getRealPrice() > 0 ? target.getRealPrice() : target.getPrice();
        order.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        order.setInnerCode(innerCode);
        order.setSkuId(skuId);
        order.setSkuName(sku.getSkuName());
        order.setClassId(sku.getClassId());
        order.setStatus(VmSystemConstant.ORDER_STATUS_PAYED);
        order.setPayStatus(VmSystemConstant.PAY_STATUS_PAYED);
        order.setPrice(realPrice);
        order.setAmount(realPrice);
        order.setOpenId(dto.getOpenId());
        order.setChannelCode(availableChannel.getChannelCode());
        order.setNodeId(vm.getNodeId());

        try {
            this.save(order);
            // 如果保存成功 扣除对应售货机,对应货道的商品数量
            int updated = channelMapper.decrementCapacityById(availableChannel.getId());
            if (updated <= 0) {
                throw new LogicException("扣减库存失败");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return "success";
    }
}

