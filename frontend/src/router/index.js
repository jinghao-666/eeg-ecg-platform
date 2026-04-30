import { createRouter, createWebHashHistory } from 'vue-router'

// 路由规则
const routes = [
  {
    path: '/',
    name: 'root',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
      showInMenu: false
    }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/Register.vue'),
    meta: {
      title: '注册',
      requiresAuth: false,
      showInMenu: false
    }
  },
  {
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('@/views/ForgotPassword.vue'),
    meta: {
      title: '忘记密码',
      requiresAuth: false,
      showInMenu: false
    }
  },
  {
    path: '/dashboard',
    name: 'dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: {
      title: '首页',
      icon: 'House',
      requiresAuth: true,
      showInMenu: true
    }
  },
  // 数据上传模块
  {
    path: '/upload',
    name: 'upload',
    redirect: '/upload/eeg',
    meta: {
      title: '数据上传',
      icon: 'Upload',
      requiresAuth: true,
      showInMenu: true
    },
    children: [
      {
        path: 'eeg',
        name: 'upload-eeg',
        component: () => import('@/views/upload/UploadEeg.vue'),
        meta: {
          title: '脑电数据',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'ecg',
        name: 'upload-ecg',
        component: () => import('@/views/upload/UploadEcg.vue'),
        meta: {
          title: '心电数据',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'behavior',
        name: 'upload-behavior',
        component: () => import('@/views/upload/UploadBehavior.vue'),
        meta: {
          title: '行为数据',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'analysis',
        name: 'upload-analysis',
        component: () => import('@/views/upload/UploadAnalysis.vue'),
        meta: {
          title: '分析预测文件',
          requiresAuth: true,
          showInMenu: true
        }
      }
    ]
  },
  // 数据处理模块
  {
    path: '/process',
    name: 'process',
    redirect: '/process/pending',
    meta: {
      title: '数据处理',
      icon: 'Setting',
      requiresAuth: true,
      showInMenu: true
    },
    children: [
      {
        path: 'pending',
        name: 'process-pending',
        component: () => import('@/views/process/ProcessPending.vue'),
        meta: {
          title: '待处理任务',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'running',
        name: 'process-running',
        component: () => import('@/views/process/ProcessRunning.vue'),
        meta: {
          title: '正在处理',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'logs',
        name: 'process-logs',
        component: () => import('@/views/process/ProcessLogs.vue'),
        meta: {
          title: '历史任务',
          requiresAuth: true,
          showInMenu: true
        }
      }
    ]
  },
  
  // 结果查看模块
  {
    path: '/result',
    name: 'result',
    redirect: '/result/eeg',
    meta: {
      title: '结果查看',
      icon: 'DataLine',
      requiresAuth: true,
      showInMenu: false
    },
    children: [
      {
        path: 'eeg',
        name: 'result-eeg',
        component: () => import('@/views/result/ResultEeg.vue'),
        meta: {
          title: '脑电结果',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'ecg',
        name: 'result-ecg',
        component: () => import('@/views/result/ResultEcg.vue'),
        meta: {
          title: '心电结果',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'behavior',
        name: 'result-behavior',
        component: () => import('@/views/result/ResultBehavior.vue'),
        meta: {
          title: '行为结果',
          requiresAuth: true,
          showInMenu: true
        }
      }
    ]
  },
  
  // 数据管理模块
  {
    path: '/management',
    name: 'management',
    redirect: '/management/original',
    meta: {
      title: '数据管理',
      icon: 'Management',
      requiresAuth: true,
      showInMenu: true
    },
    children: [
      {
        path: 'original',
        name: 'management-original',
        component: () => import('@/views/management/ManagementOriginal.vue'),
        meta: {
          title: '原始数据',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'result',
        name: 'management-result',
        component: () => import('@/views/management/ManagementResult.vue'),
        meta: {
          title: '结果数据',
          requiresAuth: true,
          showInMenu: true
        }
      }
    ]
  },
  
  // 系统模块
  {
    path: '/system',
    name: 'system',
    redirect: '/system/logs',
    meta: {
      title: '系统管理',
      icon: 'Setting',
      requiresAuth: true,
      showInMenu: true
    },
    children: [
      {
        path: 'logs',
        name: 'system-logs',
        component: () => import('@/views/system/SystemLogs.vue'),
        meta: {
          title: '系统日志',
          requiresAuth: true,
          showInMenu: true
        }
      },
      {
        path: 'profile',
        name: 'system-profile',
        component: () => import('@/views/system/SystemProfile.vue'),
        meta: {
          title: '个人信息',
          requiresAuth: true,
          showInMenu: true
        }
      }
    ]
  },
  
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在',
      requiresAuth: false,
      showInMenu: false
    }
  },
  
  // 科学验证模块
  {
    path: '/scientific',
    name: 'scientific',
    component: () => import('@/views/Scientific.vue'),
    meta: {
      title: '科学验证',
      icon: 'Reading',
      requiresAuth: true,
      showInMenu: true
    }
  },
  
  // 知识学习模块
  {
    path: '/development',
    name: 'development',
    component: () => import('@/views/Development.vue'),
    meta: {
      title: '知识学习',
      icon: 'Memo',
      requiresAuth: true,
      showInMenu: true
    }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局路由守卫：校验登录状态
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 脑电/心电数据处理平台`
  }
  // 无需登录的页面直接放行
  if (!to.meta.requiresAuth) {
    next()
    return
  }
  // 校验登录态（从localStorage获取token）
  const token = localStorage.getItem('admin_token')
  if (token) {
    next()
  } else {
    next({ path: '/login', query: { redirect: to.fullPath } })
  }
})

export default router
