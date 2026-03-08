<template>
  <div class="sidebar">
    <el-menu
      :default-active="currentPath"
      class="el-menu-vertical-demo"
      @select="handleSelect"
      :collapse="isCollapse"
    >
      <el-menu-item index="/dashboard">
        <el-icon><House /></el-icon>
        <span>首页</span>
      </el-menu-item>
      
      <el-sub-menu index="upload">
        <template #title>
          <el-icon><Upload /></el-icon>
          <span>数据上传</span>
        </template>
        <el-menu-item index="/upload/eeg">脑电数据</el-menu-item>
        <el-menu-item index="/upload/ecg">心电数据</el-menu-item>
        <el-menu-item index="/upload/behavior">行为数据</el-menu-item>
      </el-sub-menu>
      
      <el-sub-menu index="process">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>数据处理</span>
        </template>
        <el-menu-item index="/process/pending">待处理</el-menu-item>
        <el-menu-item index="/process/running">处理中</el-menu-item>
        <el-menu-item index="/process/logs">处理日志</el-menu-item>
      </el-sub-menu>
      
      <el-sub-menu index="result">
        <template #title>
          <el-icon><DataLine /></el-icon>
          <span>结果查看</span>
        </template>
        <el-menu-item index="/result/eeg">脑电结果</el-menu-item>
        <el-menu-item index="/result/ecg">心电结果</el-menu-item>
        <el-menu-item index="/result/behavior">行为结果</el-menu-item>
      </el-sub-menu>
      
      <el-sub-menu index="management">
        <template #title>
          <el-icon><Management /></el-icon>
          <span>数据管理</span>
        </template>
        <el-menu-item index="/management/original">原始数据</el-menu-item>
        <el-menu-item index="/management/result">结果数据</el-menu-item>
      </el-sub-menu>
      
      <el-menu-item index="/system/logs">
        <el-icon><Document /></el-icon>
        <span>系统日志</span>
      </el-menu-item>
      
      <el-menu-item index="/scientific">
        <el-icon><Reading /></el-icon>
        <span>科学验证</span>
      </el-menu-item>
      
      <el-menu-item index="/development">
        <el-icon><Memo /></el-icon>
        <span>知识学习</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  House,
  Upload,
  Setting,
  DataLine,
  Management,
  Document,
  Reading,
  Memo,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const currentPath = ref('')
const isCollapse = ref(false)

const handleSelect = (index) => {
  if (index.startsWith('/')) {
    router.push(index)
  }
}

onMounted(() => {
  currentPath.value = route.path
})

// 监听路由变化
router.afterEach((to) => {
  currentPath.value = to.path
})
</script>

<style scoped>
.sidebar {
  height: 100%;
}

.el-menu {
  border: none;
  height: 100%;
}
</style>