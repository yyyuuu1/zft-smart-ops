package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.HotTop10;
import com.xiaoyu.manage.domain.Order;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.SalesAmountByRegionVO;
import com.xiaoyu.manage.domain.vo.SalesAmountTrendVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单管理Service接口
 *
 * @author xiaoyu
 * @date 2025-08-17
 */
public interface IOrderService {

    /**
     * 查询订单管理
     *
     * @param id 订单管理主键
     * @return 订单管理
     */
    Order selectOrderById(Long id);

    /**
     * 查询订单管理列表
     *
     * @param order 订单管理
     * @return 订单管理集合
     */
    List<Order> selectOrderList(Order order);

    /**
     * 新增订单管理
     *
     * @param order 订单管理
     * @return 结果
     */
    int insertOrder(Order order);

    /**
     * 修改订单管理
     *
     * @param order 订单管理
     * @return 结果
     */
    int updateOrder(Order order);

    /**
     * 批量删除订单管理
     *
     * @param ids 需要删除的订单管理主键集合
     * @return 结果
     */
    int deleteOrderByIds(Long[] ids);

    /**
     * 删除订单管理信息
     *
     * @param id 订单管理主键
     * @return 结果
     */
    int deleteOrderById(Long id);

    /**
     * 查询订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    Order getOrderDetailInfo(String orderNo);

    /**
     * 统计订单数量
     *
     * @param dashboardDto 筛选参数
     * @return 工单数量
     */
    Long statisticsOrder(DashboardDto dashboardDto);

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 筛选参数
     * @return 统计信息
     */
    BigDecimal statisticsSalesAmount(DashboardDto dashboardDto);

    /**
     * 获取商品前10热榜
     *
     * @param dashboardDto 筛选参数
     * @return 商品热榜
     */
    List<HotTop10> selectTop10HotProduct(@Param("dashboardDto") DashboardDto dashboardDto);

    /**
     * 获取销售额趋势
     *
     * @param dashboardDto 筛选参数
     * @return 销售额趋势
     */
    List<SalesAmountTrendVO> selectSalesAmountTrend(DashboardDto dashboardDto);

    /**
     * 获取销售额分布
     *
     * @param dashboardDto 筛选参数
     * @return 销售额分布
     */
    List<SalesAmountByRegionVO> selectSalesAmountByRegion(DashboardDto dashboardDto);
}
