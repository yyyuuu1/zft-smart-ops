package com.xiaoyu.controller;

import cn.elegent.pay.dto.PayResponse;
import com.xiaoyu.domain.dto.PayDto;
import com.xiaoyu.domain.Order;
import com.xiaoyu.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // 支付
    @PostMapping("/requestPay/{tradeType}/{platform}")
    public PayResponse requestPay(@RequestBody PayDto payDto, @PathVariable("tradeType") String tradeType, @PathVariable("platform") String platform) {
        return null;
    }

    @PostMapping("/create")
    public Order createOrder(@RequestBody PayDto payDto) {
        return orderService.createDemoOrder(payDto);
    }
}
