<template>
  <div class="register-container" @keyup.enter="handleRegister">
    <div class="register-card">
      <h2 class="register-title">账号注册</h2>
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入3-15个字符的用户名"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="registerForm.email" placeholder="请输入正确格式的邮箱"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入6-20个字符的密码"
          >
            <template #append>
              <el-icon @click="passwordVisible = !passwordVisible">
                <Hide v-if="passwordVisible" />
                <View v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            :type="confirmPasswordVisible ? 'text' : 'password'"
            placeholder="请再次输入密码，确保与密码一致"
          >
            <template #append>
              <el-icon @click="confirmPasswordVisible = !confirmPasswordVisible">
                <Hide v-if="confirmPasswordVisible" />
                <View v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="register-btn" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
      <div class="register-links">
        <span>已有账号？</span>
        <a href="javascript:;" @click="goToLogin">立即登录</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'
import { register } from '@/api/user'

const router = useRouter()
const registerFormRef = ref(null)

// 注册表单
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

// 密码可见性
const passwordVisible = ref(false)
const confirmPasswordVisible = ref(false)

// 表单校验规则
const validatePassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '用户名长度应在3-15个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ]
})

// 注册处理
const handleRegister = async () => {
  try {
    await registerFormRef.value.validate()
    // 调用注册API
    const res = await register(registerForm)
    if (res.code === 200) {
      ElMessage.success('注册成功，请联系管理员激活账号')
      router.push('/login')
    }
  } catch (error) {
    ElMessage.error('注册失败，请检查信息')
    console.error(error)
  }
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
}

.register-card {
  width: 400px;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.register-title {
  text-align: center;
  margin-bottom: 20px;
  color: #1e40af;
}

.register-btn {
  width: 100%;
}

.register-links {
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
}

.register-links a {
  color: #409EFF;
  text-decoration: none;
  cursor: pointer;
}

.register-links a:hover {
  color: #66b1ff;
}
</style>