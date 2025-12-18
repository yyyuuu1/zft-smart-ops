<template>
  <div class="box home-user-task-stats bgc1">
    <div class="header">
      <div class="title">
        工单统计<span class="sub-title">{{ start }} ~ {{ end }}</span>
      </div>
    </div>
    <div v-if="userTaskStats.length" class="body">
      <div class="stats">
        <div class="item">
          <div class="num color1 text-shadow1">
            {{ dataSourceObj.totalCount }}
          </div>
          <div class="text color2">工单总数（个）</div>
        </div>
      </div>
      <div class="stats">
        <div class="item">
          <div class="num color1 text-shadow1">
            {{ dataSourceObj.completeWorkOrderCount }}
          </div>
          <div class="text color2">完成工单（个）</div>
        </div>
      </div>
      <div class="stats">
        <div class="item">
          <div class="num color1 text-shadow1">
            {{ dataSourceObj.doingWorkOrderCount }}
          </div>
          <div class="text color2">进行工单（个）</div>
        </div>
      </div>
      <div class="stats">
        <div class="item">
          <div class="num color1 text-shadow1">
            {{ dataSourceObj.cancelWorkOrderCount }}
          </div>
          <div class="text color2">取消工单（个）</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { getWorkOrderStatistics } from '@/api/manage/dashboard';
import { onMounted, ref } from 'vue';
import dayjs from 'dayjs';

// 定义变量
// const repair = ref(false);
// const orderCountNum = ref(0);
// const orderAmountNum = ref(0);
const start = dayjs().startOf('month').format('YYYY.MM.DD');
const end = dayjs().endOf('day').format('YYYY.MM.DD');
const dataSourceObj = ref({
  totalCount: 0,
  completeWorkOrderCount: 0,
  doingWorkOrderCount: 0,
  cancelWorkOrderCount: 0
});
const userTaskStats = ref([
  {
    total: 6,
    completedTotal: 4,
    cancelTotal: 1,
    progressTotal: 1,
    workerCount: 16,
    repair: false,
    date: null,
  },
  {
    total: 6,
    completedTotal: 4,
    cancelTotal: 1,
    progressTotal: 1,
    workerCount: 12,
    repair: true,
    date: null,
  },
]);

// 定义方法
// const orderCount = () => {
//   const month = {
//     start: dayjs().startOf('month').format('YYYY-MM-DD HH:mm:ss'),
//     end: dayjs().endOf('day').format('YYYY-MM-DD HH:mm:ss'),
//   };
// };

// 获取工单统计数据
const getWorkOrderStatisticsData = async () => {
  const res = await getWorkOrderStatistics({
    startTime: dayjs().startOf('month').format('YYYY-MM-DD HH:mm:ss'),
    endTime: dayjs().endOf('day').format('YYYY-MM-DD HH:mm:ss'),
  })
  if (res.code === 200) {
    const { workOrderCount, completeWorkOrderCount, doingWorkOrderCount, cancelWorkOrderCount } = res.data
    // 在setup中访问ref定义的对象需要通过.value来访问
    // 在模板template中直接访问ref定义的对象不需要通过.value来访问
    dataSourceObj.value.totalCount = workOrderCount
    dataSourceObj.value.completeWorkOrderCount = completeWorkOrderCount
    dataSourceObj.value.doingWorkOrderCount = doingWorkOrderCount
    dataSourceObj.value.cancelWorkOrderCount = cancelWorkOrderCount
  }
}

// 页面挂载的时候就调用接口获取数据
onMounted(() => {
  // 获取工单统计的数据
  getWorkOrderStatisticsData()
})
</script>

<style lang="scss" scoped>
// TODO: 首页、人效统计、对账统计样式抽出组件
.home-user-task-stats {
  display: flex;
  flex-direction: column;
  height: calc((100vh - 120px) * 0.2);
  min-height: 166px;
  background: #E9F3FF;
  border-radius: 20px;

  .body {
    flex: 1;
    display: flex;

    .stats {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;

      .item {
        display: inline-flex; // 关键点
        flex-direction: column;

        .num {
          height: 50px;
          font-size: 36px;
          font-family: PingFangSC-Semibold, PingFang SC;
          font-weight: 600;
          line-height: 50px;
          text-shadow: 2px 4px 7px rgba(85, 132, 255, 0.5);
        }

        .text {
          height: 17px;
          margin-top: 3px;
          font-size: 12px;
          font-family: PingFangSC-Regular, PingFang SC;
          font-weight: 400;
          color: #91a7dc;
          line-height: 17px;
        }

        .color1 {
          color: #072074;
        }

        .color2 {
          color: #91a7dc;
        }

        .color3 {
          color: #ff5757;
        }

        .color4 {
          color: #de9690;
        }

        .text-shadow1 {
          text-shadow: 2px 4px 7px rgba(85, 132, 255, 0.5);
        }

        .text-shadow2 {
          text-shadow: 2px 4px 7px rgba(255, 99, 85, 0.5);
        }
      }
    }
  }
}

.bgc1 {
  background: #E9F3FF;
  background-image: url('@/assets/images/circle.png'), url('@/assets/images/task.png');
  background-repeat: no-repeat, no-repeat;
  background-position: 0 0, calc(100% - 12px) 100%;

}

.bgc2 {
  background: #FBEFE8 url('@/assets/images/sale.png') no-repeat calc(100% - 12px) 100%;
}
</style>
