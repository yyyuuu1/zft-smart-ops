package com.xiaoyu.manage.mapper;

import com.xiaoyu.manage.domain.Task;
import com.xiaoyu.manage.domain.dto.DashboardDto;
import com.xiaoyu.manage.domain.vo.TaskVo;
import com.xiaoyu.manage.domain.vo.WorkOrderStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 工单Mapper接口
 *
 * @author xiaoyu
 * @date 2025-08-14
 */
@Mapper
public interface TaskMapper {

    /**
     * 查询工单
     *
     * @param taskId 工单主键
     * @return 工单
     */
    Task selectTaskByTaskId(Long taskId);

    /**
     * 查询工单列表
     *
     * @param task 工单
     * @return 工单集合
     */
    List<Task> selectTaskList(Task task);

    /**
     * 新增工单
     *
     * @param task 工单
     * @return 结果
     */
    int insertTask(Task task);

    /**
     * 修改工单
     *
     * @param task 工单
     * @return 结果
     */
    int updateTask(Task task);

    /**
     * 删除工单
     *
     * @param taskId 工单主键
     * @return 结果
     */
    int deleteTaskByTaskId(Long taskId);

    /**
     * 批量删除工单
     *
     * @param taskIds 需要删除的数据主键集合
     * @return 结果
     */
    int deleteTaskByTaskIds(Long[] taskIds);

    /**
     * 查询工单列表
     *
     * @param task           工单
     * @param productTypeIds 工单类型id集合
     * @return 工单集合
     */
    List<TaskVo> selectTaskVoList(@Param("task") Task task, @Param("productTypeIds") List<Integer> productTypeIds);

    /**
     * 统计员工已完成的任务数量
     */
    Integer countCompletedTasksByEmp(Long empId);

    /**
     * 统计员工当前未完成任务数量
     */
    Integer countCurrentTasksByEmp(Long empId);

    /**
     * 统计员工总任务数量
     */
    Integer countTotalTasksByEmp(Long empId);

    /**
     * 统计员工成功完成任务数量
     */
    Integer countSuccessfulTasksByEmp(Long empId);

    /**
     * 获取员工熟悉的设备类型
     */
    Set<String> getSkilledMachinesByEmp(Long empId);

    /**
     * 获取员工平均任务完成时间（小时）
     */
    Double getAvgCompletionTimeByEmp(Long empId);

    /**
     * 获取员工平均质量评分
     */
    Double getAvgQualityScoreByEmp(Long empId);

    /**
     * 获取员工任务完成率
     */
    Integer countTodayTasksByEmp(Long empId);

    /**
     * 统计工单数量
     *
     * @param dashboardDto 查询参数
     * @return 工单数量
     */
    WorkOrderStatisticsVO selectWorkOrderCount(@Param("dashboardDto") DashboardDto dashboardDto);
}
