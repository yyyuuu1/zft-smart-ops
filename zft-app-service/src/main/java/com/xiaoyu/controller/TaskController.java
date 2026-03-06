package com.xiaoyu.controller;

import com.xiaoyu.common.context.EmpHolder;
import com.xiaoyu.domain.Task;
import com.xiaoyu.domain.dto.CancelTaskDto;
import com.xiaoyu.domain.dto.TaskSearchDto;
import com.xiaoyu.domain.vo.Pager;
import com.xiaoyu.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/app/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * 分页查询工单
     *
     * @param dto 查询参数
     * @return 工单列表
     */
    @GetMapping("/list")
    public Pager<Task> list(TaskSearchDto dto) {
        log.info("分页查询工单，pageNum:{}, pageSize:{}", dto.getPageNum(), dto.getPageSize());
        return taskService.search(dto);
    }

    /**
     * 获取用户排名
     *
     * @param userId 用户ID
     * @return 排名信息
     */
    @GetMapping("/rank/{userId}")
    public Map<String, Object> rank(@PathVariable("userId") Long userId) {
        log.info("获取用户排名，userId:{}", userId);
        Map<String, Object> result = new HashMap<>();
        result.put("total", 3);
        result.put("rank", 3);
        return result;
    }

    /**
     * 接受工单
     *
     * @param taskId 工单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    @PostMapping("/accept/{taskId}")
    public Boolean accept(@PathVariable("taskId") Long taskId, @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("接收工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.accept(taskId, operatorId);
    }

    /**
     * 取消/拒绝工单
     *
     * @param taskId        工单ID
     * @param cancelTaskDto 取消/拒绝工单参数
     * @param userId        用户ID
     * @return 是否成功
     */
    @PostMapping("/cancel/{taskId}")
    public Boolean cancel(@PathVariable("taskId") Long taskId, @RequestBody CancelTaskDto cancelTaskDto,
                          @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("取消/拒绝工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.cancel(taskId, cancelTaskDto, operatorId);
    }

    /**
     * 完成工单
     *
     * @param taskId 工单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    @PostMapping("/complete/{taskId}")
    public Boolean complete(@PathVariable("taskId") Long taskId, @RequestParam(value = "userId", required = false) Integer userId) {
        Integer operatorId = getOperatorId(userId);
        log.info("完成工单，taskId:{}, userId:{}", taskId, operatorId);
        return taskService.complete(taskId, operatorId);
    }

    /**
     * 查看工单详情
     *
     * @param taskId 工单ID
     * @return 工单详情
     */
    @GetMapping("/detail/{taskId}")
    public Task detail(@PathVariable("taskId") Long taskId) {
        log.info("查看工单详情，taskId:{}", taskId);
        return taskService.getById(taskId);
    }

    /**
     * 获取当前操作人ID
     *
     * @param userIdFromRequest 用户ID
     * @return 当前操作人ID
     */
    private Integer getOperatorId(Integer userIdFromRequest) {
        if (userIdFromRequest != null) {
            return userIdFromRequest;
        }
        return EmpHolder.get();
    }
}
