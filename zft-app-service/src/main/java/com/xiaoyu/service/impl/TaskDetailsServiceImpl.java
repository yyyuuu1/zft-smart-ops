package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.domain.TaskDetails;
import com.xiaoyu.mapper.TaskDetailsMapper;
import com.xiaoyu.service.TaskDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskDetailsServiceImpl extends ServiceImpl<TaskDetailsMapper, TaskDetails> implements TaskDetailsService {

    /**
     * 根据工单id查询补货工单列表
     *
     * @param taskId 工单id
     * @return 工单详情列表
     */
    @Override
    public List<TaskDetails> getByTaskId(Long taskId) {
        return this.list(new LambdaQueryWrapper<TaskDetails>().eq(TaskDetails::getTaskId, taskId));
    }
}
