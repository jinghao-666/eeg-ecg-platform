<template>
  <div class="process-running">
    <h2>处理中任务</h2>
    <el-table :data="runningTasks" style="width: 100%" stripe>
      <el-table-column prop="id" label="任务ID" width="100" />
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="dataType" label="数据类型" width="120" />
      <el-table-column prop="startTime" label="开始时间" width="180" />
      <el-table-column prop="progress" label="进度" width="150">
        <template #default="scope">
          <el-progress :percentage="scope.row.progress" :show-text="false" />
          <span>{{ scope.row.progress }}%</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" type="danger" @click="cancelTask(scope.row)">取消</el-button>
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
import { getRunningTasks, stopProcess } from '@/api/process'

const runningTasks = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
let timer = null

const mockData = [
  { id: '4', fileName: 'eeg_data_002.edf', dataType: '脑电', startTime: '2024-12-20 15:30:00', progress: 65 },
  { id: '5', fileName: 'ecg_data_002.csv', dataType: '心电', startTime: '2024-12-20 16:00:15', progress: 30 },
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