package com.xiaoyu.manage.domain.dto;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardDto {

    /**
     * 开始时间
     */
    @DateTimeFormat("yyyy-MM-dd")
    private String startTime;

    /**
     * 结束时间
     */
    @DateTimeFormat("yyyy-MM-dd")
    private String endTime;
}
