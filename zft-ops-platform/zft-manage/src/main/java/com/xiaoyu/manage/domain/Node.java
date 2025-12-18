package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 点位管理对象 tb_node
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Node extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 点位名称
     */
    @Excel(name = "点位名称")
    private String nodeName;

    /**
     * 详细地址
     */
    @Excel(name = "详细地址")
    private String address;

    /**
     * 商圈类型
     */
    @Excel(name = "商圈类型")
    private Long businessType;

    /**
     * 区域ID
     */
    @Excel(name = "区域ID")
    private Long regionId;

    /**
     * 合作商ID
     */
    @Excel(name = "合作商ID")
    private Long partnerId;
}
