package com.xiaoyu.manage.domain;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 商品管理对象 tb_sku
 *
 * @author xiaoyu
 * @date 2025-08-11
 */
@Data
@ExcelIgnoreUnannotated // 表示在导出excel时忽略没有标记的字段
@ColumnWidth(16) // 表示设置列宽
@HeadRowHeight(14) // 表示设置标题行高
@HeadFontStyle(fontHeightInPoints = 11) // 表示设置标题字体
public class Sku extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long skuId;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ExcelProperty("商品名称")
    private String skuName;

    /**
     * 商品图片
     */
    @Excel(name = "商品图片")
    @ExcelProperty("商品图片")
    private String skuImage;

    /**
     * 品牌
     */
    @Excel(name = "品牌")
    @ExcelProperty("品牌")
    private String brandName;

    /**
     * 规格(净含量)
     */
    @Excel(name = "规格(净含量)")
    @ExcelProperty("规格(净含量)")
    private String unit;

    /**
     * 商品价格，单位分
     */
    @Excel(name = "商品价格，单位分")
    @ExcelProperty("商品价格，单位分")
    private Long price;

    /**
     * 商品类型Id
     */
    @Excel(name = "商品类型Id")
    @ExcelProperty("商品类型Id")
    private Long classId;

    /**
     * 是否打折促销
     */
    private Integer isDiscount;
}
