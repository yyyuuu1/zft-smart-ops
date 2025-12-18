package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 设备管理对象 tb_vending_machine
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
@Data
public class VendingMachine extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 设备编号
     */
    @Excel(name = "设备编号")
    private String innerCode;

    /**
     * 设备容量
     */
    private Long channelMaxCapacity;

    /**
     * 点位Id
     */
    private Long nodeId;

    /**
     * 上次补货时间
     */
    private Date lastSupplyTime;

    /**
     * 设备型号
     */
    @Excel(name = "设备型号")
    private Long vmTypeId;

    /**
     * 设备状态，0:未投放;1-运营;3-撤机
     */
    @Excel(name = "设备状态，0:未投放;1-运营;3-撤机")
    private Long vmStatus;

    /**
     * 运行状态
     */
    private String runningStatus;

    /**
     * 经度
     */
    private Long longitudes;

    /**
     * 维度
     */
    private Long latitude;

    /**
     * 客户端连接Id,做emq认证用
     */
    private String clientId;

    /**
     * 策略id
     */
    private Long policyId;

    /**
     * 阈值
     */
    private Integer threshold;

    /**
     * 自动创建补货工单次数
     */
    private Integer autoCreateCount;
}
