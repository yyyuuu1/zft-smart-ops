package com.xiaoyu.controller;

import cn.elegent.pay.dto.PayResponse;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.xiaoyu.domain.dto.PayDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    // 支付
    @PostMapping("/requestPay/{tradeType}/{platform}")
    public PayResponse requestPay(@RequestBody PayDto payDto, @PathVariable("tradeType") String tradeType, @PathVariable("platform") String platform) {
        AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", "app_id", "private_key", "json", "utf-8", "alipay_public_key", "RSA2");
        return null;
    }

    public void createOrder() {
    }
}
