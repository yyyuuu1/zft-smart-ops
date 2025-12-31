package com.xiaoyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyu.domain.Sku;
import com.xiaoyu.domain.vo.SkuVo;

import java.util.List;

public interface SkuService extends IService<Sku> {

    /**
     * 根据售货机查询商品
     *
     * @param innerCode 设备编号
     * @return 商品列表
     */
    List<SkuVo> findSkuByInnerCode(String innerCode);
}
