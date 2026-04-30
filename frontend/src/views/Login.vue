<template>
  <div class="login-container" @keyup.enter="handleLogin">
    <div class="login-card">
      <h2 class="login-title">脑电/心电数据处理平台</h2>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入管理员账号"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入密码"
          >
            <template #append>
              <el-icon @click="passwordVisible = !passwordVisible">
                <Hide v-if="passwordVisible" />
                <View v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" @click="handleLogin">登录</el-button>
        </el-form-item>
        <div class="default-credentials">
          <p>开发测试账号: admin</p>
          <p>开发测试密码: 123456</p>
          <p class="note">注：实际部署时需连接真实后端API</p>
        </div>
        <div class="login-links">
          <a href="javascript:;" @click="goToRegister">注册账号</a>
          <span class="divider">|</span>
          <a href="javascript:;" @click="goToForgotPassword">忘记密码</a>
        </div>
      </el-form>
      <div class="copyright">
        © 2026 研究生毕业设计
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Hide } from '@element-plus/icons-vue'
// 假设登录接口已封装
import { login, mockLogin } from '@/api/user'

const router = useRouter()
const route = useRoute()
const loginFormRef = ref(null)

// 登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 密码可见性
const passwordVisible = ref(false)

// 表单校验规则
const loginRules = reactive({
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 登录处理
const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()

    let res
    try {
      res = await login(loginForm)
    } catch (error) {
      const isNetworkError = error.code === 'ERR_NETWORK' ||
                              error.code === 'ECONNREFUSED' ||
                              error.code === 'ERR_CONNECTION_REFUSED' ||
                              error.response?.status >= 500 ||
                              !navigator.onLine
      if (isNetworkError) {
        ElMessage.warning('后端服务不可用，使用模拟账户登录')
        res = await mockLogin(loginForm)
      } else {
        throw error
      }
    }

    if (res.code === 200) {
      localStorage.setItem('admin_token', res.data.token)
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/dashboard'
      router.push(redirect)
    }
  } catch (error) {
    ElMessage.error('登录失败，请检查账号密码')
    console.error(error)
  }
}

const goToRegister = () => {
  router.push('/register')
}

const goToForgotPassword = () => {
  router.push('/forgot-password')
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
}
.login-card {
  width: 400px;
  padding: 30px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.login-title {
  text-align: center;
  margin-bottom: 20px;
  color: #1e40af;
}
.login-btn {
  width: 100%;
}

.login-links {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
}

.login-links a {
  color: #409EFF;
  text-decoration: none;
  cursor: pointer;
}

.login-links a:hover {
  color: #66b1ff;
}

.default-credentials {
  text-align: center;
  margin-top: 10px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-size: 12px;
  color: #909399;
}

.note {
  font-size: 10px;
  color: #e6a23c;
  margin-top: 5px;
}

.divider {
  color: #dcdfe6;
}

.copyright {
  text-align: center;
  margin-top: 20px;
  color: #999;
  font-size: 14px;
}
</style>