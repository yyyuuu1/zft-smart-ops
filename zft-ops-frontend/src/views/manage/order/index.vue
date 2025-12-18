<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="订单编号" prop="orderNo">
        <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" clearable style="width: 240px"
                  @keyup.enter="handleQuery"/>
      </el-form-item>
      <el-form-item label="设备编号" prop="innerCode">
        <el-input v-model="queryParams.innerCode" placeholder="请输入设备编号" clearable style="width: 240px"
                  @keyup.enter="handleQuery"/>
      </el-form-item>
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择订单状态" clearable style="width: 240px">
          <el-option v-for="dict in statusOptions" :key="dict.value" :label="dict.label" :value="dict.value"/>
        </el-select>
      </el-form-item>
      <!-- <el-form-item label="日期范围" prop="dateRange">
        <el-date-picker v-model="dateRange" value-format="YYYY-MM-DD" type="daterange" range-separator="-"
          start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px"></el-date-picker>
      </el-form-item> -->
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport"
                   v-hasPermi="['manage:order:export']">导出
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="序号" type="index" width="50" align="center"/>
      <el-table-column label="订单编号" align="center" prop="orderNo" show-overflow-tooltip="true"/>
      <el-table-column label="商品名称" align="center" prop="skuName"/>
      <el-table-column label="订单金额" align="center" prop="price">
        <template #default="scope">
          <span>{{ formatAmount(scope.row.price) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="设备编号" align="center" prop="innerCode"/>
      <el-table-column label="点位名称" align="center" prop="nodeName" show-overflow-tooltip="true"/>
      <el-table-column label="支付类型" align="center" prop="payType">
        <template #default="scope">
          <span>{{ getPayTypeText(scope.row.payType) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="status">
        <template #default="scope">
          <!-- :0-待支付;1-支付完成;2-出货成功;3-出货失败;4-已取消 -->
          <el-tag v-if="scope.row.status === 0 || scope.row.status === '0'" type="warning">待支付</el-tag>
          <el-tag v-else-if="scope.row.status === 1 || scope.row.status === '1'" type="success">支付完成</el-tag>
          <el-tag v-else-if="scope.row.status === 2 || scope.row.status === '2'" type="success">出货成功</el-tag>
          <el-tag v-else-if="scope.row.status === 3 || scope.row.status === '3'" type="danger">出货失败</el-tag>
          <el-tag v-else-if="scope.row.status === 4 || scope.row.status === '4'" type="info">已取消</el-tag>
          <span v-else>{{ getOrderStatusText(scope.row.status) }}</span>
        </template>
      </el-table-column>

      <el-table-column label="订单日期" align="center">
        <template #default="scope">{{ scope.row.createTime }}</template>
      </el-table-column>

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" @click="handleUpdate(scope.row)"
                     v-hasPermi="['manage:order:edit']">查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize" @pagination="getList"/>

    <!-- 订单详情对话框 -->
    <el-dialog :title="title" v-model="open" width="700px" append-to-body @close="cancel" destroy-on-close>
      <el-form ref="orderRef" :model="form" label-width="120px" v-loading="loading">
        <el-row>
          <el-col :span="12">
            <el-form-item label="订单编号" prop="orderNo">
              <span>{{ form.orderNo }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="第三方单号" prop="thirdNo">
              <span>{{ form.thirdNo || '无' }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="订单状态" prop="status">
              <el-tag v-if="form.status === 0 || form.status === '0'" type="warning">待支付</el-tag>
              <el-tag v-else-if="form.status === 1 || form.status === '1'" type="success">支付完成</el-tag>
              <el-tag v-else-if="form.status === 2 || form.status === '2'" type="success">出货成功</el-tag>
              <el-tag v-else-if="form.status === 3 || form.status === '3'" type="danger">出货失败</el-tag>
              <el-tag v-else-if="form.status === 4 || form.status === '4'" type="info">已取消</el-tag>
              <span v-else>{{ form.status === undefined ? '未知' : form.status }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支付状态" prop="payStatus">
              <el-tag v-if="form.payStatus === 0 || form.payStatus === '0'" type="warning">未支付</el-tag>
              <el-tag v-else-if="form.payStatus === 1 || form.payStatus === '1'" type="success">支付完成</el-tag>
              <el-tag v-else-if="form.payStatus === 2 || form.payStatus === '2'" type="info">退款中</el-tag>
              <el-tag v-else-if="form.payStatus === 3 || form.payStatus === '3'" type="info">退款完成</el-tag>
              <span v-else>{{ form.payStatus === undefined ? '未知' : form.payStatus }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="设备编号" prop="innerCode">
              <span>{{ form.innerCode }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="skuName">
              <span>{{ form.skuName }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- <el-row>
          <el-col :span="12">
            <el-form-item label="商品ID" prop="skuId">
              <span>{{ form.skuId }}</span>
            </el-form-item>
          </el-col>
        </el-row> -->
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品金额" prop="price">
              <span>{{ form.price ? (form.price / 100).toFixed(2) + '元' : '' }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支付金额" prop="amount">
              <span>{{ form.amount ? (form.amount / 100).toFixed(2) + '元' : '' }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="支付类型" prop="payType">
              <span v-if="form.payType === '1'">支付宝</span>
              <span v-else-if="form.payType === '2'">微信</span>
              <span v-else>{{ form.payType }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="点位名称" prop="nodeName">
              <span>{{ form.nodeName }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- <el-row>
          <el-col :span="12">
            <el-form-item label="区域名称" prop="regionName">
              <span>{{ form.regionName }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="区域ID" prop="regionId">
              <span>{{ form.regionId }}</span>
            </el-form-item>
          </el-col>
        </el-row> -->
        <el-row>
          <el-col :span="12">
            <el-form-item label="创建时间" prop="createTime">
              <span>{{ form.createTime }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="更新时间" prop="updateTime">
              <span>{{ form.updateTime }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="点位地址" prop="addr">
              <span>{{ form.addr }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.status !== undefined && (form.status === 4 || form.status === '4')">
            <el-form-item label="取消原因" prop="cancelDesc">
              <span>{{ form.cancelDesc || '无' }}</span>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Order">
import {listOrder, getOrder} from "@/api/manage/order";
import {ElMessage} from "element-plus";

const {proxy} = getCurrentInstance();

const orderList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const dateRange = ref([]);

// 订单状态选项
const statusOptions = [
  {value: '0', label: '待支付'},
  {value: '1', label: '支付完成'},
  {value: '2', label: '出货成功'},
  {value: '3', label: '出货失败'},
  {value: '4', label: '已取消'}
];

// 支付类型选项
const payTypeOptions = [
  {value: '1', label: '支付宝'},
  {value: '2', label: '微信'}
];

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderNo: null,
    innerCode: null,
    status: null,
    beginTime: null,
    endTime: null,
  },
  rules: {}
});

const {queryParams, form, rules} = toRefs(data);

/** 查询订单管理列表 */
const getList = () => {
  loading.value = true;
  // 处理日期范围参数
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.value.beginTime = dateRange.value[0];
    queryParams.value.endTime = dateRange.value[1];
  } else {
    queryParams.value.beginTime = null;
    queryParams.value.endTime = null;
  }

  listOrder(queryParams.value).then(response => {
    orderList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
};

// 取消按钮
const cancel = () => {
  open.value = false;
  reset();
};

// 表单重置
const reset = () => {
  form.value = {
    id: null,
    orderNo: null,
    innerCode: null,
    channelCode: null,
    skuName: null,
    status: null,
    payStatus: null,
    price: null,
    payPrice: null,
    thirdNo: null,
    addr: null,
    nodeName: null,
    nodeId: null,
    regionName: null,
    regionId: null,
    createTime: null,
    updateTime: null,
    cancelDesc: null,
    bill: null,
    amount: null,
    skuId: null
  };
};

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.value.pageNum = 1;
  getList();
};

/** 重置按钮操作 */
const resetQuery = () => {
  dateRange.value = [];
  proxy.resetForm("queryRef");
  queryParams.value.orderNo = null;
  queryParams.value.innerCode = null;
  queryParams.value.status = null;
  handleQuery();
};

// 多选框选中数据
const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
};

/** 查看详情按钮操作 */
const handleUpdate = (row) => {
  reset();
  // 先打开对话框，再加载数据
  open.value = true;
  title.value = "订单详情";

  // 输出id值，检查类型和格式
  // console.log('订单ID:', row.id);
  // console.log('订单ID类型:', typeof row.id);

  // 确保id是数字类型
  // const orderId = Number(row.id);
  // console.log(row.id)
  // console.log('转换后的订单ID:', orderId);
  // console.log('转换后的订单ID类型:', typeof orderId);

  // 加载数据
  loading.value = true;
  getOrder(row.orderNo).then(response => {
    loading.value = false;
    if (response.data) {
      // 处理返回的数据
      form.value = {
        ...response.data,
        // 确保关键字段存在，避免undefined错误
        status: response.data.status !== undefined ? response.data.status : null,
        payStatus: response.data.payStatus !== undefined ? response.data.payStatus : null,
        // 确保其他可能为undefined的字段有默认值
        thirdNo: response.data.thirdNo || null,
        cancelDesc: response.data.cancelDesc || null,
        // 确保货道编号、合作商账单金额、区域名称、点位ID和区域ID这些字段有默认值
        channelCode: response.data.channelCode || '无',
        bill: response.data.bill || 0,
        regionName: response.data.regionName || '无',
        nodeId: response.data.nodeId || '无',
        regionId: response.data.regionId || '无'
      };
    } else {
      ElMessage.warning("未找到订单详情数据");
    }
  }).catch(error => {
    loading.value = false;
    console.error("获取订单详情失败:", error);
    ElMessage.error("获取订单详情失败");
  });
};

/** 导出按钮操作 */
const handleExport = () => {
  // 处理导出时的日期范围参数
  let params = {...queryParams.value};
  if (dateRange.value && dateRange.value.length === 2) {
    params.beginTime = dateRange.value[0];
    params.endTime = dateRange.value[1];
  }
  proxy.download('manage/order/export', params, `order_${new Date().getTime()}.xlsx`)
};

/** 获取订单状态文本 */
const getOrderStatusText = (status) => {
  const statusMap = {
    '0': '待支付',
    '1': '支付完成',
    '2': '出货成功',
    '3': '出货失败',
    '4': '已取消'
  };
  return statusMap[status] || status;
};

/** 格式化金额显示 */
const formatAmount = (amount) => {
  if (amount === undefined || amount === null) {
    return '';
  }
  return (amount / 100).toFixed(2) + '元';
};

/** 获取支付类型文本 */
const getPayTypeText = (payType) => {
  if (payType === '1') {
    return '支付宝';
  } else if (payType === '2') {
    return '微信';
  }
  return payType;
};

getList();
</script>