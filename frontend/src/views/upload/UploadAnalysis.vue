<template>
  <div class="upload-analysis">
    <h2>分析预测文件上传</h2>
    <UploadFile 
      uploadUrl="/api/upload/analysis"
      acceptType=".csv,.xlsx,.xls"
      acceptTip="CSV/XLSX/XLS"
      @upload-success="handleUploadSuccess"
    />
  </div>
</template>

<script setup>
import UploadFile from '@/components/UploadFile.vue'

const handleUploadSuccess = (file) => {
  console.log('Analysis file uploaded:', file)
}
</script>

<style scoped>
.upload-analysis {
  padding: 20px;
}
</style>

