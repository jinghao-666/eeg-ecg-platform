<template>
  <div class="upload-container">
    <el-upload
      :action="uploadUrl"
      :headers="uploadHeaders"
      :file-list="fileList"
      :accept="acceptType"
      :multiple="true"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-remove="handleRemove"
      :before-upload="beforeUpload"
      drag
    >
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">
        将文件拖到此处，或<em>点击上传</em>
      </div>
      <div class="el-upload__tip" slot="tip">
        支持格式：{{ acceptTip }} | 单文件最大：100MB
      </div>
    </el-upload>
    <!-- 上传文件列表 -->
    <el-table :data="fileList" border style="margin-top: 20px">
      <el-table-column prop="name" label="文件名" />
      <el-table-column prop="size" label="文件大小" :formatter="formatFileSize" />
      <el-table-column prop="status" label="上传状态">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'success'" type="success">上传成功</el-tag>
          <el-tag v-if="scope.row.status === 'error'" type="danger">上传失败</el-tag>
          <el-tag v-if="scope.row.status === 'uploading'" type="warning">上传中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button size="small" type="danger" @click="handleRemove(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'

// 接收父组件传参
const props = defineProps({
  // 上传接口地址
  uploadUrl: {
    type: String,
    required: true
  },
  // 接受的文件类型（如.xlsx,.csv）
  acceptType: {
    type: String,
    required: true
  },
  // 类型提示（如XLSX/CSV）
  acceptTip: {
    type: String,
    required: true
  }
})

// 上传文件列表
const fileList = ref([])

// 上传请求头（携带token）
const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${localStorage.getItem('admin_token')}`
  }
})

// 格式化文件大小
const formatFileSize = (row) => {
  const size = row.size / 1024 / 1024
  return size.toFixed(2) + 'MB'
}

// 上传前校验
const beforeUpload = (file) => {
  // 校验文件大小
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isLt100M) {
    ElMessage.error('文件大小不能超过100MB！')
    return false
  }
  // 标记上传中
  file.status = 'uploading'
  fileList.value.push(file)
  return true
}

// 上传成功
const handleSuccess = (response, file) => {
  const index = fileList.value.findIndex(item => item.uid === file.uid)
  if (index > -1) {
    fileList.value[index].status = 'success'
  }
  ElMessage.success(`${file.name} 上传成功`)
  // 通知父组件上传成功
  emit('upload-success', file)
}

// 上传失败
const handleError = (error, file) => {
  const index = fileList.value.findIndex(item => item.uid === file.uid)
  if (index > -1) {
    fileList.value[index].status = 'error'
  }
  ElMessage.error(`${file.name} 上传失败：${error.message}`)
}

// 移除文件
const handleRemove = (file) => {
  const index = fileList.value.findIndex(item => item.uid === file.uid)
  if (index > -1) {
    fileList.value.splice(index, 1)
  }
}

// 定义自定义事件
const emit = defineEmits(['upload-success'])
</script>

<style scoped>
.upload-container {
  width: 100%;
}
.el-upload {
  width: 100%;
}
</style>