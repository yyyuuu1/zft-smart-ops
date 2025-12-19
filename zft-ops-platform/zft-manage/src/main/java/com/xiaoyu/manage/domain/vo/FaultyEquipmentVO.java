package com.xiaoyu.manage.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 异常设备视图对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FaultyEquipmentVO {

    /**
     * 故障时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime faultTime;

    /**
     * 设备地址
     */
    private String address;

    /**
     * 设备编号
     */
    private String innerCode;
}
