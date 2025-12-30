package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.common.constant.VmSystemConstant;
import com.xiaoyu.common.exception.LogicException;
import com.xiaoyu.domain.Order;
import com.xiaoyu.domain.Sku;
import com.xiaoyu.domain.VendingMachine;
import com.xiaoyu.domain.dto.PayDto;
import com.xiaoyu.domain.vo.SkuVo;
import com.xiaoyu.mapper.OrderMapper;
import com.xiaoyu.service.OrderService;
import com.xiaoyu.service.SkuService;
import com.xiaoyu.service.VendingMachineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final SkuService skuService;
    private final VendingMachineService vendingMachineService;

    @Override
    public Order createDemoOrder(PayDto dto) {
        // todo 补全参数前端应该提交过来当前的售货机编号,根据售货机编号可以查询到对应的位置
        // Order中
        // addr字段 应该是根据innerCode查询设备表 获取里面的nodeId 在根据nodeId去查询node表 获取nodeName
        // status字段 0表示待支付 1表示支付完成 2表示出货成功 3 表示出货失败 4表示已取消 todo 后续考虑下情况 在当前的测试环境下,已经只会存在待支付和支付完成
        // bill字段 表示合作商金额 这里都先给默认值0
        // payType字段表示 支付方式  1支付宝 2微信  这里新增一种支付方式 3余额支付 注意 1存入数据库的内容是alipay 2存入数据库的内容是wxpay todo 临时这样命名 3存入数据库的内容是pay
        // payStatus字段表示 支付状态 0未支付 1支付完成 2退款中 3退款完成
        // nodeName字段根据 nodeId查询nodeService去获取
        // regionId 应该根据售货机编号查询设备信息  得到 regionId
        // regionName 根据regionID去查询regionService去获取
        if (dto == null || dto.getInnerCode() == null || dto.getSkuId() == null) {
            throw new LogicException("参数错误");
        }
        String innerCode = dto.getInnerCode();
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
        int realPrice = target.getRealPrice() > 0 ? target.getRealPrice() : target.getPrice();
        VendingMachine vm = vendingMachineService.getVendingMachineByInnerCode(innerCode);
        Order order = new Order();
        order.setOrderNo(genOrderNo());
        order.setInnerCode(innerCode);
        order.setSkuId(skuId);
        order.setSkuName(sku.getSkuName());
        order.setClassId(sku.getClassId());
        order.setStatus(VmSystemConstant.ORDER_STATUS_CREATE);
        order.setPayStatus(VmSystemConstant.PAY_STATUS_NOPAY);
        order.setPrice(realPrice);
        order.setAmount(realPrice);
        order.setPayType("2");
        order.setOpenId(dto.getOpenId());
        order.setChannelCode("A1");
        if (vm != null) {
            order.setNodeId(vm.getNodeId());
        }
        this.save(order);
        return order;
    }

    private String genOrderNo() {
        long ts = System.currentTimeMillis();
        int r = new Random().nextInt(900) + 100;
        return "OD" + ts + r;
    }
}

