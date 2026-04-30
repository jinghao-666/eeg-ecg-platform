<template>
  <header class="header">
    <div class="header-left">
      <h1>EEG-ECG Platform</h1>
    </div>
    <div class="header-right">
      <el-dropdown>
        <span class="el-dropdown-link">
          管理员 <el-icon><arrow-down /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="goToProfile">个人信息</el-dropdown-item>
            <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  ArrowDown,
} from '@element-plus/icons-vue'
import { logout } from '@/api/user'

const router = useRouter()

const handleLogout = async () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await logout()
      localStorage.removeItem('admin_token')
      router.push('/login')
      ElMessage.success('已退出登录')
    } catch (error) {
      ElMessage.error('退出登录失败')
      console.error(error)
    }
  })
}

const goToProfile = () => {
  router.push('/system/profile')
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background-color: #409eff;
  color: white;
}

.header-left h1 {
  margin: 0;
  font-size: 1.5em;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  color: white;
}
</style>