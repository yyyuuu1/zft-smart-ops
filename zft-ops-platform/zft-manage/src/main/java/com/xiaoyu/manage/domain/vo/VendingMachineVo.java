package com.xiaoyu.manage.domain.vo;

import com.xiaoyu.manage.domain.VendingMachine;
import lombok.Data;

@Data
public class VendingMachineVo extends VendingMachine {

    /**
     * 地址
     */
    private String addr;

    /**
     * 商圈类型
     */
    private Long businessType;

    /**
     * 区域ID
     */
    private Long regionId;

    /**
     * 合作商ID
     */
    private Long partnerId;
}
