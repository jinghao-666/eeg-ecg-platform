<template>
  <div class="result-behavior">
    <h2>行为结果查看</h2>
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
        </el-form-item>
      </el-form>
    </el-card>

    <el-table :data="results" style="width: 100%" stripe>
      <el-table-column prop="id" label="数据ID" width="120" />
      <el-table-column prop="originalFile" label="原始文件" />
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

    <el-dialog
      v-model="previewVisible"
      :title="previewTitle"
      width="80%"
    >
      <div v-if="previewType === 'image'" class="image-preview">
        <img :src="previewUrl" alt="预览图片" style="max-width: 100%; max-height: 600px" />
      </div>

      <div v-else-if="previewType === 'csv'" class="csv-preview">
        <el-table :data="csvData" style="width: 100%" border max-height="500">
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
import { ElMessage } from 'element-plus'
import { getBehaviorResults, downloadResult as downloadResultApi } from '@/api/result'

const filterForm = ref({
  id: '',
  originalFile: '',
  processTime: []
})

const results = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const previewVisible = ref(false)
const previewTitle = ref('')
const previewType = ref('')
const previewUrl = ref('')
const csvData = ref([])
const csvHeaders = ref([])

onMounted(() => {
  fetchResults()
})

const fetchResults = async () => {
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      ...filterForm.value
    }
    const res = await getBehaviorResults(params)
    if (res.code === 200) {
      results.value = res.data.list
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取结果失败', error)
  }
}

const searchResults = () => {
  currentPage.value = 1
  fetchResults()
}

const viewResult = async (row) => {
  const fileType = row.fileType || row.originalFile?.split('.').pop()?.toLowerCase() || ''

  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(fileType)) {
    previewType.value = 'image'
    previewTitle.value = row.originalFile || '图片预览'
    previewUrl.value = `/management/download/result/${row.id}`
    previewVisible.value = true
  } else if (fileType === 'csv') {
    try {
      const blob = await downloadResultApi(row.id)
      const text = await blob.text()
      parseCSV(text)
      previewType.value = 'csv'
      previewTitle.value = row.originalFile || 'CSV预览'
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

  csvHeaders.value = lines[0].split(',').map(header => header.trim())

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
    const blob = await downloadResultApi(row.id)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.originalFile || `${row.id}_result`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchResults()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchResults()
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

.csv-preview {
  overflow: auto;
}
</style>