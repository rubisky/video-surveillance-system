<template>
  <div class="sidebar-wrapper">
    <div class="sidebar-logo">
      <img src="/logo.png" alt="logo" class="logo" />
      <h1 v-if="!isCollapse" class="title">视频侦查系统</h1>
    </div>
    
    <el-scrollbar class="sidebar-menu">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :background-color="variables.menuBg"
        :text-color="variables.menuText"
        :active-text-color="variables.menuActiveText"
        :unique-opened="false"
        :collapse-transition="false"
        mode="vertical"
      >
        <SidebarItem
          v-for="route in routes"
          :key="route.path"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()

const isCollapse = computed(() => !appStore.sidebar.opened)

const activeMenu = computed(() => {
  const { meta, path } = route
  if (meta?.activeMenu) {
    return meta.activeMenu as string
  }
  return path
})

const routes = computed(() => {
  return router.options.routes.filter(route => {
    return route.name !== 'Login' && route.name !== 'NotFound'
  })
})

const variables = {
  menuBg: '#304156',
  menuText: '#bfcbd9',
  menuActiveText: '#409EFF'
}
</script>

<style lang="scss" scoped>
.sidebar-wrapper {
  height: 100%;
  width: 100%;
  background-color: #304156;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 50px;
  line-height: 50px;
  background-color: #2b2f3a;
  text-align: center;
  overflow: hidden;

  .logo {
    width: 32px;
    height: 32px;
    margin-right: 12px;
  }

  .title {
    color: #fff;
    font-weight: 600;
    line-height: 50px;
    font-size: 14px;
    font-family: Avenir, Helvetica Neue, Arial, Helvetica, sans-serif;
    vertical-align: middle;
  }
}

.sidebar-menu {
  height: calc(100% - 50px);
  border-right: none;
  
  :deep(.el-menu) {
    border-right: none;
  }
  
  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    
    &:hover {
      background-color: rgba(0, 0, 0, 0.1);
    }
    
    &.is-active {
      background-color: #409eff;
      color: #fff;
    }
  }
  
  :deep(.el-sub-menu__title) {
    height: 48px;
    line-height: 48px;
    
    &:hover {
      background-color: rgba(0, 0, 0, 0.1);
    }
  }
}
</style>