package com.xiaoyu.manage.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 销售统计视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SalesStatisticsVO {

    /**
     * 订单数量
     */
    private Long orderCount;

    /**
     * 销售金额
     */
    private BigDecimal salesMoney;
}
