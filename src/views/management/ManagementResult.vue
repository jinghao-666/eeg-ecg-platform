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
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button size="small" @click="viewResult(scope.row)">查看结果</el-button>
          <el-button size="small" type="primary" @click="downloadResult(scope.row)">下载</el-button>
          <el-button size="small" type="danger" @click="deleteResult(scope.row)">删除</el-button>
          <el-button size="small" @click="viewChart(scope.row)">图表</el-button>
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

const filterForm = ref({
  id: '',
  originalFile: '',
  processTime: []
})

const resultData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 模拟数据
const mockData = [
  { id: 'RESULT-001', originalFile: 'eeg_data_001.edf', dataType: 'eeg', resultSize: '15.2 MB', processTime: '2024-12-20 15:45:30', status: 'completed' },
  { id: 'RESULT-002', originalFile: 'ecg_data_001.csv', dataType: 'ecg', resultSize: '9.8 MB', processTime: '2024-12-20 16:30:45', status: 'completed' },
  { id: 'RESULT-003', originalFile: 'behavior_data_001.xlsx', dataType: 'behavior', resultSize: '3.5 MB', processTime: '2024-12-20 14:45:10', status: 'completed' },
]

onMounted(() => {
  resultData.value = mockData
  total.value = mockData.length
})

const searchResults = () => {
  console.log('Search with filter:', filterForm.value)
}

const resetFilter = () => {
  filterForm.value = {
    id: '',
    originalFile: '',
    processTime: []
  }
}

const viewResult = (row) => {
  console.log('View result:', row)
}

const downloadResult = (row) => {
  console.log('Download result:', row)
}

const deleteResult = (row) => {
  console.log('Delete result:', row)
}

const viewChart = (row) => {
  console.log('View chart:', row)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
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