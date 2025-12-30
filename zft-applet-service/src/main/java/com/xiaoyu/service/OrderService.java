package com.xiaoyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyu.domain.Order;
import com.xiaoyu.domain.dto.PayDto;

public interface OrderService extends IService<Order> {
    Order createDemoOrder(PayDto dto);
}

