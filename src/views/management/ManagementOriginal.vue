<template>
  <div class="management-original">
    <h2>原始数据管理</h2>
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="文件名">
          <el-input v-model="filterForm.fileName" placeholder="请输入文件名" />
        </el-form-item>
        <el-form-item label="数据类型">
          <el-select v-model="filterForm.dataType" placeholder="请选择数据类型">
            <el-option label="全部" value="" />
            <el-option label="脑电" value="eeg" />
            <el-option label="心电" value="ecg" />
            <el-option label="行为" value="behavior" />
          </el-select>
        </el-form-item>
        <el-form-item label="上传时间">
          <el-date-picker
            v-model="filterForm.uploadTime"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchData">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-table :data="originalData" style="width: 100%" stripe>
      <el-table-column prop="id" label="数据ID" width="120" />
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="dataType" label="数据类型" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.dataType === 'eeg'" type="primary">脑电</el-tag>
          <el-tag v-else-if="scope.row.dataType === 'ecg'" type="success">心电</el-tag>
          <el-tag v-else type="warning">行为</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="size" label="文件大小" width="120" />
      <el-table-column prop="uploadTime" label="上传时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'processed'" type="success">已处理</el-tag>
          <el-tag v-else-if="scope.row.status === 'pending'" type="info">待处理</el-tag>
          <el-tag v-else type="warning">处理中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
          <el-button size="small" type="primary" @click="downloadFile(scope.row)">下载</el-button>
          <el-button size="small" type="danger" @click="deleteFile(scope.row)">删除</el-button>
          <el-button size="small" @click="reprocessFile(scope.row)" :disabled="scope.row.status === 'processed'">重新处理</el-button>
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
  fileName: '',
  dataType: '',
  uploadTime: []
})

const originalData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 模拟数据
const mockData = [
  { id: '1', fileName: 'eeg_data_001.edf', dataType: 'eeg', size: '12.5 MB', uploadTime: '2024-12-20 10:30:15', status: 'processed' },
  { id: '2', fileName: 'ecg_data_001.csv', dataType: 'ecg', size: '8.2 MB', uploadTime: '2024-12-20 11:15:30', status: 'pending' },
  { id: '3', fileName: 'behavior_data_001.xlsx', dataType: 'behavior', size: '2.1 MB', uploadTime: '2024-12-20 14:20:45', status: 'processing' },
]

onMounted(() => {
  originalData.value = mockData
  total.value = mockData.length
})

const searchData = () => {
  console.log('Search with filter:', filterForm.value)
}

const resetFilter = () => {
  filterForm.value = {
    fileName: '',
    dataType: '',
    uploadTime: []
  }
}

const viewDetail = (row) => {
  console.log('View detail:', row)
}

const downloadFile = (row) => {
  console.log('Download file:', row)
}

const deleteFile = (row) => {
  console.log('Delete file:', row)
}

const reprocessFile = (row) => {
  console.log('Reprocess file:', row)
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}
</script>

<style scoped>
.management-original {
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