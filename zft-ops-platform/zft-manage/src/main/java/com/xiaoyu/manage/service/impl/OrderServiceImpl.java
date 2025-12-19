package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.manage.domain.HotTop10;
import com.xiaoyu.manage.domain.Order;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.mapper.OrderMapper;
import com.xiaoyu.manage.service.IOrderService;
import com.xiaoyu.manage.domain.vo.SalesAmountByRegionVO;
import com.xiaoyu.manage.domain.vo.SalesAmountTrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单管理Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-17
 */
@Service
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 查询订单管理
     *
     * @param id 订单管理主键
     * @return 订单管理
     */
    @Override
    public Order selectOrderById(Long id) {
        return orderMapper.selectOrderById(id);
    }

    /**
     * 查询订单管理列表
     *
     * @param order 订单管理
     * @return 订单管理
     */
    @Override
    public List<Order> selectOrderList(Order order) {
        return orderMapper.selectOrderList(order);
    }

    /**
     * 新增订单管理
     *
     * @param order 订单管理
     * @return 结果
     */
    @Override
    public int insertOrder(Order order) {
        order.setCreateTime(DateUtils.getNowDate());
        return orderMapper.insertOrder(order);
    }

    /**
     * 修改订单管理
     *
     * @param order 订单管理
     * @return 结果
     */
    @Override
    public int updateOrder(Order order) {
        order.setUpdateTime(DateUtils.getNowDate());
        return orderMapper.updateOrder(order);
    }

    /**
     * 批量删除订单管理
     *
     * @param ids 需要删除的订单管理主键
     * @return 结果
     */
    @Override
    public int deleteOrderByIds(Long[] ids) {
        return orderMapper.deleteOrderByIds(ids);
    }

    /**
     * 删除订单管理信息
     *
     * @param id 订单管理主键
     * @return 结果
     */
    @Override
    public int deleteOrderById(Long id) {
        return orderMapper.deleteOrderById(id);
    }

    /**
     * 查询订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    @Override
    public Order getOrderDetailInfo(String orderNo) {
        return orderMapper.getOrderDetailInfo(orderNo);
    }

    /**
     * 获取工单统计信息
     *
     * @param dashboardDto 筛选参数
     * @return 统计信息
     */
    @Override
    public Long statisticsOrder(DashboardDto dashboardDto) {
        return orderMapper.statisticsOrder(dashboardDto);
    }

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 筛选参数
     * @return 统计信息
     */
    @Override
    public BigDecimal statisticsSalesAmount(DashboardDto dashboardDto) {
        return orderMapper.statisticsSalesAmount(dashboardDto);
    }

    /**
     * 获取商品前10热榜
     *
     * @param dashboardDto 筛选参数
     * @return 商品热榜
     */
    @Override
    public List<HotTop10> selectTop10HotProduct(DashboardDto dashboardDto) {
        return orderMapper.selectTop10HotProduct(dashboardDto);
    }

    /**
     * 获取销售金额趋势
     *
     * @param dashboardDto 筛选参数
     * @return 趋势信息
     */
    @Override
    public List<SalesAmountTrendVO> selectSalesAmountTrend(DashboardDto dashboardDto) {
        return orderMapper.selectSalesAmountTrend(dashboardDto);
    }

    /**
     * 获取销售金额区域分布
     *
     * @param dashboardDto 筛选参数
     * @return 区域分布信息
     */
    @Override
    public List<SalesAmountByRegionVO> selectSalesAmountByRegion(DashboardDto dashboardDto) {
        return orderMapper.selectSalesAmountByRegion(dashboardDto);
    }
}
