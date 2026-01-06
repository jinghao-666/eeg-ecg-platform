<template>
  <div class="forgot-password-container">
    <div class="forgot-password-card">
      <h2 class="forgot-password-title">忘记密码</h2>
      <p class="forgot-password-desc">请输入您的邮箱，我们将发送重置密码链接</p>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入注册邮箱"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="submit-btn" @click="handleSubmit">发送重置链接</el-button>
        </el-form-item>
      </el-form>
      <div class="forgot-password-links">
        <a href="javascript:;" @click="goToLogin">返回登录</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { forgotPassword } from '@/api/user'

const router = useRouter()
const formRef = ref(null)

// 表单数据
const form = reactive({
  email: ''
})

// 表单校验规则
const rules = reactive({
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
})

// 提交处理
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    // 调用忘记密码API
    const res = await forgotPassword(form)
    if (res.code === 200) {
      ElMessage.success('重置密码链接已发送至您的邮箱，请查收')
      router.push('/login')
    }
  } catch (error) {
    ElMessage.error('发送失败，请检查邮箱信息')
    console.error(error)
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.forgot-password-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
}

.forgot-password-card {
  width: 400px;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.forgot-password-title {
  text-align: center;
  margin-bottom: 10px;
  color: #1e40af;
}

.forgot-password-desc {
  text-align: center;
  color: #606266;
  margin-bottom: 20px;
  font-size: 14px;
}

.submit-btn {
  width: 100%;
}

.forgot-password-links {
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
}

.forgot-password-links a {
  color: #409EFF;
  text-decoration: none;
  cursor: pointer;
}

.forgot-password-links a:hover {
  color: #66b1ff;
}
</style>