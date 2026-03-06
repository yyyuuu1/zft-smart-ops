package com.xiaoyu.controller;

import com.xiaoyu.domain.TaskDetails;
import com.xiaoyu.service.TaskDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工单详情控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/app/task-details")
public class TaskDetailsController {

    @Autowired
    private TaskDetailsService taskDetailsService;

    /**
     * 根据工单id查询补货工单列表
     *
     * @param taskId 工单id
     * @return 工单详情列表
     */
    @GetMapping("/list/{taskId}")
    public List<TaskDetails> listByTaskId(@PathVariable Long taskId) {
        log.info("根据工单id查询补货工单列表，工单id：{}", taskId);
        return taskDetailsService.getByTaskId(taskId);
    }
}
