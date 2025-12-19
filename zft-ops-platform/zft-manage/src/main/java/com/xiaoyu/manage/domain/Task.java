package com.xiaoyu.manage.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单对象 tb_task
 *
 * @author xiaoyu
 * @date 2025-08-14
 */
@Data
public class Task extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 工单ID
     */
    private Long taskId;

    /**
     * 工单编号
     */
    @Excel(name = "工单编号")
    private String taskCode;

    /**
     * 工单状态
     */
    @Excel(name = "工单状态")
    private Long taskStatus;

    /**
     * 创建类型 0：自动 1：手动
     */
    @Excel(name = "创建类型 0：自动 1：手动")
    private Long createType;

    /**
     * 售货机编码
     */
    @Excel(name = "售货机编码")
    private String innerCode;

    /**
     * 执行人id
     */
    @Excel(name = "执行人id")
    private Long userId;

    /**
     * 执行人名称
     */
    @Excel(name = "执行人名称")
    private String userName;

    /**
     * 所属区域Id
     */
    @Excel(name = "所属区域Id")
    private Long regionId;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String desc;

    /**
     * 工单类型id
     */
    @Excel(name = "工单类型id")
    private Long productTypeId;

    /**
     * 指派人Id
     */
    @Excel(name = "指派人Id")
    private Long assignorId;

    /**
     * 地址
     */
    @Excel(name = "地址")
    private String addr;


    /**
     * 工单执行状态
     */
    private Integer execStatus;

    /**
     * 工单执行完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;
}
