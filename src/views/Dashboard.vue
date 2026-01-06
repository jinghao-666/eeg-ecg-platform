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

const totalData = ref(128)
const processingTasks = ref(5)
const completedTasks = ref(92)
const recentLogs = ref(24)

onMounted(() => {
  // 这里可以初始化图表
})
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