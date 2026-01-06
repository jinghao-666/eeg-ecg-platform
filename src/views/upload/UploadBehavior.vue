<template>
  <div class="upload-behavior">
    <h2>行为数据上传</h2>
    <UploadFile 
      uploadUrl="/api/upload/behavior"
      acceptType=".csv,.xlsx,.xls"
      acceptTip="CSV/XLSX/XLS"
      @upload-success="handleUploadSuccess"
    />
  </div>
</template>

<script setup>
import UploadFile from '@/components/UploadFile.vue'

const handleUploadSuccess = (file) => {
  console.log('Behavior file uploaded:', file)
}
</script>

<style scoped>
.upload-behavior {
  padding: 20px;
}
</style>