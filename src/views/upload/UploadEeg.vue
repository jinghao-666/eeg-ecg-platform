<template>
  <div class="upload-eeg">
    <h2>脑电数据上传</h2>
    <UploadFile 
      uploadUrl="/api/upload/eeg"
      acceptType=".edf,.eeg,.mat"
      acceptTip="EDF/EEG/MAT"
      @upload-success="handleUploadSuccess"
    />
  </div>
</template>

<script setup>
import UploadFile from '@/components/UploadFile.vue'

const handleUploadSuccess = (file) => {
  console.log('EEG file uploaded:', file)
}
</script>

<style scoped>
.upload-eeg {
  padding: 20px;
}
</style>