package com.xiaoyu.manage.controller;

import com.xiaoyu.common.core.domain.AjaxResult;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.xiaoyu.common.core.domain.AjaxResult.success;

@RestController
@RequestMapping("/manage/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取工单统计信息
     *
     * @param dashboardDto 查询参数
     * @return 统计信息
     */
    @PostMapping("/getWorkOrderStatistics")
    public AjaxResult getWorkOrderStatistics(@RequestBody DashboardDto dashboardDto) {
        return success(dashboardService.getWorkOrderStatistics(dashboardDto));
    }

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 统计参数
     * @return 统计信息
     */
    @PostMapping("/getSalesStatistics")
    public AjaxResult getSalesStatistics(@RequestBody DashboardDto dashboardDto) {
        return success(dashboardService.getSalesStatistics(dashboardDto));
    }

    /**
     * 获取商品热榜
     *
     * @param dashboardDto 统计参数
     * @return 商品热榜
     */
    @PostMapping("/getHotProductRankings")
    public AjaxResult getHotProductRankings(@RequestBody DashboardDto dashboardDto) {
        return success(dashboardService.getHotProductRankings(dashboardDto));
    }

    /**
     * 获取合作伙伴节点排名前五和对应的点位数量
     *
     * @return 合作商点位数top5视图对象
     */
    @PostMapping("/getPartnerNodeTopFive")
    public AjaxResult getPartnerNodeTopFive() {
        return success(dashboardService.getPartnerNodeTopFive());
    }

    /**
     * 获取异常设备
     *
     * @return 异常设备
     */
    @PostMapping("/getFaultyEquipment")
    public AjaxResult getFaultyEquipment() {
        return success(dashboardService.getFaultyEquipment());
    }

    /**
     * 获取销售额趋势
     *
     * @param dashboardDto 筛选参数
     * @return 销售额趋势视图对象
     */
    @PostMapping("/getSalesAmountTrend")
    public AjaxResult getSalesAmountTrend(@RequestBody DashboardDto dashboardDto) {
        return success(dashboardService.getSalesAmountTrend(dashboardDto));
    }

    /**
     * 获取销售额分布
     *
     * @param dashboardDto 筛选参数
     * @return 销售额分布视图对象
     */
    @PostMapping("/getSalesAmountByRegion")
    public AjaxResult getSalesAmountByRegion(@RequestBody DashboardDto dashboardDto) {
        return success(dashboardService.getSalesAmountByRegion(dashboardDto));
    }
}
