package com.xiaoyu.manage.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 工单统计视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderStatisticsVO {

    /**
     * 工单总数
     */
    private Long workOrderCount;

    /**
     * 完成工单数
     */
    private Long completeWorkOrderCount;

    /**
     * 进行工单数
     */
    private Long doingWorkOrderCount;

    /**
     * 取消工单数
     */
    private Long cancelWorkOrderCount;
}
