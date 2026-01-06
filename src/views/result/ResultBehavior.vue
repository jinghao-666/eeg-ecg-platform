<template>
  <div class="result-behavior">
    <h2>行为结果查看</h2>
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="数据ID">
          <el-input v-model="filterForm.id" placeholder="请输入数据ID" />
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
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="results" style="width: 100%" stripe>
      <el-table-column prop="id" label="数据ID" width="120" />
      <el-table-column prop="fileName" label="原始文件" />
      <el-table-column prop="processTime" label="处理时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'completed'" type="success">完成</el-tag>
          <el-tag v-else type="info">处理中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="viewResult(scope.row)">查看结果</el-button>
          <el-button size="small" type="primary" @click="downloadResult(scope.row)">下载</el-button>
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
  processTime: []
})

const results = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 模拟数据
const mockData = [
  { id: 'BEHAVIOR-001', fileName: 'behavior_data_001.xlsx', processTime: '2024-12-20 14:45:10', status: 'completed' },
  { id: 'BEHAVIOR-002', fileName: 'behavior_data_002.xlsx', processTime: '2024-12-20 15:30:25', status: 'completed' },
]

onMounted(() => {
  results.value = mockData
  total.value = mockData.length
})

const searchResults = () => {
  console.log('Search with filter:', filterForm.value)
}

const viewResult = (row) => {
  console.log('View result:', row)
}

const downloadResult = (row) => {
  console.log('Download result:', row)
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
.result-behavior {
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