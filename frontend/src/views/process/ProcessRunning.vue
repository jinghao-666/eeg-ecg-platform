<template>
  <div class="process-running">
    <h2>处理中任务</h2>
    <el-table :data="runningTasks" style="width: 100%" stripe>
      <el-table-column prop="id" label="任务ID" width="100" />
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="dataType" label="数据类型" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.dataType === 'eeg'" type="primary">脑电</el-tag>
          <el-tag v-else-if="scope.row.dataType === 'ecg'" type="success">心电</el-tag>
          <el-tag v-else-if="scope.row.dataType === 'analysis'" type="success">预测分析</el-tag>
          <el-tag v-else type="warning">行为</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="processType" label="处理流程" width="150">
        <template #default="scope">
          <div v-if="scope.row.dataType === 'eeg'">
            <el-tag type="info">跨频耦合计算</el-tag>
          </div>
          <div v-else-if="scope.row.dataType === 'ecg'">
            <el-tag type="success">HRV计算</el-tag>
          </div>
          <div v-else-if="scope.row.dataType === 'analysis'">
            <el-tag type="success">预测分析计算</el-tag>
          </div>
          <div v-else>
            <el-tag type="warning">行为学特征计算</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'completed'" type="success">已完成</el-tag>
          <el-tag v-else type="warning">处理中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" type="danger" @click="cancelTask(scope.row)" :disabled="scope.row.progress === 100">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      class="pagination"
      :current-page="currentPage"
      :page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/format';
import { getRunningTasks, stopProcess } from '@/api/process'

const runningTasks = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
let timer = null

const mockData = [
  { id: '4', fileName: 'eeg_data_002.edf', dataType: 'eeg', startTime: '2024-12-20 15:30:00', status: 'running' },
  { id: '5', fileName: 'ecg_data_002.csv', dataType: 'ecg', startTime: '2024-12-20 16:00:15', status: 'completed' },
]

onMounted(() => {
  fetchRunningTasks()
  timer = setInterval(() => {
    fetchRunningTasks()
  }, 3000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

const fetchRunningTasks = async () => {
  try {
    const res = await getRunningTasks({ page: currentPage.value, pageSize: pageSize.value })
    if (res.code === 200) {
      runningTasks.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    runningTasks.value = mockData
    total.value = mockData.length
  }
}

const viewDetail = (row) => {
  ElMessage.info(`查看任务详情: ${row.fileName}`)
}

const cancelTask = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要取消任务 "${row.fileName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await stopProcess(row.id)
    if (res.code === 200) {
      ElMessage.success('任务已取消')
      fetchRunningTasks()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消任务失败')
    }
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchRunningTasks()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchRunningTasks()
}
</script>

<style scoped>
.process-running {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>