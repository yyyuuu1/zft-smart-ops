package com.xiaoyu.manage.domain.vo;

import com.xiaoyu.manage.domain.Channel;
import com.xiaoyu.manage.domain.Sku;
import lombok.Data;

@Data
public class ChannelVo extends Channel {

    /**
     * 商品信息
     */
    private Sku sku;
}
