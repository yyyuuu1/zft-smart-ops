package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.HotTop10;
import com.xiaoyu.manage.domain.Order;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.SalesAmountByRegionVO;
import com.xiaoyu.manage.domain.vo.SalesAmountTrendVO;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单管理Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-17
 */
@Mapper
public interface OrderMapper {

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
     * 删除订单管理
     *
     * @param id 订单管理主键
     * @return 结果
     */
    int deleteOrderById(Long id);

    /**
     * 批量删除订单管理
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteOrderByIds(Long[] ids);

    /**
     * 查询订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    Order getOrderDetailInfo(String orderNo);

    /**
     * 统计订单
     *
     * @param dashboardDto 筛选参数
     * @return 订单数
     */
    Long statisticsOrder(DashboardDto dashboardDto);

    /**
     * 统计销售金额
     *
     * @param dashboardDto 筛选参数
     * @return 销售金额
     */
    BigDecimal statisticsSalesAmount(DashboardDto dashboardDto);

    /**
     * 获取商品前10热榜
     *
     * @param dashboardDto 筛选参数
     * @return 商品热榜
     */
    List<HotTop10> selectTop10HotProduct(DashboardDto dashboardDto);

    /**
     * 获取销售统计信息
     *
     * @param dashboardDto 筛选参数
     * @return 统计信息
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
