<template>
  <div id="chartTop" ref="EcharRef" class="monitorContainer"></div>
</template>
<script setup>
import * as echarts from 'echarts';
import { ref, onMounted, nextTick, watch, onBeforeUnmount } from 'vue';
const EcharRef = ref(null);
const props = defineProps({
  chartOption: {
    type: Object,
    default: () => ({}),
  },
});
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
  const chartDom = document.getElementById('chartTop');
  if (!chartDom) return;
  if (!myChart.value) {
    myChart.value = echarts.init(chartDom);
  }
  let option = null;
  nextTick(() => {
    setTimeout(() => {
      option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}<br />总占比：{d}%',
          backgroundColor: '#FFFFFF',
          borderColor: '#eef3f8',
          borderWidth: 1,
          textStyle: {
            color: '#8C8C8C',
          },
          padding: 12,
        },
        label: {
          formatter: ['{name|{b}}', '{percentage|{d}%}'].join('\n'),
          rich: {
            name: {
              color: '#333333',
              fontWeight: 'bolder',
              align: 'left',
            },
            percentage: {
              color: '#000000',
              lineHeight: 15,
              align: 'left',
            },
          },
        },
        labelLine: {
          lineStyle: {
            color: '#BFBFBF',
          },
        },
        series: [
          {
            type: 'pie',
            roseType: 'radius',
            radius: [33, 100],
            center: ['50%', '50%'],
            data: props.chartOption.seriesData || [],
            animationEasing: 'cubicInOut',
            animationDuration: 2600,
            animationDurationUpdate: 800,
          },
        ],
        color: ['#85A7FF', '#99EBBD', '#FFB18B', '#C6EBFF', '#BECCE6'],
      };
      myChart.value.setOption(option);
    }, 10);
  });
};
watch(
  () => props.chartOption,
  () => {
    setOption();
  },
  { deep: true }
);
</script>
