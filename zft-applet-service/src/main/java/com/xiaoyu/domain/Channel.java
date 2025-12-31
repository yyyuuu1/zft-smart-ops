package com.xiaoyu.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_channel")
public class Channel {
    @TableId
    private Long id;
    private String innerCode;
    private String channelCode;
    private Long skuId;
    private Long currentCapacity;
    private Long maxCapacity;
    private LocalDateTime updateTime;
}

