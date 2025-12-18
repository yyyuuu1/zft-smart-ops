package com.xiaoyu.manage.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品热榜视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HotProductRankingsVO {

    /**
     * 商品名称
     */
    private String skuName;

    /**
     * 销量
     */
    private Long count;
}
