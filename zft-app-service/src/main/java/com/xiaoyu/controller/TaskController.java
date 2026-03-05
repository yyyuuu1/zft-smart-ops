package com.xiaoyu.controller;

import com.xiaoyu.common.context.EmpHolder;
import com.xiaoyu.domain.Task;
import com.xiaoyu.domain.dto.CancelTaskDto;
import com.xiaoyu.domain.vo.Pager;
import com.xiaoyu.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/app/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/list")
    public Pager<Task> list(
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(value = "innerCode", required = false) String innerCode,
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestParam(value = "taskCode", required = false) String taskCode,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "isRepair", required = false) Boolean isRepair,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        log.info("分页查询工单，pageNum:{}, pageSize:{}", pageNum, pageSize);
        return taskService.search(Long.valueOf(pageNum), Long.valueOf(pageSize), innerCode, userId, taskCode, status, isRepair, start, end);
    }

    @GetMapping("/rank/{userId}")
    public Map<String, Object> rank(@PathVariable("userId") Long userId) {
        log.info("获取用户排名，userId:{}", userId);
        Map<String, Object> result = new HashMap<>();
        result.put("total", 3);
        result.put("rank", 3);
        return result;
    }

    @PostMapping("/accept/{taskId}")
    public Boolean accept(@PathVariable("taskId") Long taskId,
                          @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("接收工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.accept(taskId, operatorId);
    }

    @PostMapping("/cancel/{taskId}")
    public Boolean cancel(@PathVariable("taskId") Long taskId,
                          @RequestBody CancelTaskDto cancelTaskDto,
                          @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("取消/拒绝工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.cancel(taskId, cancelTaskDto, operatorId);
    }

    @PostMapping("/complete/{taskId}")
    public Boolean complete(@PathVariable("taskId") Long taskId,
                            @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("完成工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.complete(taskId, operatorId);
    }

    @GetMapping("/detail/{taskId}")
    public Task detail(@PathVariable("taskId") Long taskId) {
        log.info("查看工单详情，taskId:{}", taskId);
        return taskService.getById(taskId);
    }

    private Integer getOperatorId(Integer userIdFromRequest) {
        Integer holderUserId = EmpHolder.get();
        return holderUserId != null ? holderUserId : userIdFromRequest;
    }
}
