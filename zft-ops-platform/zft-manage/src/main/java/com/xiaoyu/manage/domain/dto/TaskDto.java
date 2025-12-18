package com.xiaoyu.manage.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class TaskDto {

    /**
     * 创建类型
     */
    private Long createType;

    /**
     * 设备编号
     */
    private String innerCode;

    /**
     * 任务执行人Id
     */
    private Long userId;

    /**
     * 任务创建人Id
     */
    private Long assignorId;

    /**
     * 工单类型
     */
    private Long productTypeId;

    /**
     * 描述信息
     */
    private String desc;

    /**
     * 工单详情(只有补货工单才会涉及)
     */
    private List<TaskDetailsDto> details;
}
