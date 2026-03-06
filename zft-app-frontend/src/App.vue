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
  1: { label: '待处理', type: 'warning' },
  2: { label: '进行中', type: 'primary' },
  3: { label: '已取消', type: 'danger' },
  4: { label: '已完成', type: 'success' }
}

const taskTypeMap = {
  1: { label: '投放工单', type: 'danger' },
  2: { label: '补货工单', type: 'success' },
  3: { label: '维修工单', type: 'warning' },
  4: { label: '撤机工单', type: 'info' }
}

const statusOptions = [
  { value: '', label: '全部' },
  { value: 1, label: '待处理' },
  { value: 2, label: '进行中' },
  { value: 3, label: '已取消' },
  { value: 4, label: '已完成' }
]

const roleOptions = [
  { label: '全部', value: 'all' },
  { label: '维修人员', value: 'repair' },
  { label: '运营人员', value: 'operate' }
]

const unwrap = (resp) => (resp && typeof resp === 'object' && 'data' in resp ? resp.data : resp)
const errMsg = (e, fallback) => e?.response?.data?.message || e?.response?.data || e?.message || fallback
const getEmpId = (emp) => Number(emp?.userId ?? emp?.id)
const formatDateTime = (value) => {
  if (!value) return '-'
  const dateText = String(value).replace('T', ' ')
  return dateText.length >= 19 ? dateText.slice(0, 19) : dateText
}

const canReject = computed(() => {
  const status = selectedTask.value?.taskStatus
  return (status === 1 || status === 2) && hasOperatorSelected.value
})
const canComplete = computed(() => selectedTask.value?.taskStatus === 2 && hasOperatorSelected.value)
const hasOperatorSelected = computed(() => Number.isFinite(Number(selectedEmpId.value)))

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

const getStatusInfo = (status) => statusMap[status] || { label: '-', type: 'info' }

const getTaskTypeInfo = (typeId) => taskTypeMap[typeId] || { label: '-', type: 'info' }

const canAccept = computed(() => {
  return selectedTask.value?.taskStatus === 1 && hasOperatorSelected.value
})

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
  if (!hasOperatorSelected.value) {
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

const handleReset = () => {
  taskQuery.taskCode = ''
  taskQuery.innerCode = ''
  taskQuery.status = ''
  taskQuery.page = 1
  loadTaskList()
}

onMounted(async () => {
  await Promise.all([loadTaskList(), loadEmpList()])
})
</script>

<template>
  <div class="page-container">
    <div class="task-list-card card">
      <div class="card-header">
        <h3 class="card-title">工单列表</h3>
      </div>
      
      <div class="filter-section">
        <div class="filter-row">
          <el-input 
            v-model="taskQuery.taskCode" 
            placeholder="工单编号" 
            clearable 
            class="filter-input"
          />
          <el-input 
            v-model="taskQuery.innerCode" 
            placeholder="设备编号" 
            clearable 
            class="filter-input"
          />
          <el-select 
            v-model="taskQuery.status" 
            placeholder="状态" 
            clearable 
            class="filter-select"
          >
            <el-option 
              v-for="item in statusOptions" 
              :key="item.value" 
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </div>
        <div class="filter-actions">
          <el-button type="primary" @click="loadTaskList">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <div v-loading="loadingTask" class="task-list">
        <div
          v-for="task in taskList"
          :key="task.taskId"
          class="task-item"
          :class="{ active: selectedTaskId === task.taskId }"
          @click="pickTask(task)"
        >
          <div class="task-header">
            <span class="task-code">{{ task.taskCode }}</span>
            <div class="task-tags">
              <el-tag :type="getTaskTypeInfo(task.productTypeId).type" size="small">
                {{ getTaskTypeInfo(task.productTypeId).label }}
              </el-tag>
              <el-tag :type="getStatusInfo(task.taskStatus).type" size="small">
                {{ getStatusInfo(task.taskStatus).label }}
              </el-tag>
            </div>
          </div>
          <div class="task-info">
            <span class="task-info-item">设备: {{ task.innerCode }}</span>
          </div>
          <div class="task-time">{{ formatDateTime(task.updateTime || task.createTime) }}</div>
        </div>
        <div v-if="!taskList.length && !loadingTask" class="empty-tip">暂无工单数据</div>
      </div>
    </div>

    <div class="task-detail-card card">
      <div class="card-header">
        <h3 class="card-title">工单详情</h3>
      </div>
      
      <div v-if="selectedTask" class="detail-content">
        <div class="detail-header">
          <div class="detail-title">
            <span class="task-code-large">{{ selectedTask.taskCode }}</span>
            <el-tag :type="getTaskTypeInfo(selectedTask.productTypeId).type" size="large">
              {{ getTaskTypeInfo(selectedTask.productTypeId).label }}
            </el-tag>
            <el-tag :type="getStatusInfo(selectedTask.taskStatus).type" size="large">
              {{ getStatusInfo(selectedTask.taskStatus).label }}
            </el-tag>
          </div>
        </div>
        <div class="detail-kpi-row">
          <div class="kpi-card">
            <span class="kpi-label">设备编号</span>
            <span class="kpi-value">{{ selectedTask.innerCode || '-' }}</span>
          </div>
          <div class="kpi-card">
            <span class="kpi-label">执行人</span>
            <span class="kpi-value">{{ selectedTask.userName || '-' }}</span>
          </div>
          <div class="kpi-card">
            <span class="kpi-label">区域</span>
            <span class="kpi-value">{{ selectedTask.regionId || '-' }}</span>
          </div>
        </div>

        <div class="detail-grid">
          <div class="detail-panel">
            <div class="panel-title">时间信息</div>
            <div class="detail-item">
              <span class="label">创建时间</span>
              <span class="value">{{ formatDateTime(selectedTask.createTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">更新时间</span>
              <span class="value">{{ formatDateTime(selectedTask.updateTime) }}</span>
            </div>
          </div>
          <div class="detail-panel">
            <div class="panel-title">其他信息</div>
            <div class="detail-item">
              <span class="label">指派人ID</span>
              <span class="value">{{ selectedTask.assignorId || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">工单ID</span>
              <span class="value">{{ selectedTask.taskId || '-' }}</span>
            </div>
          </div>
          <div class="detail-item full-width detail-block">
            <span class="label">地址</span>
            <span class="value address">{{ selectedTask.addr || '-' }}</span>
          </div>
          <div class="detail-item full-width detail-block">
            <span class="label">描述</span>
            <span class="value description">{{ selectedTask.desc || '-' }}</span>
          </div>
        </div>

        <div class="operation-section">
          <div class="current-person" v-if="selectedEmp">
            <span class="label">当前人员:</span>
            <el-tag type="primary">{{ selectedEmp.userName }}</el-tag>
          </div>
          <div class="operation-buttons">
            <el-button type="success" :disabled="!canAccept" @click="handleAccept">
              接收工单
            </el-button>
            <el-button type="primary" :disabled="!canComplete" @click="handleComplete">
              完成工单
            </el-button>
            <el-button type="danger" :disabled="!canReject" @click="openRejectDialog">
              拒绝工单
            </el-button>
          </div>
        </div>
      </div>
      <div v-else class="empty-tip">请先选择工单</div>
    </div>

    <div class="emp-list-card card">
      <div class="card-header">
        <h3 class="card-title">人员列表</h3>
      </div>
      
      <div class="emp-filter">
        <el-segmented v-model="empRoleFilter" :options="roleOptions" />
        <el-input v-model="empKeyword" placeholder="搜索姓名/角色/区域" clearable class="emp-search" />
      </div>

      <div v-loading="loadingEmp" class="emp-list">
        <div
          v-for="emp in filteredEmpList"
          :key="getEmpId(emp)"
          class="emp-item"
          :class="{ 'emp-item--selected': Number(selectedEmpId) === getEmpId(emp) }"
          @click="selectEmp(emp)"
        >
          <div class="emp-header">
            <span class="emp-name">{{ emp.userName }}</span>
            <el-tag :type="(emp.roleName || '').includes('维修') ? 'danger' : 'success'" size="small">
              {{ emp.roleName }}
            </el-tag>
          </div>
          <div class="emp-sub">{{ emp.regionName }}</div>
        </div>
        <div v-if="!filteredEmpList.length && !loadingEmp" class="empty-tip">暂无人员数据</div>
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
.page-container {
  display: grid;
  grid-template-columns: 1fr 1.2fr 0.8fr;
  gap: 16px;
  height: 100vh;
  padding: 16px;
  background: #f5f7fa;
  box-sizing: border-box;
}

.card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.card-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.card-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-section {
  margin-bottom: 16px;
}

.filter-row {
  display: grid;
  grid-template-columns: 1fr 1fr 100px;
  gap: 10px;
  margin-bottom: 10px;
}

.filter-actions {
  display: flex;
  gap: 8px;
}

.filter-input,
.filter-select {
  width: 100%;
}

.task-list,
.emp-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.task-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #fafafa;
}

.task-item:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.task-item.active {
  border-color: #409eff;
  background: #ecf5ff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-tags {
  display: flex;
  gap: 4px;
}

.task-code {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.task-info {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 6px;
}

.task-info-item {
  font-size: 13px;
  color: #606266;
}

.task-time {
  font-size: 12px;
  color: #909399;
}

.detail-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.detail-header {
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 16px;
}

.detail-title {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.task-code-large {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.detail-kpi-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 12px;
}

.kpi-card {
  border: 1px solid #e9eef6;
  border-radius: 10px;
  padding: 10px 12px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.kpi-label {
  font-size: 12px;
  color: #909399;
}

.kpi-value {
  font-size: 14px;
  color: #303133;
  font-weight: 600;
}

.detail-grid {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  overflow-y: auto;
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-panel {
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 12px;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.panel-title {
  font-size: 13px;
  color: #409eff;
  font-weight: 600;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-block {
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 10px 12px;
  background: #fafbfd;
}

.detail-item .label {
  font-size: 13px;
  color: #909399;
}

.detail-item .value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.detail-item .value.address {
  color: #606266;
}

.detail-item .value.description {
  color: #909399;
  font-weight: 400;
  line-height: 1.6;
}

.operation-section {
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.current-person {
  display: flex;
  align-items: center;
  gap: 8px;
}

.current-person .label {
  font-size: 14px;
  color: #606266;
}

.operation-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.emp-filter {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.emp-search {
  width: 100%;
}

.emp-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #fafafa;
}

.emp-item:hover {
  border-color: #67c23a;
  background: #f0f9eb;
}

.emp-item--selected {
  border-color: #67c23a;
  background: #f0f9eb;
  box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.2);
}

.emp-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.emp-name {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.emp-sub {
  font-size: 12px;
  color: #909399;
}

.empty-tip {
  text-align: center;
  color: #909399;
  padding: 40px 0;
  font-size: 14px;
}

@media (max-width: 1200px) {
  .page-container {
    grid-template-columns: 1fr 1fr;
    grid-template-rows: 1fr 1fr;
    height: auto;
    min-height: 100vh;
  }
  
  .emp-list-card {
    grid-column: 1 / -1;
  }
}

@media (max-width: 768px) {
  .page-container {
    grid-template-columns: 1fr;
  }

  .detail-kpi-row {
    grid-template-columns: 1fr;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
