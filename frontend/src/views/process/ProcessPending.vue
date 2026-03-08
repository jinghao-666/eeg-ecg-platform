<template>
  <div class="process-pending">
    <h2>待处理任务</h2>
    <el-table :data="pendingTasks" style="width: 100%" stripe>
      <el-table-column prop="id" label="任务ID" width="100" />
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="dataType" label="数据类型" width="120" />
      <el-table-column prop="uploadTime" label="上传时间" width="180" />
      <el-table-column prop="priority" label="优先级" width="100" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" type="primary" @click="startProcessing(scope.row)">开始处理</el-button>
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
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
import { ElMessage } from 'element-plus'
import { getPendingTasks, startProcess } from '@/api/process'

const pendingTasks = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const mockData = [
  { id: '1', fileName: 'eeg_data_001.edf', dataType: '脑电', uploadTime: '2024-12-20 10:30:15', priority: '高' },
  { id: '2', fileName: 'ecg_data_001.csv', dataType: '心电', uploadTime: '2024-12-20 11:15:30', priority: '中' },
  { id: '3', fileName: 'behavior_data_001.xlsx', dataType: '行为', uploadTime: '2024-12-20 14:20:45', priority: '低' },
]

onMounted(() => {
  fetchPendingTasks()
})

const fetchPendingTasks = async () => {
  try {
    const res = await getPendingTasks({ page: currentPage.value, pageSize: pageSize.value })
    if (res.code === 200) {
      pendingTasks.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    pendingTasks.value = mockData
    total.value = mockData.length
  }
}

const startProcessing = async (row) => {
  try {
    const res = await startProcess({ taskId: row.id })
    if (res.code === 200) {
      ElMessage.success('任务已开始处理')
      fetchPendingTasks()
    }
  } catch (error) {
    ElMessage.error('启动任务失败')
  }
}

const viewDetail = (row) => {
  ElMessage.info(`查看任务详情: ${row.fileName}`)
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchPendingTasks()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchPendingTasks()
}
</script>

<style scoped>
.process-pending {
  padding: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>