<template>
  <div class="dashboard">
    <h1>脑电/心电数据处理平台</h1>
    <div class="dashboard-cards">
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>总上传数据</span>
          </div>
        </template>
        <div class="card-content">
          <p class="count">{{ totalData }}</p>
        </div>
      </el-card>
      
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>处理中任务</span>
          </div>
        </template>
        <div class="card-content">
          <p class="count">{{ processingTasks }}</p>
        </div>
      </el-card>
      
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>已完成任务</span>
          </div>
        </template>
        <div class="card-content">
          <p class="count">{{ completedTasks }}</p>
        </div>
      </el-card>
      
      <el-card class="dashboard-card">
        <template #header>
          <div class="card-header">
            <span>系统日志</span>
          </div>
        </template>
        <div class="card-content">
          <p class="count">{{ recentLogs }}</p>
        </div>
      </el-card>
    </div>
    
    <div class="dashboard-charts">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>数据处理趋势</span>
          </div>
        </template>
        <div id="chart" ref="chartRef" style="height: 400px;"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElCard } from 'element-plus'
import * as echarts from 'echarts'

const totalData = ref(128)
const processingTasks = ref(5)
const completedTasks = ref(92)
const recentLogs = ref(24)

const chartRef = ref(null)

onMounted(() => {
  initChart()
})

const initChart = () => {
  if (!chartRef.value) return
  
  const chart = echarts.init(chartRef.value)
  
  const option = {
    title: {
      text: '数据处理趋势',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['脑电数据', '心电数据', '行为数据'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value',
      name: '数量'
    },
    series: [
      {
        name: '脑电数据',
        type: 'line',
        data: [12, 18, 15, 22, 19, 25, 20],
        smooth: true,
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '心电数据',
        type: 'line',
        data: [8, 12, 10, 15, 13, 18, 14],
        smooth: true,
        itemStyle: {
          color: '#67C23A'
        }
      },
      {
        name: '行为数据',
        type: 'line',
        data: [5, 8, 6, 10, 8, 12, 9],
        smooth: true,
        itemStyle: {
          color: '#E6A23C'
        }
      }
    ]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => {
    chart.resize()
  })
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard h1 {
  margin-bottom: 20px;
  color: #303133;
}

.dashboard-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.dashboard-card {
  text-align: center;
}

.card-header {
  font-weight: bold;
}

.card-content .count {
  font-size: 2em;
  color: #409EFF;
}

.dashboard-charts {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .dashboard-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>