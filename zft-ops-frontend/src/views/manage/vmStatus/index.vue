<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="设备编号" prop="innerCode">
        <el-input v-model="queryParams.innerCode" placeholder="请输入设备编号" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>


    <el-table v-loading="loading" :data="vmList" @selection-change="handleSelectionChange">
      <el-table-column label="序号" type="index" width="55" align="center" />
      <el-table-column label="设备编号" align="center" prop="innerCode" />
      <el-table-column label="设备型号" align="center" prop="vmTypeId">
        <template #default="scope">
          <div v-for="item in vmTypeList" :key="item.id">
            <!-- 如果当前行数据中的vmTypeId等于item.id，则显示item.name -->
            <span v-if="item.id === scope.row.vmTypeId">{{ item.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="详细地址" align="left" prop="addr" show-overflow-tooltip />
      <el-table-column label="运营状态" align="center" prop="vmStatus">
        <template #default="scope">
          <dict-tag :options="vm_status" :value="scope.row.vmStatus" />
        </template>
      </el-table-column>
      <el-table-column label="设备状态" align="center" prop="runningStatus">
        <template #default="scope">
          {{ scope.row.runningStatus !== null ? ((JSON.parse(scope.row.runningStatus)).status === true ? '在线' : '异常') :
            '异常' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" @click="getVmInfo(scope.row)" v-hasPermi="['manage:vm:query']">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 查看设备详情对话款 -->
    <el-dialog :title="title" v-model="open" width="600px" append-to-body class="device-detail-dialog">
      <div class="device-detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="设备编号" width="120px">
            <span class="detail-value">{{ form.innerCode }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="设备型号" width="120px">
            <span class="detail-value">{{ getVmTypeName(form.vmTypeId) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="设备容量" width="120px">
            <span class="detail-value">{{ form.channelMaxCapacity }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="点位" width="120px">
            <span class="detail-value">{{ getNodeName(form.nodeId) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="详细地址" width="120px">
            <span class="detail-value">{{ form.addr }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="区域" width="120px">
            <span class="detail-value">{{ getRegionName(form.regionId) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="合作商" width="120px">
            <span class="detail-value">{{ getPartnerName(form.partnerId) }}</span>
          </el-descriptions-item>
          <!-- <el-descriptions-item label="业务类型" width="120px">
            <dict-tag :options="vm_business_type" :value="form.businessType" />
          </el-descriptions-item> -->
          <el-descriptions-item label="设备状态" width="120px">
            <dict-tag :options="vm_status" :value="form.vmStatus" />
          </el-descriptions-item>
          <el-descriptions-item label="最后供货时间" width="120px">
            <span class="detail-value">{{ form.lastSupplyTime ? parseTime(form.lastSupplyTime, '{y}-{m}-{d} {h}:{i}:{s}') : '' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Vm">
import { listVm, getVm, delVm, addVm, updateVm } from '@/api/manage/vm'
import { listVmType } from '@/api/manage/vmType'
import { listPartner } from '@/api/manage/partner'
import { listNode } from '@/api/manage/node'
import { listRegion } from '@/api/manage/region'
import { loadAllParams } from '@/api/page'
import { onMounted } from 'vue'

const { proxy } = getCurrentInstance();
const { vm_status, vm_business_type } = proxy.useDict('vm_status', 'vm_business_type');

const vmList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    innerCode: null,
    nodeId: null,
    businessType: null,
    regionId: null,
    partnerId: null,
    vmTypeId: null,
    clientId: null,
    policyId: null,
  },
  rules: {
    nodeId: [
      { required: true, message: "点位Id不能为空", trigger: "blur" }
    ],
    vmTypeId: [
      { required: true, message: "设备型号不能为空", trigger: "blur" }
    ],
    vmStatus: [
      { required: true, message: "设备状态，0:未投放;1-运营;3-撤机不能为空", trigger: "change" }
    ],
  }
});

const { queryParams, form, rules } = toRefs(data);

// 辅助函数：根据ID获取关联数据的名称
const getVmTypeName = (id) => {
  const vmType = vmTypeList.value.find(item => item.id === id);
  return vmType ? vmType.name : '';
};

const getNodeName = (id) => {
  const node = nodeList.value.find(item => item.id === id);
  return node ? node.nodeName : '';
};

const getRegionName = (id) => {
  const region = regionList.value.find(item => item.id === id);
  return region ? region.regionName : '';
};

const getPartnerName = (id) => {
  const partner = partnerList.value.find(item => item.id === id);
  return partner ? partner.partnerName : '';
};

/** 查询设备管理列表 */
function getList() {
  loading.value = true;
  listVm(queryParams.value).then(response => {
    vmList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    innerCode: null,
    channelMaxCapacity: null,
    nodeId: null,
    addr: null,
    lastSupplyTime: null,
    businessType: null,
    regionId: null,
    partnerId: null,
    vmTypeId: null,
    vmStatus: null,
    runningStatus: null,
    longitudes: null,
    latitude: null,
    clientId: null,
    policyId: null,
    createTime: null,
    updateTime: null
  };
  proxy.resetForm("vmRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加设备管理";
}

/** 修改按钮操作 */
function getVmInfo(row) {
  reset();
  const _id = row.id || ids.value
  getVm(_id).then(response => {
    form.value = response.data;
    open.value = true;
    title.value = "设备详情";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["vmRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateVm(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addVm(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal.confirm('是否确认删除设备管理编号为"' + _ids + '"的数据项？').then(function () {
    return delVm(_ids);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => { });
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('manage/vm/export', {
    ...queryParams.value
  }, `vm_${new Date().getTime()}.xlsx`)
}

// 查询设备类型列表
const vmTypeList = ref([])
const getVmTypeList = async () => {
  const res = await listVmType(loadAllParams)
  vmTypeList.value = res.rows
}

// 查询合作商列表
const partnerList = ref([])
const getPartnerList = async () => {
  const res = await listPartner(loadAllParams)
  partnerList.value = res.rows
}

// 查询点位列表
const nodeList = ref([])
const getNodeList = async () => {
  const res = await listNode(loadAllParams)
  nodeList.value = res.rows
}

// 查询区域列表
const regionList = ref([])
const getRegionList = async () => {
  const res = await listRegion(loadAllParams)
  regionList.value = res.rows
}

onMounted(() => {
  getVmTypeList()
  getPartnerList()
  getRegionList()
  getNodeList()
  getList()
})

// 添加parseTime函数
const parseTime = (time, cFormat) => {
  if (arguments.length === 0 || !time) {
    return null
  }
  const format = cFormat || '{y}-{m}-{d} {h}:{i}:{s}'
  let date
  if (typeof time === 'object') {
    date = time
  } else {
    if ((typeof time === 'string') && (/^[0-9]+$/.test(time))) {
      time = parseInt(time)
    } else if (typeof time === 'string') {
      time = time.replace(new RegExp(/-/gm), '/')
    }
    if ((typeof time === 'number') && (time.toString().length === 10)) {
      time = time * 1000
    }
    date = new Date(time)
  }
  const formatObj = {
    y: date.getFullYear(),
    m: date.getMonth() + 1,
    d: date.getDate(),
    h: date.getHours(),
    i: date.getMinutes(),
    s: date.getSeconds(),
    a: date.getDay()
  }
  const time_str = format.replace(/{(y|m|d|h|i|s|a)+}/g, (result, key) => {
    let value = formatObj[key]
    // Note: getDay() returns 0 on Sunday
    if (key === 'a') { return ['日', '一', '二', '三', '四', '五', '六'][value] }
    if (result.length > 0 && value < 10) {
      value = '0' + value
    }
    return value || 0
  })
  return time_str
}

</script>

<style lang="scss">
.device-detail-dialog {
  .el-dialog__body {
    padding: 20px;
  }

  .device-detail-content {
    max-height: 60vh;
    overflow-y: auto;

    .el-descriptions {
      .el-descriptions__label {
        background-color: #f5f7fa;
        font-weight: bold;
        color: #606266;
      }

      .el-descriptions__content {
        .detail-value {
          color: #303133;
          font-weight: normal;
        }

        .el-tag {
          margin-right: 4px;
        }
      }
    }
  }
}
</style>