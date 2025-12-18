package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.SalesStatisticsVO;
import com.xiaoyu.manage.domain.vo.WorkOrderStatisticsVO;

public interface DashboardService {

    /**
     * 获取工单统计信息
     *
     * @param dashboardDto 查询参数
     * @return 统计信息
     */
    WorkOrderStatisticsVO getWorkOrderStatistics(DashboardDto dashboardDto);

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 统计参数
     * @return 统计信息
     */
    SalesStatisticsVO getSalesStatistics(DashboardDto dashboardDto);
}
