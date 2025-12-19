package com.xiaoyu.manage.service.impl;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.xiaoyu.common.constant.ZftContants;
import com.xiaoyu.manage.domain.*;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.*;
import com.xiaoyu.manage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ITaskService taskService;

    @Autowired
    private IOrderService orderService;

    @Autowired
    private ISkuService skuService;

    @Autowired
    private INodeService nodeService;

    @Autowired
    private IPartnerService partnerService;

    @Autowired
    private IVendingMachineService vendingMachineService;

    @Autowired
    private IRegionService regionService;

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

    /**
     * 获取商品前10名热榜
     *
     * @param dashboardDto 筛选参数
     * @return 商品热榜
     */
    @Override
    public List<HotProductRankingsVO> getHotProductRankings(DashboardDto dashboardDto) {
        // 1.查询所有的订单信息
        List<HotTop10> hotTop10List = orderService.selectTop10HotProduct(dashboardDto);

        // 2.将查询结果转换成视图对象
        return hotTop10List.stream().map(hot -> {
            Sku sku = skuService.selectSkuBySkuId(hot.getSkuId());
            return HotProductRankingsVO.builder()
                    .skuName(sku.getSkuName())
                    .count(hot.getCount())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 获取合作伙伴节点排名前五和对应的点位数量
     *
     * @return 合作商点位数top5视图对象
     */
    @Override
    public List<PartnerNodeTopFiveVO> getPartnerNodeTopFive() {
        List<Node> nodes = nodeService.selectNodeList(new Node());
        return nodes.stream().collect(Collectors.groupingBy(Node::getPartnerId, Collectors.counting())) // 按合作商ID分组并统计点位数
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed()) // 按点位数降序排序
                .limit(5)  // 取前5
                .map(entry -> {
                    // map的键就是 合作商id 值就是点位数量
                    Partner partner = partnerService.selectPartnerById(entry.getKey());
                    return PartnerNodeTopFiveVO.builder()
                            .name(partner.getPartnerName())
                            .nodeCount(Math.toIntExact(entry.getValue()))
                            .build();
                }).collect(Collectors.toList());
    }

    /**
     * 获取异常设备
     *
     * @return 异常设备集合
     */
    @Override
    public List<FaultyEquipmentVO> getFaultyEquipment() {
        // 查询所有的售货机 这里我们认为 只要不是运营中的设备就是异常设备
        List<VendingMachineVo> vendingMachineVoList = vendingMachineService.selectVendingMachineVoList(new VendingMachine());
        return vendingMachineVoList.stream()
                .filter(vm -> !vm.getVmStatus().equals(ZftContants.VM_STATUS_RUNNING)) // 过滤掉运行中的售货机
                .map(vo -> FaultyEquipmentVO.builder() // 将数据映射为异常设备视图对象返回
                        .address(vo.getAddr())
                        .innerCode(vo.getInnerCode())
                        .faultTime(vo.getLastSupplyTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()).build())
                .collect(Collectors.toList());
    }

    /**
     * 获取销售额趋势
     *
     * @param dashboardDto 筛选参数
     * @return 销售额趋势视图对象
     */
    @Override
    public List<SalesAmountTrendVO> getSalesAmountTrend(DashboardDto dashboardDto) {
        return orderService.selectSalesAmountTrend(dashboardDto);
    }

    /**
     * 获取销售额分布
     *
     * @param dashboardDto 筛选参数
     * @return 销售额分布视图对象
     */
    @Override
    public List<SalesAmountByRegionVO> getSalesAmountByRegion(DashboardDto dashboardDto) {
        return orderService.selectSalesAmountByRegion(dashboardDto);
    }
}
