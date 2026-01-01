package com.xiaoyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyu.domain.TaskStatus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskStatusMapper extends BaseMapper<TaskStatus> {
}
