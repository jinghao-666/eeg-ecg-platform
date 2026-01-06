<template>
  <div class="upload-ecg">
    <h2>心电数据上传</h2>
    <UploadFile 
      uploadUrl="/api/upload/ecg"
      acceptType=".edf,.ecg,.mat,.csv"
      acceptTip="EDF/ECG/MAT/CSV"
      @upload-success="handleUploadSuccess"
    />
  </div>
</template>

<script setup>
import UploadFile from '@/components/UploadFile.vue'

const handleUploadSuccess = (file) => {
  console.log('ECG file uploaded:', file)
}
</script>

<style scoped>
.upload-ecg {
  padding: 20px;
}
</style>