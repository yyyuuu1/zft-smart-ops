package com.xiaoyu.manage.service.impl;

import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.SalesStatisticsVO;
import com.xiaoyu.manage.domain.vo.WorkOrderStatisticsVO;
import com.xiaoyu.manage.service.DashboardService;
import com.xiaoyu.manage.service.IOrderService;
import com.xiaoyu.manage.service.ITaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ITaskService taskService;

    @Autowired
    private IOrderService orderService;

    /**
     * 获取工单统计信息
     *
     * @param dashboardDto 查询参数
     * @return 统计信息
     */
    @Override
    public WorkOrderStatisticsVO getWorkOrderStatistics(DashboardDto dashboardDto) {
        // 1.获取工单总数
        WorkOrderStatisticsVO workOrderStatisticsVO = taskService.selectWorkOrderCount(dashboardDto);

        // 如果查询的返回值为null则设置为默认值0
        workOrderStatisticsVO.setWorkOrderCount(Optional.ofNullable(workOrderStatisticsVO.getWorkOrderCount()).orElse(0L));
        workOrderStatisticsVO.setCompleteWorkOrderCount(Optional.ofNullable(workOrderStatisticsVO.getCompleteWorkOrderCount()).orElse(0L));
        workOrderStatisticsVO.setDoingWorkOrderCount(Optional.ofNullable(workOrderStatisticsVO.getDoingWorkOrderCount()).orElse(0L));
        workOrderStatisticsVO.setCancelWorkOrderCount(Optional.ofNullable(workOrderStatisticsVO.getCancelWorkOrderCount()).orElse(0L));

        return workOrderStatisticsVO;
    }

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 筛选参数
     * @return 统计信息
     */
    @Override
    public SalesStatisticsVO getSalesStatistics(DashboardDto dashboardDto) {
        // 1.查询订单数
        Long orderCount = orderService.statisticsOrder(dashboardDto);
        // 2.查询销售金额
        BigDecimal salesMoney = orderService.statisticsSalesAmount(dashboardDto);
        // 3.构建视图对象返回
        return SalesStatisticsVO.builder()
                .orderCount(orderCount)
                .salesMoney(salesMoney)
                .build();
    }
}
