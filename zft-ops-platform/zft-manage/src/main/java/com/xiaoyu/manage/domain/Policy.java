package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 策略管理对象 tb_policy
 *
 * @author xiaoyu
 * @date 2025-08-10
 */
@Data
public class Policy extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 策略id
     */
    private Long policyId;

    /**
     * 策略名称
     */
    @Excel(name = "策略名称")
    private String policyName;

    /**
     * 策略方案，如：80代表8折
     */
    @Excel(name = "策略方案，如：80代表8折")
    private Long discount;
}
