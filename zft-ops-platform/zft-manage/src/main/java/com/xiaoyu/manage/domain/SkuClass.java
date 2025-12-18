package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 商品类型对象 tb_sku_class
 *
 * @author xiaoyu
 * @date 2025-08-11
 */
@Data
public class SkuClass extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long classId;

    /**
     * 商品类型
     */
    @Excel(name = "商品类型")
    private String className;

    /**
     * 上级id
     */
    private Long parentId;
}
