package com.xiaoyu.manage.service.impl;

import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.manage.domain.Channel;
import com.xiaoyu.manage.domain.dto.ChannelConfigDto;
import com.xiaoyu.manage.domain.vo.ChannelVo;
import com.xiaoyu.manage.mapper.ChannelMapper;
import com.xiaoyu.manage.mapper.SkuMapper;
import com.xiaoyu.manage.service.IChannelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 售货机货道Service业务层处理
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
@Service
public class ChannelServiceImpl implements IChannelService {

    @Autowired
    private ChannelMapper channelMapper;

    @Autowired
    private SkuMapper skuMapper;

    /**
     * 查询售货机货道
     *
     * @param id 售货机货道主键
     * @return 售货机货道
     */
    @Override
    public Channel selectChannelById(Long id) {
        return channelMapper.selectChannelById(id);
    }

    /**
     * 查询售货机货道列表
     *
     * @param channel 售货机货道
     * @return 售货机货道
     */
    @Override
    public List<Channel> selectChannelList(Channel channel) {
        return channelMapper.selectChannelList(channel);
    }

    /**
     * 新增售货机货道
     *
     * @param channel 售货机货道
     * @return 结果
     */
    @Override
    public int insertChannel(Channel channel) {
        channel.setCreateTime(DateUtils.getNowDate());
        return channelMapper.insertChannel(channel);
    }

    /**
     * 修改售货机货道
     *
     * @param channel 售货机货道
     * @return 结果
     */
    @Override
    public int updateChannel(Channel channel) {
        channel.setUpdateTime(DateUtils.getNowDate());
        return channelMapper.updateChannel(channel);
    }

    /**
     * 批量删除售货机货道
     *
     * @param ids 需要删除的售货机货道主键
     * @return 结果
     */
    @Override
    public int deleteChannelByIds(Long[] ids) {
        return channelMapper.deleteChannelByIds(ids);
    }

    /**
     * 删除售货机货道信息
     *
     * @param id 售货机货道主键
     * @return 结果
     */
    @Override
    public int deleteChannelById(Long id) {
        return channelMapper.deleteChannelById(id);
    }

    /**
     * 根据售货机编号查询货道信息
     *
     * @param innerCode 售货机编号
     * @return 货道集合
     */
    @Override
    public List<ChannelVo> selectChannelVoListByInnerCode(String innerCode) {
        // 1.先查询售货机货道信息
        List<ChannelVo> channelVoList = channelMapper.selectChannelVoListByInnerCode(innerCode);
        // 2.查询商品信息
        channelVoList.forEach(channelVo -> channelVo.setSku(skuMapper.selectSkuBySkuId(channelVo.getSkuId())));
        return channelVoList;
    }

    /**
     * 设置货道信息
     *
     * @param channelConfigDto 货道信息
     * @return 结果
     */
    @Override
    public int setChannel(ChannelConfigDto channelConfigDto) {
        List<Channel> channelList = channelConfigDto.getChannelList().stream().map(dto -> {
            // 根据售货机编号和货道编号查询货道信息
            Channel channel = channelMapper.selectByInnerCodeAndChannelCode(dto.getInnerCode(), dto.getChannelCode());
            if (channel != null) {
                channel.setSkuId(dto.getSkuId());
                channel.setUpdateTime(DateUtils.getNowDate());
            }
            return channel;
        }).collect(Collectors.toList());

        return channelMapper.updateBatchChannel(channelList);
    }
}
