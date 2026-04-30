<template>
  <div class="management-result">
    <h2>结果数据管理</h2>
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="数据ID">
          <el-input v-model="filterForm.id" placeholder="请输入数据ID" />
        </el-form-item>
        <el-form-item label="原始文件">
          <el-input v-model="filterForm.originalFile" placeholder="请输入原始文件名" />
        </el-form-item>
        <el-form-item label="处理时间">
          <el-date-picker
            v-model="filterForm.processTime"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchResults">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="resultData" style="width: 100%" stripe>
      <el-table-column prop="id" label="结果ID" width="120" />
      <el-table-column prop="originalFile" label="原始文件" />
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.dataType === 'eeg'" type="primary">脑电</el-tag>
          <el-tag v-else-if="scope.row.dataType === 'ecg'" type="success">心电</el-tag>
          <el-tag v-else-if="scope.row.dataType === 'analysis'" type="success">分析预测</el-tag>
          <el-tag v-else type="warning">行为</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="resultSize" label="结果大小" width="120" />
      <el-table-column prop="processTime" label="处理时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'completed'" type="success">完成</el-tag>
          <el-tag v-else type="info">处理中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button size="small" @click="viewResult(scope.row)">查看结果</el-button>
          <el-button size="small" type="primary" @click="downloadResult(scope.row)">下载</el-button>
          <el-button size="small" type="danger" @click="deleteResult(scope.row)">删除</el-button>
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
    
    <!-- 预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      :title="previewTitle"
      width="80%"
    >
      <!-- 图片预览 -->
      <div v-if="previewType === 'image'" class="image-preview">
        <img :src="previewUrl" alt="预览图片" style="max-width: 100%; max-height: 600px" />
      </div>
      
      <!-- CSV表格预览 -->
      <div v-else-if="previewType === 'csv'" class="csv-preview">
        <el-table :data="csvData" style="width: 100%" border>
          <el-table-column 
            v-for="(col, index) in csvHeaders" 
            :key="index" 
            :prop="col" 
            :label="col" 
          />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getResultData, deleteResultFile, downloadResultFile } from '@/api/management'

const filterForm = ref({
  id: '',
  originalFile: '',
  processTime: []
})

const resultData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 预览相关
const previewVisible = ref(false)
const previewTitle = ref('')
const previewType = ref('')
const previewUrl = ref('')
const csvData = ref([])
const csvHeaders = ref([])

const mockData = [
  { id: 'RESULT-001', originalFile: 'eeg_data_001.edf', dataType: 'eeg', resultSize: '15.2 MB', processTime: '2024-12-20 15:45:30', status: 'completed', fileName: 'eeg_result.csv', fileType: 'csv' },
  { id: 'RESULT-002', originalFile: 'ecg_data_001.csv', dataType: 'ecg', resultSize: '9.8 MB', processTime: '2024-12-20 16:30:45', status: 'completed', fileName: 'ecg_result.jpg', fileType: 'jpg' },
  { id: 'RESULT-003', originalFile: 'behavior_data_001.xlsx', dataType: 'behavior', resultSize: '3.5 MB', processTime: '2024-12-20 14:45:10', status: 'completed', fileName: 'behavior_result.csv', fileType: 'csv' },
]

onMounted(() => {
  fetchResultData()
})

const fetchResultData = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      ...filterForm.value
    }
    const res = await getResultData(params)
    if (res.code === 200) {
      resultData.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    resultData.value = mockData
    total.value = mockData.length
  }
}

const searchResults = () => {
  currentPage.value = 1
  fetchResultData()
}

const resetFilter = () => {
  filterForm.value = {
    id: '',
    originalFile: '',
    processTime: []
  }
  currentPage.value = 1
  fetchResultData()
}

const viewResult = async (row) => {
  const fileType = row.fileType || row.originalName?.split('.').pop()?.toLowerCase() || ''
  const fileName = row.fileName || row.originalName || ''

  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(fileType)) {
    previewType.value = 'image'
    previewTitle.value = row.originalName || '图片预览'
    const imgUrl = row.url
    previewUrl.value = imgUrl.startsWith('/api') ? imgUrl : `/api${imgUrl}`
    previewVisible.value = true
  } else if (fileType === 'csv') {
    try {
      const blob = await downloadResultFile(row.id)
      const text = await blob.text()
      parseCSV(text)
      previewType.value = 'csv'
      previewTitle.value = row.originalName || 'CSV预览'
      previewVisible.value = true
    } catch (error) {
      ElMessage.error('预览失败')
    }
  } else if (['xlsx', 'xls'].includes(fileType)) {
    ElMessage.info('Excel文件请下载后查看')
  } else {
    ElMessage.info('不支持预览的文件类型')
  }
}

const parseCSV = (csvText) => {
  const lines = csvText.split('\n')
  if (lines.length === 0) return
  
  // 解析表头
  csvHeaders.value = lines[0].split(',').map(header => header.trim())
  
  // 解析数据
  csvData.value = []
  for (let i = 1; i < lines.length; i++) {
    if (lines[i].trim() === '') continue
    
    const values = lines[i].split(',')
    const row = {}
    csvHeaders.value.forEach((header, index) => {
      row[header] = values[index]?.trim() || ''
    })
    csvData.value.push(row)
  }
}

const downloadResult = async (row) => {
  try {
    const blob = await downloadResultFile(row.id)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.fileName || `${row.id}_result`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

const deleteResult = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除结果 "${row.id}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteResultFile(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchResultData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchResultData()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchResultData()
}
</script>

<style scoped>
.management-result {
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