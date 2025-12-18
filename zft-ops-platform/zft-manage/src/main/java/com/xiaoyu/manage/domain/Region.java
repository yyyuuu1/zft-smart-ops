package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 区域管理对象 tb_region
 *
 * @author xiaoyu
 * @date 2025-08-06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Region extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    private Long id;

    /**
     * 区域名称
     */
    @Excel(name = "区域名称")
    private String regionName;
}
