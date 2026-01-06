import request from '@/api/index'

/**
 * 用户相关API
 */
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/user/update',
    method: 'post',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/user/change-password',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

export function forgotPassword(data) {
  return request({
    url: '/user/forgot-password',
    method: 'post',
    data
  })
}

// 开发环境测试函数（实际部署时可移除）
export function mockLogin(data) {
  return new Promise((resolve) => {
    // 模拟测试账号
    if (data.username === 'admin' && data.password === '123456') {
      setTimeout(() => {
        resolve({
          code: 200,
          data: {
            token: 'mock-token-for-testing'
          },
          msg: '登录成功'
        })
      }, 500) // 模拟网络延迟
    } else {
      setTimeout(() => {
        resolve({
          code: 401,
          msg: '账号或密码错误'
        })
      }, 500) // 模拟网络延迟
    }
  })
}