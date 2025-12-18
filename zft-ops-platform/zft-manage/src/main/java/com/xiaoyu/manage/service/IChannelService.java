package com.xiaoyu.manage.service;

import com.xiaoyu.manage.domain.Channel;
import com.xiaoyu.manage.domain.dto.ChannelConfigDto;
import com.xiaoyu.manage.domain.vo.ChannelVo;

import java.util.List;

/**
 * 售货机货道Service接口
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
public interface IChannelService {

    /**
     * 查询售货机货道
     *
     * @param id 售货机货道主键
     * @return 售货机货道
     */
    Channel selectChannelById(Long id);

    /**
     * 查询售货机货道列表
     *
     * @param channel 售货机货道
     * @return 售货机货道集合
     */
    List<Channel> selectChannelList(Channel channel);

    /**
     * 新增售货机货道
     *
     * @param channel 售货机货道
     * @return 结果
     */
    int insertChannel(Channel channel);

    /**
     * 修改售货机货道
     *
     * @param channel 售货机货道
     * @return 结果
     */
    int updateChannel(Channel channel);

    /**
     * 批量删除售货机货道
     *
     * @param ids 需要删除的售货机货道主键集合
     * @return 结果
     */
    int deleteChannelByIds(Long[] ids);

    /**
     * 删除售货机货道信息
     *
     * @param id 售货机货道主键
     * @return 结果
     */
    int deleteChannelById(Long id);

    /**
     * 根据售货机编号查询货道信息
     *
     * @param innerCode 售货机编号
     * @return 货道集合
     */
    List<ChannelVo> selectChannelVoListByInnerCode(String innerCode);

    /**
     * 设置货道信息
     *
     * @param channelConfigDto 货道信息
     * @return 结果
     */
    int setChannel(ChannelConfigDto channelConfigDto);
}
