package com.xiaoyu.manage.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 销售额分布视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SalesAmountByRegionVO {
    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 销售额
     */
    private BigDecimal amount;
}
