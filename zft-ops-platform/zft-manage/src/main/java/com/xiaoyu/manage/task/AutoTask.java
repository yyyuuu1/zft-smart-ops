package com.xiaoyu.manage.task;

import com.xiaoyu.common.constant.ZftContants;
import com.xiaoyu.common.utils.DateUtils;
import com.xiaoyu.manage.domain.*;
import com.xiaoyu.manage.domain.dto.TaskDetailsDto;
import com.xiaoyu.manage.domain.dto.TaskDto;
import com.xiaoyu.manage.domain.vo.ChannelVo;
import com.xiaoyu.manage.domain.vo.TaskVo;
import com.xiaoyu.manage.mapper.ChannelMapper;
import com.xiaoyu.manage.service.*;
import com.xiaoyu.manage.task.allocator.AdvancedEmployeeAllocator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Component
public class AutoTask {

    @Autowired
    private IVendingMachineService vendingMachineService;

    @Autowired
    private IChannelService channelService;

    @Autowired
    private ITaskService taskService;

    @Autowired
    private INodeService nodeService;

    @Autowired
    private IEmpService empService;

    @Autowired
    private ChannelMapper channelMapper;

    @Autowired
    private AdvancedEmployeeAllocator employeeAllocator;

    @Autowired
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    // 该集合用于存储达到阈值的售货机编码
    private final Set<String> innerCodes = new HashSet<>();

    /**
     * 自动创建工单
     */
    // @Scheduled(cron = "*/5 * * * * ?")
    // @Scheduled(cron = "0 0 8-20 * * ?") // 早上8点到晚上8点,每小时执行一次
    public void autoCreateTask() {
        log.info("开始执行自动创建工单任务");
        // 1.查询所有的售货机查看容器是否低于阈值
        VendingMachine vendingMachine = new VendingMachine();
        List<VendingMachine> vendingMachineList = vendingMachineService.selectVendingMachineList(vendingMachine);
        if (Optional.ofNullable(vendingMachineList).isEmpty()) {
            log.error("售货机集合为空");
            return;
        }

        // 过滤掉状态不是运营的售货机
        vendingMachineList = vendingMachineList.stream().filter(v -> v.getVmStatus().equals(ZftContants.VM_STATUS_OPERATION)).collect(Collectors.toList());

        // 2.遍历售货机集合
        for (VendingMachine machine : vendingMachineList) {
            // 获取设备当前总容量
            Long currentTotalCapacity = calculateCurrentTotalCapacity(machine.getInnerCode());
            // 获取设备最大总容量
            Long vmMaxCapacity = calculateCurrentVmTotalCapacity(machine.getInnerCode());
            // 计算阈值   阈值的字段存的是2位数的整数 例如 存的值为20 则为20%
            long thresholdValue = (long) (machine.getThreshold() * 0.01 * vmMaxCapacity);

            // 判断设备容量是否小于阈值
            if (currentTotalCapacity < thresholdValue) {
                // 如果能进这个if判断,说明售货机需要补货,需要创建补货工单
                Task query = new Task();
                query.setInnerCode(machine.getInnerCode());
                query.setProductTypeId(ZftContants.TASK_TYPE_SUPPLY);
                List<Task> existingTasks = taskService.selectTaskList(query);
                // 检查是否存在未完成的补货工单
                boolean hasUnfinishedSupplyTask = Optional.ofNullable(existingTasks).orElseGet(List::of).stream()
                        .anyMatch(t -> {
                            Long status = t.getTaskStatus(); // 获取工单状态  
                            // 检查工单是否未被取消（状态为null或不等于取消状态）
                            boolean notCanceled = status == null || !status.equals(ZftContants.TASK_STATUS_CANCEL);
                            // 检查工单状态是否未完成（状态为null或不等于完成状态）
                            boolean notFinishedByStatus = status == null || !status.equals(ZftContants.TASK_STATUS_FINISH);
                            // 检查工单是否为创建或进行中状态
                            boolean isCreateOrProgress = status == null || status.equals(ZftContants.TASK_STATUS_CREATE) || status.equals(ZftContants.TASK_STATUS_PROGRESS);
                            // 综合判断：未取消且未完成且为创建或进行中状态
                            return notCanceled && notFinishedByStatus && isCreateOrProgress;
                        });
                if (hasUnfinishedSupplyTask) {
                    continue;
                }
                try {
                    // 构建taskDto对象
                    TaskDto taskDto = buildTaskDto(machine.getInnerCode());
                    taskService.insertTaskDto(taskDto);
                    // 把当前售货机编码添加进集合
                    innerCodes.add(machine.getInnerCode());
                    // 修改当前售货机补货,autoCreateCount字段 + 1
                    machine.setAutoCreateCount(machine.getAutoCreateCount() + 1);
                    vendingMachineService.updateVendingMachine(machine);
                } catch (Exception e) {
                    log.error("自动创建工单异常:{}", e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        }
        // 3.检测autoCreateCount字段是否超过3
        checkAutoCreateCount();
    }

    /**
     * 用于构建taskDto对象
     *
     * @return taskDto对象
     */
    private TaskDto buildTaskDto(String innerCode) {
        TaskDto taskDto = new TaskDto();
        taskDto.setInnerCode(innerCode);
        taskDto.setUserId(processUserId(innerCode)); // 设置业务员id
        taskDto.setProductTypeId(ZftContants.TASK_TYPE_SUPPLY); // 2表示补货工单
        taskDto.setDesc("AI智能自动创建工单");
        taskDto.setCreateType(ZftContants.AUTO_CREATE_TASK); // 0表示自动创建
        // 处理 工单详情(只有补货工单才会涉及)
        List<ChannelVo> channelVos = channelService.selectChannelVoListByInnerCode(innerCode);
        List<TaskDetailsDto> detailsDtoList = channelVos.stream()
                .filter(channelVo -> channelVo.getSkuId() != null && Optional.ofNullable(channelVo.getSku()).isPresent())
                .map(channelVo -> {
                    TaskDetailsDto detailsDto = new TaskDetailsDto();
                    detailsDto.setChannelCode(channelVo.getChannelCode());
                    detailsDto.setExpectCapacity(channelVo.getMaxCapacity());
                    detailsDto.setSkuId(channelVo.getSkuId());
                    detailsDto.setSkuName(Optional.ofNullable(channelVo.getSku()).map(Sku::getSkuName).orElse(null));
                    detailsDto.setSkuImage(Optional.ofNullable(channelVo.getSku()).map(Sku::getSkuImage).orElse(null));
                    return detailsDto;
                }).collect(Collectors.toList());
        taskDto.setDetails(detailsDtoList);
        return taskDto;
    }

    /**
     * 获取售货机所在区域的业务员id
     *
     * @param innerCode 售货机编号
     * @return 业务员id
     */
    private Long processUserId(String innerCode) {
        VendingMachine vendingMachine = vendingMachineService.selectVendingMachineByInnerCode(innerCode);
        Node node = nodeService.selectNodeById(vendingMachine.getNodeId());
        List<Emp> empList = empService.selectEmpByRegionId(node.getRegionId());

        if (empList.isEmpty()) {
            log.warn("区域 {} 没有可用的业务员", node.getRegionId());
            return null;
        }

        // 使用高级多算法融合系统选择员工
        Long selectedEmpId = employeeAllocator.selectOptimalEmployee(innerCode, empList, "SUPPLY"); // 补货任务

        log.info("高级算法选择结果 - 设备: {}, 员工: {}", innerCode, selectedEmpId);
        return selectedEmpId;

        /*
        随机挑选员工算法
        VendingMachine vendingMachine = vendingMachineService.selectVendingMachineByInnerCode(innerCode);
        Node node = nodeService.selectNodeById(vendingMachine.getNodeId());
        List<Emp> empList = empService.selectEmpByRegionId(node.getRegionId());
        // 该集合得到的就是售货机所在区域的所有业务员 在其中随机挑选一个即可
        Emp emp = empList.get((int) (Math.random() * empList.size()));
        return emp.getId();
        */
    }

    /**
     * 计算售货机所有的货道关联了商品的容量
     *
     * @param innerCode 售货机编号
     * @return 当前总容量
     */
    private Long calculateCurrentTotalCapacity(String innerCode) {
        return calculateCapacityByType(innerCode, Channel::getCurrentCapacity);
    }

    /**
     * 计算当前售货机关联商品的货道总容量
     *
     * @param innerCode 售货机编号
     * @return 货道总容量
     */
    private Long calculateCurrentVmTotalCapacity(String innerCode) {
        return calculateCapacityByType(innerCode, Channel::getMaxCapacity);
    }

    /**
     * 根据容量类型计算总容量
     *
     * @param innerCode        售货机编号
     * @param capacityFunction 容量获取函数（从Channel对象获取容量值的方法引用）
     * @return 总容量
     */
    private Long calculateCapacityByType(String innerCode, Function<Channel, Long> capacityFunction) {
        Channel queryChannel = new Channel();
        queryChannel.setInnerCode(innerCode);
        List<Channel> channels = channelService.selectChannelList(queryChannel);

        if (Optional.ofNullable(channels).isEmpty()) {
            return 0L;
        }

        // 因为可能有的售货机货道并没有商品,因此做一个健壮性的判断,如果商品为空,则当前货道的容量为0 如果货道对应的SkuId为空则说明没有关联商品不应该计算进去
        return channels.stream()
                .filter(ch -> ch.getSkuId() != 0)
                .mapToLong(ch -> Optional.ofNullable(capacityFunction.apply(ch)).orElse(0L))
                .sum();
    }

    /**
     * 该方法用于检测autoCreateCount字段是否超过3
     */
    public void checkAutoCreateCount() {
        innerCodes.forEach(innerCode -> {
            VendingMachine vendingMachine = vendingMachineService.selectVendingMachineByInnerCode(innerCode);
            if (vendingMachine.getAutoCreateCount() >= ZftContants.OVER_AUTO_CREATE_COUNT) {
                // 更新当前设备的阈值为50
                vendingMachine.setThreshold(ZftContants.OVER_THRESHOLD);
                vendingMachineService.updateVendingMachine(vendingMachine);
            }
        });
    }

    /**
     * 该方法用于重置autoCreateCount字段和阈值
     */
    // @Scheduled(cron = "*/5 * * * * ?")
    // @Scheduled(cron = "0 1 20 * * ?") // 每天晚上8点01执行一次
    public void resetAutoCreateCountAndThreshold() {
        log.info("开始重置自动创建工单字段和阈值");
        innerCodes.forEach(innerCode -> {
            log.info("开始重置自动创建工单字段和阈值 {}", innerCode);
            VendingMachine vendingMachine = vendingMachineService.selectVendingMachineByInnerCode(innerCode);
            vendingMachine.setAutoCreateCount(ZftContants.AUTO_CREATE_COUNT); // 重置autoCreateCount字段为0
            vendingMachine.setThreshold(ZftContants.THRESHOLD); // 重置阈值为20
            vendingMachineService.updateVendingMachine(vendingMachine);
        });

        // 清理innerCodes集合
        innerCodes.clear();

        /*
        备用方案 每天晚上8点01的时候去查询最新的数据
        List<VendingMachine> vendingMachines = vendingMachineService.selectVendingMachineList(new VendingMachine());
        vendingMachines.forEach(vendingMachine -> {
            if (vendingMachine.getThreshold() > 20 && vendingMachine.getAutoCreateCount() > 0) {
                // 说明需要重置
                vendingMachine.setAutoCreateCount(ZftContants.AUTO_CREATE_COUNT); // 重置autoCreateCount字段为0
                vendingMachine.setThreshold(ZftContants.THRESHOLD); // 重置阈值为20
                vendingMachineService.updateVendingMachine(vendingMachine);
            }
        });*/
    }

    /**
     * 自动完成任务
     * 说明：
     * - 查询所有未完成工单（taskStatus != 完成）
     * - 为每个工单异步调度两个阶段：
     * 1) 随机延迟进入执行中（taskStatus=进行）
     * 2) 再随机延迟完成（taskStatus=完成）,并根据工单类型执行关联业务：
     * - 投放工单：设备状态更新为运营
     * - 补货工单：清空所有货道后补满到最大容量,同时更新补货时间
     * - 维修工单：维持设备运营状态（不更改设备状态）
     * - 撤机工单：设备状态更新为撤机
     */
    // @Scheduled(cron = "0 0/30 8-20 * * ?") // 每天早上8点到晚上8点每个半小时执行一次
    public void autoCompleteTask() {
        // 查询所有工单
        List<Task> taskList = taskService.selectTaskList(new Task());
        // 过滤掉已完成工单
        taskList = taskList.stream()
                .filter(task -> task.getTaskStatus() == null || task.getTaskStatus() != Math.toIntExact(ZftContants.TASK_STATUS_FINISH))
                .collect(Collectors.toList());

        for (Task task : taskList) {
            int startDelayMinutes = ThreadLocalRandom.current().nextInt(0, 6);   // 0~5分钟后进入执行中
            int finishDelayMinutes = ThreadLocalRandom.current().nextInt(2, 11); // 2~10分钟后完成

            CompletableFuture.runAsync(() -> {
                        Task progressUpdate = new Task();
                        progressUpdate.setTaskId(task.getTaskId());
                        // 更新工单状态为进行中
                        progressUpdate.setTaskStatus(ZftContants.TASK_STATUS_PROGRESS);
                        // 更新工单
                        taskService.updateTask(progressUpdate);
                        // 使用延迟执行器,延迟startDelayMinutes分钟后执行
                    }, CompletableFuture.delayedExecutor(startDelayMinutes, TimeUnit.MINUTES, threadPoolTaskExecutor))
                    .thenRunAsync(() -> {
                        try {
                            String innerCode = task.getInnerCode();
                            Long productTypeId = task.getProductTypeId();

                            if (productTypeId != null && innerCode != null) {
                                if (productTypeId.equals(ZftContants.TASK_TYPE_DEPLOY)) {
                                    // 投放工单：设置设备状态为运营
                                    VendingMachine vm = new VendingMachine();
                                    vm.setInnerCode(innerCode);
                                    vm.setVmStatus(ZftContants.VM_STATUS_RUNNING);
                                    vm.setUpdateTime(DateUtils.getNowDate());
                                    vendingMachineService.updateVendingMachine(vm);
                                } else if (productTypeId.equals(ZftContants.TASK_TYPE_SUPPLY)) {
                                    // 查询设备所有的货道信息
                                    List<ChannelVo> channelVos = channelService.selectChannelVoListByInnerCode(innerCode);
                                    // 过滤掉没有关联商品的货道
                                    List<ChannelVo> validVos = channelVos == null ? null : channelVos.stream()
                                            .filter(vo -> vo.getSkuId() != null && Optional.ofNullable(vo.getSku()).isPresent())
                                            .collect(Collectors.toList());
                                    // 如果有效货道不为空且不为零
                                    if (validVos != null && !validVos.isEmpty()) {
                                        // 构建清空货道容量的更新列表
                                        List<Channel> emptyList = validVos.stream().map(vo -> {
                                            Channel ch = new Channel();
                                            ch.setId(vo.getId());
                                            ch.setCurrentCapacity(0L);
                                            ch.setUpdateTime(DateUtils.getNowDate());
                                            return ch;
                                        }).collect(Collectors.toList());
                                        if (!emptyList.isEmpty()) {
                                            // 如果清空列表不为空,批量更新货道
                                            channelMapper.updateBatchChannel(emptyList);
                                        }

                                        // 将所有有效货道补满到最大容量
                                        List<Channel> fillList = validVos.stream().map(vo -> {
                                            Channel ch = new Channel();
                                            ch.setId(vo.getId()); // 设置货道ID
                                            // 将容量置为最大值(补满)
                                            ch.setCurrentCapacity(vo.getMaxCapacity());
                                            ch.setLastSupplyTime(DateUtils.getNowDate());
                                            ch.setUpdateTime(DateUtils.getNowDate());
                                            return ch;
                                        }).collect(Collectors.toList());
                                        if (!fillList.isEmpty()) {
                                            // 批量填充货道
                                            channelMapper.updateBatchChannel(fillList);
                                        }
                                        VendingMachine vm = new VendingMachine();
                                        vm.setInnerCode(innerCode);
                                        vm.setLastSupplyTime(DateUtils.getNowDate());
                                        vm.setUpdateTime(DateUtils.getNowDate());
                                        vendingMachineService.updateVendingMachine(vm);
                                    }
                                } else if (productTypeId.equals(ZftContants.TASK_TYPE_REPAIR)) {
                                    // 维修工单：维持运营,不做设备状态变更
                                } else if (productTypeId.equals(ZftContants.TASK_TYPE_REVOKE)) {
                                    // 撤机工单：设置设备状态为撤机
                                    VendingMachine vm = new VendingMachine();
                                    vm.setInnerCode(innerCode);
                                    vm.setVmStatus(ZftContants.VM_STATUS_REVOKE);
                                    vm.setUpdateTime(DateUtils.getNowDate());
                                    vendingMachineService.updateVendingMachine(vm);
                                }
                            }
                        } catch (Exception e) {
                            log.error("自动完成任务业务处理异常, taskId={}, error={}", task.getTaskId(), e.getMessage(), e);
                        }

                        Task finishUpdate = new Task();
                        // 指定需要更新的工单ID
                        finishUpdate.setTaskId(task.getTaskId());
                        // 将状态设置为“完成”
                        finishUpdate.setTaskStatus(ZftContants.TASK_STATUS_FINISH);
                        // 记录完成时间
                        finishUpdate.setCompleteTime(LocalDateTime.now());
                        // 更新工单状态
                        taskService.updateTask(finishUpdate);
                        // 使用延迟执行器,延迟finishDelayMinutes分钟后执行
                    }, CompletableFuture.delayedExecutor(finishDelayMinutes, TimeUnit.MINUTES, threadPoolTaskExecutor))
                    .exceptionally(ex -> {
                        log.error("自动完成任务处理异常, taskId={}, error={}", task.getTaskId(), ex.getMessage(), ex);
                        return null;
                    });
        }
    }
}
