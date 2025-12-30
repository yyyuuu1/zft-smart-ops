package com.xiaoyu.domain;

import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName(value = "tb_region")
public class Region {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 区域名称
     */
    private String regionName;
}
