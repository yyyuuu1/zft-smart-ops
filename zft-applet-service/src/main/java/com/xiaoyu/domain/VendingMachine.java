package com.xiaoyu.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "tb_vending_machine")
public class VendingMachine implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 设备编号
     */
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
    private Long vmTypeId;

    /**
     * 设备状态，0:未投放;1-运营;3-撤机
     */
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
}
