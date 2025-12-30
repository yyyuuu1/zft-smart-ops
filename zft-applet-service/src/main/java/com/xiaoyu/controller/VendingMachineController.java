package com.xiaoyu.controller;

import com.xiaoyu.domain.VendingMachine;
import com.xiaoyu.domain.vo.SkuVo;
import com.xiaoyu.service.SkuService;
import com.xiaoyu.service.VendingMachineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/vm")
@RequiredArgsConstructor
public class VendingMachineController {

    private final SkuService skuService;

    private final VendingMachineService vendingMachineService;

    /**
     * 获取售货机商品列表
     *
     * @param innerCode 设备编号
     * @return 商品列表
     */
    @GetMapping("/skuList/{innerCode}")
    public List<SkuVo> getSkuListByInnerCode(@PathVariable String innerCode) {
        return skuService.findSkuByInnerCode(innerCode);
    }

    /**
     * 获取所有售货机的innerCode
     */
    @GetMapping("/list")
    public List<String> getAllInnerCode() {
        return vendingMachineService.list().stream().map(VendingMachine::getInnerCode).collect(Collectors.toList());
    }
}
