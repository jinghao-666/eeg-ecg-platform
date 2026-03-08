<template>
  <div class="system-logs">
    <h2>系统日志</h2>
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="日志级别">
          <el-select v-model="filterForm.level" placeholder="请选择日志级别">
            <el-option label="全部" value="" />
            <el-option label="信息" value="info" />
            <el-option label="警告" value="warning" />
            <el-option label="错误" value="error" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchLogs">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
          <el-button type="danger" @click="clearLogs">清空日志</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="logs" style="width: 100%" stripe>
      <el-table-column prop="timestamp" label="时间" width="180" />
      <el-table-column prop="level" label="级别" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.level === 'info'" type="info">信息</el-tag>
          <el-tag v-else-if="scope.row.level === 'warning'" type="warning">警告</el-tag>
          <el-tag v-else-if="scope.row.level === 'error'" type="danger">错误</el-tag>
          <el-tag v-else>未知</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="message" label="消息" />
      <el-table-column prop="module" label="模块" width="120" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" type="primary" @click="downloadLog(scope.row)">导出</el-button>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSystemLogs, clearSystemLogs, exportSystemLogs } from '@/api/management'

const filterForm = ref({
  level: '',
  timeRange: []
})

const logs = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const mockData = [
  { timestamp: '2024-12-20 10:30:15', level: 'info', message: '系统启动', module: 'System' },
  { timestamp: '2024-12-20 11:15:30', level: 'info', message: '用户登录', module: 'Auth' },
  { timestamp: '2024-12-20 14:20:45', level: 'warning', message: '内存使用率超过80%', module: 'Monitor' },
  { timestamp: '2024-12-20 15:30:20', level: 'info', message: '数据处理任务完成', module: 'Processor' },
  { timestamp: '2024-12-20 16:45:10', level: 'error', message: '数据库连接失败', module: 'DB' },
]

onMounted(() => {
  fetchSystemLogs()
})

const fetchSystemLogs = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      ...filterForm.value
    }
    const res = await getSystemLogs(params)
    if (res.code === 200) {
      logs.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    logs.value = mockData
    total.value = mockData.length
  }
}

const searchLogs = () => {
  currentPage.value = 1
  fetchSystemLogs()
}

const resetFilter = () => {
  filterForm.value = {
    level: '',
    timeRange: []
  }
  currentPage.value = 1
  fetchSystemLogs()
}

const viewDetail = (row) => {
  ElMessage.info(`查看日志详情: ${row.timestamp}`)
}

const downloadLog = async (row) => {
  try {
    const blob = await exportSystemLogs({ id: row.id })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `log_${row.timestamp.replace(/[:\s]/g, '_')}.txt`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const clearLogs = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有日志吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    const res = await clearSystemLogs()
    if (res.code === 200) {
      ElMessage.success('日志已清空')
      fetchSystemLogs()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空日志失败')
    }
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchSystemLogs()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchSystemLogs()
}
</script>

<style scoped>
.system-logs {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>