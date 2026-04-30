
<template>
  <div class="sidebar">
    <el-menu
      :default-active="currentPath"
      class="el-menu-vertical-demo"
      @select="handleSelect"
      :collapse="isCollapse"
    >
      <template v-for="route in routes" :key="route.path">
        <template v-if="route.meta && route.meta.showInMenu">
          <el-sub-menu v-if="route.children && route.children.some(child => child.meta && child.meta.showInMenu)" :index="route.path">
            <template #title>
              <el-icon><component :is="iconList[route.meta.icon]" /></el-icon>
              <span>{{ route.meta.title }}</span>
            </template>
            <el-menu-item v-for="child in route.children" :key="child.path" :index="route.path + '/' + child.path">
              <template v-if="child.meta && child.meta.showInMenu">
                {{ child.meta.title }}
              </template>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="route.path">
            <el-icon><component :is="iconList[route.meta.icon]" /></el-icon>
            <span>{{ route.meta.title }}</span>
          </el-menu-item>
        </template>
      </template>
    </el-menu>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import * as iconList from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter();
const currentPath = ref('');
const isCollapse = ref(false);

const routes = computed(() => router.options.routes);

const handleSelect = (index) => {
  if (index.startsWith('/')) {
    router.push(index);
  }
};

onMounted(() => {
  currentPath.value = route.path;
});

router.afterEach((to) => {
  currentPath.value = to.path;
});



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
