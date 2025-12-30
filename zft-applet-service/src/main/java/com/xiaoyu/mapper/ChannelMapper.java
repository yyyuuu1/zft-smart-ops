package com.xiaoyu.mapper;

import com.xiaoyu.domain.Channel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChannelMapper {

    @Select("SELECT id, inner_code AS innerCode, channel_code AS channelCode, sku_id AS skuId, current_capacity AS currentCapacity " +
            "FROM tb_channel " +
            "WHERE inner_code = #{innerCode} AND sku_id = #{skuId} AND current_capacity > 0 " +
            "ORDER BY current_capacity DESC LIMIT 1")
    Channel selectAvailableChannel(@Param("innerCode") String innerCode, @Param("skuId") Long skuId);

    @Update("UPDATE tb_channel SET current_capacity = current_capacity - 1, update_time = NOW() " +
            "WHERE id = #{id} AND current_capacity > 0")
    int decrementCapacityById(@Param("id") Long id);
}

