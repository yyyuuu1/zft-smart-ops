package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.Role;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工单角色Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-08
 */
@Mapper
public interface RoleMapper {

    /**
     * 查询工单角色
     *
     * @param roleId 工单角色主键
     * @return 工单角色
     */
    Role selectRoleByRoleId(Long roleId);

    /**
     * 查询工单角色列表
     *
     * @param role 工单角色
     * @return 工单角色集合
     */
    List<Role> selectRoleList(Role role);

    /**
     * 新增工单角色
     *
     * @param role 工单角色
     * @return 结果
     */
    int insertRole(Role role);

    /**
     * 修改工单角色
     *
     * @param role 工单角色
     * @return 结果
     */
    int updateRole(Role role);

    /**
     * 删除工单角色
     *
     * @param roleId 工单角色主键
     * @return 结果
     */
    int deleteRoleByRoleId(Long roleId);

    /**
     * 批量删除工单角色
     *
     * @param roleIds 需要删除的数据主键集合
     * @return 结果
     */
    int deleteRoleByRoleIds(Long[] roleIds);
}
