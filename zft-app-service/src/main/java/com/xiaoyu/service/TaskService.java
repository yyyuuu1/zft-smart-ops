package com.xiaoyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiaoyu.domain.Task;
import com.xiaoyu.domain.dto.CancelTaskDto;
import com.xiaoyu.domain.dto.TaskSearchDto;
import com.xiaoyu.domain.vo.Pager;

/**
 * 工单业务逻辑
 */
public interface TaskService extends IService<Task> {

    // 通过条件搜索工单列表
    Pager<Task> search(TaskSearchDto dto);

    // 接受工单
    Boolean accept(Long taskId, Integer userId);

    // 拒绝/取消工单
    Boolean cancel(Long taskId, CancelTaskDto cancelTaskDto, Integer userId);

    // 完成工单
    Boolean complete(Long taskId, Integer userId);
}
