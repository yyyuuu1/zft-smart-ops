package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 工单类型对象 tb_task_type
 *
 * @author xiaoyu
 * @date 2025-08-14
 */
@Data
public class TaskType extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    private Long typeId;

    /**
     * 类型名称
     */
    @Excel(name = "类型名称")
    private String typeName;

    /**
     * 工单类型。1:维修工单;2:运营工单
     */
    @Excel(name = "工单类型。1:维修工单;2:运营工单")
    private Long type;
}
