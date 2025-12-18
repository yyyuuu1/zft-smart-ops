package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.Channel;
import com.xiaoyu.manage.domain.vo.ChannelVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 售货机货道Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-09
 */
@Mapper
public interface ChannelMapper {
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
     * 删除售货机货道
     *
     * @param id 售货机货道主键
     * @return 结果
     */
    int deleteChannelById(Long id);

    /**
     * 批量删除售货机货道
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteChannelByIds(Long[] ids);

    /**
     * 批量插入售货机货道
     *
     * @param channelList 售货机货道集合
     * @return 结果
     */
    void insertBatchChannel(@Param("channelList") List<Channel> channelList);

    /**
     * 根据skuIds查询售货机货道
     *
     * @param skuIds 商品id集合
     * @return 售货机货道集合
     */
    List<Channel> selectChannelBySkuIds(@Param("skuIds") List<Long> skuIds);

    /**
     * 根据售货机软编号查询售货机货道
     *
     * @param innerCode 售货机软编号
     * @return 售货机货道集合
     */
    List<ChannelVo> selectChannelVoListByInnerCode(String innerCode);

    /**
     * 根据售货机软编号和货道编号查询售货机货道
     *
     * @param innerCode   售货机软编号
     * @param channelCode 货道编号
     * @return 售货机货道
     */
    Channel selectByInnerCodeAndChannelCode(@Param("innerCode") String innerCode, @Param("channelCode") String channelCode);

    /**
     * 批量更新售货机货道
     *
     * @param channelList 售货机货道集合
     * @return 售货机货道集合
     */
    int updateBatchChannel(@Param("channelList") List<Channel> channelList);
}
