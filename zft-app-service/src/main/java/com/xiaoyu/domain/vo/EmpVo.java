package com.xiaoyu.domain.vo;

import com.xiaoyu.domain.Emp;
import lombok.Data;

import java.io.Serializable;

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

