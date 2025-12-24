<template>
  <div class="chart">
    <div id="chart" class="monitorContainer" :class="chartOption.xAxisData.length > 0 ? 'show' : 'hidden'" />
    <empty-data-chart :is-empty="chartOption.xAxisData.length === 0" />
  </div>
</template>
<script setup>
import * as echarts from 'echarts';
import { onMounted, ref, nextTick, watch, onBeforeUnmount } from 'vue';
import EmptyDataChart from '@/components/empty-data-chart/index.vue';
const props = defineProps({
  chartOption: {
    type: Object,
    default: () => { },
  },
});
const axisStyleColor1 = ref('#D9D9D9');
const axisStyleColor2 = ref('#999999');
const lineStyleColor = ref('#FF5757');
const areaStyleColor = new echarts.graphic.LinearGradient(0, 0, 0, 1, [
  { offset: 0, color: 'rgba(255, 87, 87, 0.5)' },
  { offset: 0.3, color: 'rgba(255, 169, 169, 0.3)' },
  { offset: 1, color: 'rgba(255, 169, 169, 0)' },
]);
const myChart = ref(null);
onMounted(() => {
  setOption();
});
onBeforeUnmount(() => {
  if (myChart.value) {
    myChart.value.dispose();
    myChart.value = null;
  }
});
const setOption = () => {
  const chartDom = document.getElementById('chart');
  if (!chartDom) return;
  if (!myChart.value) {
    myChart.value = echarts.init(chartDom);
  }
  let option = null;
  const grid = {
    left: '30',
    right: '33',
    top: '60',
    bottom: '5',
    containLabel: true,
  };
  nextTick(() => {
    setTimeout(() => {
      option = {
        title: {
          text: '销售额趋势图',
          left: 'center',
          top: '10',
          textStyle: {
            color: '#333333',
            fontWeight: 'bolder',
            fontSize: 14,
          },
        },
        grid: grid,
        xAxis: {
          type: 'category',
          data: props.chartOption.xAxisData,
          axisLine: {
            lineStyle: {
              color: axisStyleColor1.value,
            },
          },
          axisTick: {
            show: true,
            lineStyle: {
              color: axisStyleColor1.value,
            },
          },
          axisLabel: {
            align: 'center',
            color: axisStyleColor2.value,
          },
          boundaryGap: false,
        },
        yAxis: {
          type: 'value',
          name: props.chartOption.yAxisName,
          nameTextStyle: {
            color: axisStyleColor2.value,
          },
          axisLine: {
            show: false,
          },
          axisTick: {
            show: false,
          },
          axisLabel: {
            color: axisStyleColor2.value,
            formatter: function (value) {
              // 数据已在series中从分转换为元，直接格式化显示
              return '¥' + (value).toFixed(2);
            }
          },
          splitLine: {
            lineStyle: {
              color: axisStyleColor1.value,
            },
          },
        },
        series: getSeriesOption(),
        // TODO：细节调整
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            lineStyle: {
              color: axisStyleColor1.value,
              width: 2,
            },
          },
          formatter: function(params) {
            // 由于数据已经从分转换为元，直接显示即可
            return params[0].seriesName + '：' + (params[0].value).toFixed(2) + '<br />' + params[0].axisValue;
          },
          backgroundColor: '#FFFFFF',
          borderColor: '#eef3f8',
          borderWidth: 1,
          textStyle: {
            color: '#8C8C8C',
          },
          padding: 12,
        },
      };
      myChart.value.setOption(option);
    }, 10);
  });
};
const getSeriesOption = () => {
  return [
    {
      type: 'line',
      data: props.chartOption.seriesData.map(item => typeof item === 'number' ? item / 100 : item),
      smooth: true,
      lineStyle: {
        color: lineStyleColor.value,
        width: 3,
        shadowColor: 'rgba(222, 115, 127, 0.23)',
        shadowBlur: 10,
        shadowOffsetY: 8,
      },
      areaStyle: {
        color: areaStyleColor.value,
      },
    },
  ];
};
watch(
  () => props.chartOption,
  () => {
    setOption();
  },
  { deep: true }
);
</script>
