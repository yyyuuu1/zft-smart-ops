package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 工单角色对象 tb_role
 *
 * @author xiaoyu
 * @date 2025-08-08
 */
@Data
public class Role extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 角色id
     */
    private Long roleId;

    /**
     * 角色编码
     */
    @Excel(name = "角色编码")
    private String roleCode;

    /**
     * 角色名称
     */
    @Excel(name = "角色名称")
    private String roleName;
}
