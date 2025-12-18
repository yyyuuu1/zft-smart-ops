package com.xiaoyu.manage.domain.vo;

import com.xiaoyu.manage.domain.Task;
import com.xiaoyu.manage.domain.TaskType;
import lombok.Data;

@Data
public class TaskVo extends Task {

    /**
     * 工单类型
     */
    private TaskType taskType;
}
