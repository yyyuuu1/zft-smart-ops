package com.xiaoyu.manage.domain.vo;

import lombok.Data;

@Data
public class RegionVo {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 点位数量
     */
    private Integer nodeCount;
}
