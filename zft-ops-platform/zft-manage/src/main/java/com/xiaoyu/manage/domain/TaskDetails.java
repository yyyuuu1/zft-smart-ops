package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 工单详情对象 tb_task_details
 *
 * @author xiaoyu
 * @date 2025-08-14
 */
@Data
public class TaskDetails extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    private Long detailsId;

    /**
     * 工单Id
     */
    @Excel(name = "工单Id")
    private Long taskId;

    /**
     * 货道编号
     */
    @Excel(name = "货道编号")
    private String channelCode;

    /**
     * 补货期望容量
     */
    @Excel(name = "补货期望容量")
    private Long expectCapacity;

    /**
     * 商品Id
     */
    @Excel(name = "商品Id")
    private Long skuId;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String skuName;

    /**
     * $column.columnComment
     */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String skuImage;
}
