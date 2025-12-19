package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.*;

import java.util.List;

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

    /**
     * 获取商品热榜
     *
     * @param dashboardDto 查询参数
     * @return 商品热榜
     */
    List<HotProductRankingsVO> getHotProductRankings(DashboardDto dashboardDto);

    /**
     * 获取合作伙伴节点排名前五和对应的点位数量
     *
     * @return 合作商点位数top5视图对象
     */
    List<PartnerNodeTopFiveVO> getPartnerNodeTopFive();

    /**
     * 获取异常设备
     *
     * @return 异常设备集合
     */
    List<FaultyEquipmentVO> getFaultyEquipment();

    /**
     * 获取销售额趋势
     *
     * @param dashboardDto 筛选参数
     * @return 销售额趋势视图对象
     */
    List<SalesAmountTrendVO> getSalesAmountTrend(DashboardDto dashboardDto);

    /**
     * 获取销售额分布
     *
     * @param dashboardDto 筛选参数
     * @return 销售额分布视图对象
     */
    List<SalesAmountByRegionVO> getSalesAmountByRegion(DashboardDto dashboardDto);
}
