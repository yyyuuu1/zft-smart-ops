package com.xiaoyu.manage.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合作商点位数top5视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PartnerNodeTopFiveVO {

    /**
     * 合作商名称
     */
    private String name;

    /**
     * 点位数量
     */
    private Integer nodeCount;
}
