package com.xiaoyu.domain;

import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = "tb_node")
public class Node {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 点位名称
     */
    private String nodeName;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 商圈类型
     */
    private Long businessType;

    /**
     * 区域ID
     */
    private Long regionId;

    /**
     * 合作商ID
     */
    private Long partnerId;
}
