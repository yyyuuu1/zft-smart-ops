package com.xiaoyu.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmpDto {

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 角色
     */
    private String role;
}
