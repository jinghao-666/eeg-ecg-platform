<template>
  <div id="app">
    <!-- 路由视图：未登录时显示登录页，登录后显示布局 -->
    <router-view v-if="!$route.meta.requiresAuth" />
    <div v-else class="layout-container">
      <!-- 顶部导航栏 -->
      <Header />
      <div class="layout-main">
        <!-- 左侧侧边栏 -->
        <Sidebar />
        <!-- 主内容区 -->
        <main class="main-content">
          <router-view />
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import Header from '@/components/Header.vue'
import Sidebar from '@/components/Sidebar.vue'
</script>

<style scoped>
.layout-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
.layout-main {
  display: flex;
  flex: 1;
  overflow: hidden;
}
.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #fff;
}
</style>