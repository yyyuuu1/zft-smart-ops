package com.xiaoyu.manage.domain.dto;

import lombok.Data;

import java.util.List;

/**
 * 售货机货道对象
 */
@Data
public class ChannelConfigDto {

    /**
     * 售货机编号
     */
    private String innerCode;

    /**
     * 售货机货道信息
     */
    private List<ChannelSkuDto> channelList;
}
