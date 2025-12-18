package com.xiaoyu.manage.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotTop10 {

    /**
     * 商品ID
     */
    private Long skuId;

    /**
     * 商品数量
     */
    private Long count;
}
