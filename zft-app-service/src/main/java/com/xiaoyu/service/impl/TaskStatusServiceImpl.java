package com.xiaoyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaoyu.domain.TaskStatus;
import com.xiaoyu.mapper.TaskStatusMapper;
import com.xiaoyu.service.TaskStatusService;
import org.springframework.stereotype.Service;

@Service
public class TaskStatusServiceImpl extends ServiceImpl<TaskStatusMapper, TaskStatus> implements TaskStatusService {
}
