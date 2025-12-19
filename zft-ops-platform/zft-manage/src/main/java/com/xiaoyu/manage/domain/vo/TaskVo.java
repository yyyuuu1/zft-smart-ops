package com.xiaoyu.manage.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaoyu.manage.domain.Task;
import com.xiaoyu.manage.domain.TaskType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskVo extends Task {

    /**
     * 工单类型
     */
    private TaskType taskType;
}
