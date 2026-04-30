<template>
  <div class="profile-container">
    <h2>个人信息</h2>
    <el-card class="profile-card">
      <el-form :model="userInfo" :rules="rules" ref="formRef" label-width="120px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userInfo.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userInfo.email"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="userInfo.password" type="password" placeholder="请输入新密码，留空表示不修改"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="userInfo.confirmPassword" type="password" placeholder="请再次输入新密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, updateUserInfo, changePassword } from '@/api/user'

const formRef = ref(null)
const userInfo = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const rules = reactive({
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { min: 6, max: 20, message: '密码长度应在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    {
      validator: (rule, value, callback) => {
        if (value !== userInfo.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

// 初始化用户信息
const initUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res.code === 200) {
      userInfo.username = res.data.username
      userInfo.email = res.data.email
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
    console.error(error)
  }
}

// 保存修改
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    // 更新用户信息
    if (userInfo.email) {
      const updateRes = await updateUserInfo({ email: userInfo.email })
      if (updateRes.code !== 200) {
        ElMessage.error('更新邮箱失败')
        return
      }
    }
    
    // 修改密码
    if (userInfo.password) {
      const changeRes = await changePassword({ password: userInfo.password, confirmPassword: userInfo.confirmPassword })
      if (changeRes.code !== 200) {
        ElMessage.error('修改密码失败')
        return
      }
    }
    
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败，请检查信息')
    console.error(error)
  }
}

// 页面挂载时初始化用户信息
onMounted(() => {
  initUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  margin-top: 20px;
}
</style>
