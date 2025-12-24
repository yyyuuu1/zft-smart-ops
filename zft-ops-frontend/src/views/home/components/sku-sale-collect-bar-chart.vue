<template>
  <div class="chart">
    <div id="chartId" ref="EcharRef" class="monitorContainer"></div>
  </div>

</template>
<script setup>
import * as echarts from 'echarts';
import { onMounted, ref, nextTick, watch, onBeforeUnmount } from 'vue';
const props = defineProps({
  chartOption: {
    type: Object,
    default: () => { },
  },
});
// 坐标轴的颜色
const axisColor = ref('#D9D9D9');
const axisColor2 = ref('#999999');
// 柱条的颜色
const itemStyleColor = ref('#91B0FF');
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
  const chartDom = document.getElementById('chartId')
  if (!chartDom) return
  if (!myChart.value) {
    myChart.value = echarts.init(chartDom)
  }
  let option = null
  const grid = {
    left: '33',
    right: '30',
    top: '60',
    bottom: '5',
    containLabel: true,
  };
  nextTick(() => {
    setTimeout(() => {
      option = {
        title: {
          text: '销售额分布',
          left: 'center',
          top: '10',
          textStyle: {
            color: '#333333',
            fontWeight: 'bolder',
            fontSize: 14,
          },
        },
        grid: grid,
        legend: props.chartOption.legendData ? { bottom: 0, data: props.chartOption.legendData } : undefined,
        xAxis: {
          type: 'category',
          data: props.chartOption.xAxisData,
          axisLine: {
            lineStyle: {
              color: axisColor.value,
            },
          },
          axisTick: {
            show: true,
            lineStyle: {
              color: axisColor.value,
            },
          },
          axisLabel: {
            interval: 0,
            align: 'center',
            color: axisColor2.value,
            formatter: function (value) {
              let displayValue = value;
              
              // 如果包含市，提取市后面的区域名
              if (value.includes('市')) {
                const afterCity = value.split('市')[1];
                if (afterCity) {
                  displayValue = afterCity;
                }
              }
              
              // 提取最后一个“区”、“县”或“旗”之前的内容
              const lastDistrict = displayValue.match(/(.+?)(区|县|旗)(?!.*区|.*县|.*旗)/);
              if (lastDistrict) {
                displayValue = lastDistrict[1] + lastDistrict[2];
              }
              
              // 如果超过3个字符则截断并添加换行
              return displayValue.length > 3 ? displayValue.substring(0, 3) + '\n...' : displayValue;
            },
          },
        },
        yAxis: {
          type: 'value',
          name: props.chartOption.yAxisName,
          nameTextStyle: {
            color: axisColor2.value,
          },
          axisLine: {
            show: false,
          },
          axisTick: {
            show: false,
          },
          axisLabel: {
            color: axisColor2.value,
            formatter: function (value) {
              // 数据已在series中从分转换为元，直接格式化显示
              return '¥' + (value).toFixed(2);
            }
          },
          splitLine: {
            lineStyle: {
              color: axisColor.value,
            },
          },
        },
        series: getSeriesOption(),
        // TODO：细节调整
        tooltip: {
          formatter: function(params) {
            // 由于数据已经从分转换为元，直接显示即可
            return '销售额：' + (params.value).toFixed(2) + '<br />' + params.name;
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
      myChart.value.setOption(option)
    }, 10);
  });
};
const getSeriesOption = () => {
  return [
    {
      type: 'bar',
      data: props.chartOption.seriesData.map(item => typeof item === 'number' ? item / 100 : item),
      itemStyle: {
        color: itemStyleColor.value,
        barBorderRadius: [4, 4, 0, 0],
      },
      barWidth: 14,
      barGap: '100%',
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
<style lang="scss" scoped>
.chart {
  position: relative;
  display: inline-block;
  width: 50%;
  height: 100%;
}

.monitorContainer {
  width: 100%;
  height: 300px;

  &>div {
    &:first-child {
      width: 100% !important;

      &>canvas {
        width: 100% !important;
      }
    }
  }
}

.show {
  visibility: visible;
}

.hidden {
  visibility: hidden;
}
</style>
