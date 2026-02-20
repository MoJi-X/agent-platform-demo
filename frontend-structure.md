# Vue前端项目结构规范

## 1. 项目初始化

```bash
# 创建Vue 3 + TypeScript项目
npm create vite@latest agent-platform-frontend -- --template vue-ts
cd agent-platform-frontend

# 安装依赖
npm install element-plus pinia echarts axios @element-plus/icons-vue
npm install -D @types/node sass
```

## 2. 目录结构

```
src/
├── api/                    # API接口封装
│   ├── agents.ts          # 智能体相关接口
│   ├── auth.ts            # 认证相关接口
│   ├── monitoring.ts      # 监控相关接口
│   └── logs.ts            # 日志相关接口
│
├── assets/                # 静态资源
│   ├── images/
│   ├── icons/
│   └── styles/
│       ├── variables.scss
│       └── global.scss
│
├── components/            # 公共组件
│   ├── common/
│   │   ├── BaseTable.vue
│   │   ├── BaseForm.vue
│   │   └── BaseChart.vue
│   └── layout/
│       ├── Header.vue
│       ├── Sidebar.vue
│       └── Layout.vue
│
├── layouts/              # 页面布局
│   ├── AuthLayout.vue    # 认证页布局
│   └── MainLayout.vue    # 主页面布局
│
├── pages/               # 页面组件
│   ├── auth/
│   │   ├── Login.vue
│   │   └── Register.vue
│   ├── dashboard/
│   │   └── Dashboard.vue
│   ├── agents/
│   │   ├── AgentList.vue
│   │   ├── AgentDetail.vue
│   │   └── AgentForm.vue
│   ├── monitoring/
│   │   ├── MonitoringOverview.vue
│   │   └── CostAnalysis.vue
│   └── logs/
│       ├── LogSearch.vue
│       └── TraceDetail.vue
│
├── router/              # 路由配置
│   ├── index.ts
│   └── routes.ts
│
├── stores/              # 状态管理
│   ├── index.ts
│   ├── auth.ts
│   ├── agents.ts
│   └── monitoring.ts
│
├── types/              # TypeScript类型定义
│   ├── api.ts
│   ├── agents.ts
│   ├── auth.ts
│   └── common.ts
│
├── utils/              # 工具函数
│   ├── request.ts       # axios封装
│   ├── auth.ts          # 认证工具
│   ├── date.ts          # 日期处理
│   └── format.ts        # 数据格式化
│
├── App.vue             # 根组件
└── main.ts             # 入口文件
```

## 3. 核心配置文件

### 3.1 main.ts
```typescript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './assets/styles/global.scss'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

### 3.2 router/index.ts
```typescript
import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import routes from './routes'

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else {
    next()
  }
})

export default router
```

### 3.3 stores/auth.ts
```typescript
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getUserInfo } from '@/api/auth'
import { setToken, removeToken, getToken } from '@/utils/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(getToken() || '')
  const userInfo = ref<any>(null)
  const isAuthenticated = ref<boolean>(!!token.value)

  const loginAction = async (username: string, password: string) => {
    try {
      const response = await login({ username, password })
      token.value = response.data.token
      setToken(token.value)
      isAuthenticated.value = true
      await fetchUserInfo()
      return response
    } catch (error) {
      removeToken()
      throw error
    }
  }

  const fetchUserInfo = async () => {
    try {
      const response = await getUserInfo()
      userInfo.value = response.data
    } catch (error) {
      console.error('Failed to fetch user info:', error)
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    isAuthenticated.value = false
    removeToken()
  }

  return {
    token,
    userInfo,
    isAuthenticated,
    loginAction,
    fetchUserInfo,
    logout
  }
})
```

### 3.4 utils/request.ts
```typescript
import axios, { AxiosResponse } from 'axios'
import { getToken } from './auth'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      // 处理未授权
      ElMessage.error('登录已过期，请重新登录')
      // 清除token并跳转到登录页
    } else {
      ElMessage.error(error.response?.data?.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request
```

## 4. 页面组件示例

### 4.1 Login.vue
```vue
<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2 class="login-title">智能体管理平台</h2>
      <el-form :model="loginForm" @submit.prevent="handleLogin">
        <el-form-item>
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            prefix-icon="User'
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            prefix-icon="Lock'
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            class="login-button"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const handleLogin = async () => {
  try {
    loading.value = true
    await authStore.loginAction(loginForm.value.username, loginForm.value.password)
    router.push('/dashboard')
  } catch (error) {
    console.error('Login failed:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f5f5;
}

.login-card {
  width: 400px;
  padding: 20px;
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #409EFF;
}

.login-button {
  width: 100%;
}
</style>
```

### 4.2 Dashboard.vue
```vue
<template>
  <div class="dashboard">
    <el-row :gutter="20" class="metric-cards">
      <el-col :span="6">
        <el-card>
          <div class="metric-item">
            <div class="metric-value">{{ metrics.totalCalls }}</div>
            <div class="metric-label">总调用量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="metric-item">
            <div class="metric-value">{{ metrics.successRate }}%</div>
            <div class="metric-label">成功率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="metric-item">
            <div class="metric-value">{{ metrics.avgResponseTime }}ms</div>
            <div class="metric-label">平均响应时间</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="metric-item">
            <div class="metric-value">{{ metrics.activeAlerts }}</div>
            <div class="metric-label">活跃告警</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-section">
      <el-col :span="16">
        <el-card>
          <div ref="chartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <h3>最近告警</h3>
          <el-timeline>
            <el-timeline-item
              v-for="alert in recentAlerts"
              :key="alert.id"
              :timestamp="alert.time"
              :type="alert.level"
            >
              {{ alert.message }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getMonitoringOverview } from '@/api/monitoring'

const chartRef = ref<HTMLElement>()
const metrics = ref({
  totalCalls: 0,
  successRate: 0,
  avgResponseTime: 0,
  activeAlerts: 0
})
const recentAlerts = ref<any[]>([])

onMounted(async () => {
  await loadDashboardData()
  initChart()
})

const loadDashboardData = async () => {
  try {
    const response = await getMonitoringOverview()
    metrics.value = response.data.metrics
    recentAlerts.value = response.data.recentAlerts
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
  }
}

const initChart = () => {
  if (chartRef.value) {
    const chart = echarts.init(chartRef.value)
    const option = {
      title: {
        text: '调用趋势'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          data: [120, 200, 150, 80, 70, 110],
          type: 'line',
          smooth: true
        }
      ]
    }
    chart.setOption(option)
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.metric-cards {
  margin-bottom: 20px;
}

.metric-item {
  text-align: center;
}

.metric-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.metric-label {
  margin-top: 8px;
  color: #666;
}

.charts-section {
  margin-top: 20px;
}

.chart-container {
  height: 400px;
}
</style>
```

## 5. 开发规范

### 5.1 组件开发规范
- 使用Composition API + `<script setup>`语法
- 组件命名使用PascalCase
- Props使用TypeScript接口定义类型
- 事件使用`defineEmits`声明

### 5.2 状态管理规范
- 使用Pinia进行状态管理
- Store按功能模块划分
- 异步操作使用actions处理
- 避免直接修改state，使用mutations

### 5.3 API调用规范
- 统一使用封装的axios实例
- 错误处理统一在拦截器中处理
- API路径使用RESTful风格
- 响应数据使用TypeScript类型定义

### 5.4 样式规范
- 使用scoped样式避免冲突
- 公共样式放在assets/styles中
- 使用CSS变量维护主题色
- 响应式布局使用Element Plus的栅格系统

这个Vue技术栈的前端架构提供了完整的开发规范和示例代码，可以快速启动前端开发工作。需要我详细解释任何部分或开始实现特定页面吗？