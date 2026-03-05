<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getTaskList, getTaskDetail, acceptTask, rejectTask, completeTask } from './api/task'
import { getEmpList } from './api/emp'

const taskList = ref([])
const empList = ref([])
const loadingTask = ref(false)
const loadingEmp = ref(false)

const taskQuery = reactive({
  page: 1,
  pageSize: 20,
  taskCode: '',
  innerCode: '',
  status: ''
})

const selectedTaskId = ref(null)
const selectedTask = ref(null)
const selectedEmpId = ref(null)
const empKeyword = ref('')
const empRoleFilter = ref('all')

const rejectDialogVisible = ref(false)
const rejectForm = reactive({
  desc: ''
})

const statusMap = {
  1: '待处理',
  2: '进行中',
  3: '已取消',
  4: '已完成'
}

const unwrap = (resp) => (resp && typeof resp === 'object' && 'data' in resp ? resp.data : resp)
const errMsg = (e, fallback) => e?.response?.data?.message || e?.response?.data || e?.message || fallback
const getEmpId = (emp) => Number(emp?.userId ?? emp?.id)
const formatDateTime = (value) => {
  if (!value) return '-'
  const dateText = String(value).replace('T', ' ')
  return dateText.length >= 19 ? dateText.slice(0, 19) : dateText
}

const canAccept = computed(() => selectedTask.value?.taskStatus === 1)
const canReject = computed(() => {
  const status = selectedTask.value?.taskStatus
  return status === 1 || status === 2
})
const canComplete = computed(() => selectedTask.value?.taskStatus === 2)

const filteredEmpList = computed(() => {
  const keyword = empKeyword.value.trim()
  return empList.value.filter((emp) => {
    const roleName = emp.roleName || ''
    const rolePass =
      empRoleFilter.value === 'all' ||
      (empRoleFilter.value === 'repair' && roleName.includes('维修')) ||
      (empRoleFilter.value === 'operate' && (roleName.includes('运营') || roleName.includes('运维')))
    if (!rolePass) return false
    if (!keyword) return true
    return [emp.userName, emp.roleName, emp.regionName].some((v) => (v || '').includes(keyword))
  })
})

const selectedEmp = computed(() => empList.value.find((item) => getEmpId(item) === Number(selectedEmpId.value)) || null)

const loadTaskList = async () => {
  loadingTask.value = true
  try {
    const raw = await getTaskList(taskQuery)
    const data = unwrap(raw)
    const list = data?.currentPageRecords || data?.rows || data?.list || []
    taskList.value = Array.isArray(list) ? list : []

    if (!taskList.value.length) {
      selectedTaskId.value = null
      selectedTask.value = null
      return
    }

    const stillExists = taskList.value.some((item) => item.taskId === selectedTaskId.value)
    if (!stillExists) selectedTaskId.value = taskList.value[0].taskId
    await loadTaskDetail(selectedTaskId.value)
  } catch (error) {
    ElMessage.error(errMsg(error, '获取工单列表失败'))
  } finally {
    loadingTask.value = false
  }
}

const loadTaskDetail = async (taskId) => {
  if (!taskId) {
    selectedTask.value = null
    return
  }
  try {
    const raw = await getTaskDetail(taskId)
    selectedTask.value = unwrap(raw)
  } catch (error) {
    ElMessage.error(errMsg(error, '获取工单详情失败'))
  }
}

const loadEmpList = async () => {
  loadingEmp.value = true
  try {
    const raw = await getEmpList({ userName: '', role: '' })
    const data = unwrap(raw)
    const list = Array.isArray(data) ? data : data?.list || data?.rows || []
    empList.value = (Array.isArray(list) ? list : []).map((item) => ({
      ...item,
      userId: item.userId ?? item.id
    }))
    if (empList.value.length && !Number.isFinite(Number(selectedEmpId.value))) {
      selectedEmpId.value = getEmpId(empList.value[0])
    }
  } catch (error) {
    ElMessage.error(errMsg(error, '获取人员列表失败'))
  } finally {
    loadingEmp.value = false
  }
}

const pickTask = async (task) => {
  selectedTaskId.value = task.taskId
  await loadTaskDetail(task.taskId)
}

const selectEmp = (emp) => {
  selectedEmpId.value = getEmpId(emp)
}

const ensureSelection = () => {
  if (!selectedTask.value) {
    ElMessage.warning('请先选择工单')
    return false
  }
  if (!Number.isFinite(Number(selectedEmpId.value))) {
    ElMessage.warning('请先在右侧选择人员')
    return false
  }
  return true
}

const handleAccept = async () => {
  if (!ensureSelection()) return
  try {
    await acceptTask(selectedTask.value.taskId, Number(selectedEmpId.value))
    ElMessage.success('接收工单成功')
    await loadTaskList()
  } catch (error) {
    ElMessage.error(errMsg(error, '接收工单失败'))
  }
}

const handleComplete = async () => {
  if (!ensureSelection()) return
  try {
    await completeTask(selectedTask.value.taskId, Number(selectedEmpId.value))
    ElMessage.success('完成工单成功')
    await loadTaskList()
  } catch (error) {
    ElMessage.error(errMsg(error, '完成工单失败'))
  }
}

const openRejectDialog = () => {
  if (!ensureSelection()) return
  rejectDialogVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.desc.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  try {
    await rejectTask(selectedTask.value.taskId, rejectForm.desc, Number(selectedEmpId.value))
    ElMessage.success('拒绝工单成功')
    rejectDialogVisible.value = false
    rejectForm.desc = ''
    await loadTaskList()
  } catch (error) {
    ElMessage.error(errMsg(error, '拒绝工单失败'))
  }
}

onMounted(async () => {
  await Promise.all([loadTaskList(), loadEmpList()])
})
</script>

<template>
  <div class="page">
    <div class="left">
      <div class="panel">
        <div class="panel-title">工单列表</div>
        <div class="filter-row">
          <el-input v-model="taskQuery.taskCode" placeholder="工单编号" clearable />
          <el-input v-model="taskQuery.innerCode" placeholder="设备编号" clearable />
          <el-select v-model="taskQuery.status" placeholder="状态" clearable>
            <el-option :value="1" label="待处理" />
            <el-option :value="2" label="进行中" />
            <el-option :value="3" label="已取消" />
            <el-option :value="4" label="已完成" />
          </el-select>
          <el-button type="primary" @click="loadTaskList">查询</el-button>
        </div>

        <div v-loading="loadingTask" class="task-list">
          <div
            v-for="task in taskList"
            :key="task.taskId"
            class="task-item"
            :class="{ active: selectedTaskId === task.taskId }"
            @click="pickTask(task)"
          >
            <div class="task-main">{{ task.taskCode }}</div>
            <div class="task-sub">
              <span class="task-hint">设备 {{ task.innerCode }}</span>
              <span class="task-hint">状态 {{ statusMap[task.taskStatus] || '-' }}</span>
            </div>
            <div class="task-time">{{ formatDateTime(task.updateTime || task.createTime) }}</div>
          </div>
        </div>
      </div>

      <div class="panel detail-panel">
        <div class="panel-title">工单详情</div>
        <div v-if="selectedTask" class="detail-grid">
          <div><span>工单编号:</span>{{ selectedTask.taskCode }}</div>
          <div><span>设备编号:</span>{{ selectedTask.innerCode }}</div>
          <div><span>工单类型:</span>{{ selectedTask.taskType?.typeName || '-' }}</div>
          <div><span>工单状态:</span>{{ statusMap[selectedTask.taskStatus] || '-' }}</div>
          <div><span>执行人:</span>{{ selectedTask.userName || '-' }}</div>
          <div><span>区域ID:</span>{{ selectedTask.regionId || '-' }}</div>
          <div><span>地址:</span>{{ selectedTask.addr || '-' }}</div>
          <div><span>描述:</span>{{ selectedTask.desc || '-' }}</div>
          <div><span>创建时间:</span>{{ formatDateTime(selectedTask.createTime) }}</div>
          <div><span>更新时间:</span>{{ formatDateTime(selectedTask.updateTime) }}</div>
        </div>
        <div v-else class="empty">请先选择工单</div>

        <div class="actions">
          <el-tag v-if="selectedEmp">当前人员: {{ selectedEmp.userName }}</el-tag>
          <el-button type="success" :disabled="!canAccept" @click="handleAccept">接收工单</el-button>
          <el-button type="primary" :disabled="!canComplete" @click="handleComplete">完成工单</el-button>
          <el-button type="danger" :disabled="!canReject" @click="openRejectDialog">拒绝工单</el-button>
        </div>
      </div>
    </div>

    <div class="right panel">
      <div class="panel-title">人员列表</div>
      <el-segmented
        v-model="empRoleFilter"
        :options="[
          { label: '全部', value: 'all' },
          { label: '维修人员', value: 'repair' },
          { label: '运营人员', value: 'operate' }
        ]"
      />
      <el-input v-model="empKeyword" placeholder="搜索姓名/角色/区域" clearable />
      <div v-loading="loadingEmp" class="emp-list">
        <div
          v-for="emp in filteredEmpList"
          :key="getEmpId(emp)"
          class="emp-item"
          :class="{ 'emp-item--selected': Number(selectedEmpId) === getEmpId(emp) }"
          @click="selectEmp(emp)"
        >
          <div class="emp-name">{{ emp.userName }}</div>
          <div class="emp-sub">{{ emp.roleName }} | {{ emp.regionName }}</div>
        </div>
      </div>
    </div>

    <el-dialog v-model="rejectDialogVisible" title="拒绝工单" width="420px">
      <el-input v-model="rejectForm.desc" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReject">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  height: 100vh;
  padding: 16px;
  background:
    radial-gradient(1200px 500px at 5% -10%, rgba(59, 130, 246, 0.16), transparent 60%),
    radial-gradient(900px 500px at 95% 0%, rgba(16, 185, 129, 0.12), transparent 60%),
    #f3f6fb;
  font-size: 14px;
}

.left {
  display: grid;
  grid-template-rows: 1fr 1fr;
  gap: 16px;
  min-height: 0;
}

.panel {
  background: #ffffff;
  border-radius: 14px;
  padding: 16px;
  box-shadow: 0 12px 30px rgba(31, 35, 41, 0.08);
  min-height: 0;
  border: 1px solid #e9eef8;
  backdrop-filter: blur(2px);
  color: #0f172a;
}

.panel-title {
  font-weight: 700;
  font-size: 18px;
  margin-bottom: 14px;
  letter-spacing: 0.2px;
  color: #0f172a;
}

.filter-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(120px, 1fr)) auto;
  gap: 8px;
  margin-bottom: 10px;
}

.task-list,
.emp-list {
  overflow: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 100%;
  padding-right: 2px;
}

.task-item,
.emp-item {
  border: 1px solid #dbe4f0;
  border-radius: 10px;
  padding: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  overflow: hidden;
  background: #ffffff;
  color: #0f172a;
}

.task-item:hover,
.emp-item:hover {
  border-color: #60a5fa;
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.14);
}

.task-item.active,
.emp-item--selected {
  border-color: #1d4ed8;
  background: #eaf2ff;
  box-shadow: inset 0 0 0 1px rgba(29, 78, 216, 0.15);
}

.task-main,
.emp-name {
  font-weight: 600;
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #0b1220;
}

.task-sub,
.emp-sub {
  margin-top: 6px;
  color: #334155;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.task-sub {
  display: flex;
  gap: 12px;
}

.task-hint {
  color: #64748b;
  font-size: 13px;
}

.task-item.active .task-hint {
  color: #334155;
}

.task-time {
  margin-top: 6px;
  color: #475569;
  font-size: 13px;
}

.detail-panel {
  display: flex;
  flex-direction: column;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(180px, 1fr));
  gap: 8px 14px;
  flex: 1;
  overflow: auto;
}

.detail-grid > div {
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.detail-grid span {
  color: #334155;
  margin-right: 6px;
}

.empty {
  color: #475569;
  flex: 1;
}

.actions {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #eef2ff;
}

.right {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.right :deep(.el-segmented) {
  width: 100%;
}

.right :deep(.el-segmented__item) {
  color: #0f172a;
}

.right :deep(.el-segmented__item.is-selected) {
  color: #0b3ba7;
  font-weight: 600;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner),
:deep(.el-select__selected-item),
:deep(.el-select-dropdown__item) {
  color: #0f172a !important;
}

.panel,
.task-item,
.emp-item {
  animation: fadeInUp 0.22s ease;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(4px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 1100px) {
  .page {
    grid-template-columns: 1fr;
    height: auto;
  }

  .left {
    grid-template-rows: auto auto;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
