package com.xiaoyu.manage.domain.vo;

import com.xiaoyu.manage.domain.Emp;
import lombok.Data;

@Data
public class EmpVo extends Emp {

    /**
     * 区域名称
     */
    private String regionName;

    /**
     * 角色名称
     */
    private String roleName;
}
