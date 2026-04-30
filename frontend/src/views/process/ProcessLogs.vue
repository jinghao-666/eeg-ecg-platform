<template>
  <div class="process-logs">
    <h2>处理日志</h2>
    <el-table :data="logs" style="width: 100%" stripe>
      <el-table-column prop="id" label="日志ID" width="100" />
      <el-table-column prop="taskId" label="任务ID" width="120" />
      <el-table-column prop="message" label="日志信息" />
      <el-table-column prop="level" label="级别" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.level === 'info'" type="info">{{ scope.row.level }}</el-tag>
          <el-tag v-else-if="scope.row.level === 'warning'" type="warning">{{ scope.row.level }}</el-tag>
          <el-tag v-else-if="scope.row.level === 'error'" type="danger">{{ scope.row.level }}</el-tag>
          <el-tag v-else>{{ scope.row.level }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="timestamp" label="时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.timestamp) }}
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
import { ref, onMounted } from 'vue'
import { formatDateTime } from '@/utils/format';
import { getProcessLogs } from '@/api/process'

const logs = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const mockData = [
  { id: '1', taskId: '4', message: '开始处理EEG数据', level: 'info', timestamp: '2024-12-20 15:30:05' },
  { id: '2', taskId: '4', message: '数据预处理完成', level: 'info', timestamp: '2024-12-20 15:45:20' },
  { id: '3', taskId: '5', message: '检测到异常值，已标记', level: 'warning', timestamp: '2024-12-20 16:05:30' },
  { id: '4', taskId: '5', message: '处理完成', level: 'info', timestamp: '2024-12-20 16:30:45' },
]

onMounted(() => {
  fetchProcessLogs()
})

const fetchProcessLogs = async () => {
  try {
    const res = await getProcessLogs({ page: currentPage.value, pageSize: pageSize.value })
    if (res.code === 200) {
      logs.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    logs.value = mockData
    total.value = mockData.length
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchProcessLogs()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchProcessLogs()
}
</script>

<style scoped>
.process-logs {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>