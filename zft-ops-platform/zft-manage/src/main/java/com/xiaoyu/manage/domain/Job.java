package com.xiaoyu.manage.domain;

import com.xiaoyu.common.annotation.Excel;
import com.xiaoyu.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * 自动补货任务对象 tb_job
 *
 * @author xiaoyu
 * @date 2025-08-14
 */
@Data
public class Job extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 警戒值百分比
     */
    @Excel(name = "警戒值百分比")
    private Long alertValue;
}
