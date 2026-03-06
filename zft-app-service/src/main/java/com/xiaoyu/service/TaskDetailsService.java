package com.xiaoyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyu.domain.TaskDetails;

import java.util.List;

public interface TaskDetailsService extends IService<TaskDetails> {

    /**
     * 根据工单id查询补货工单列表
     *
     * @param taskId 工单id
     * @return 工单详情列表
     */
    List<TaskDetails> getByTaskId(Long taskId);
}
