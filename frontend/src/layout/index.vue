<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <Sidebar class="sidebar" :class="{ 'sidebar-collapse': isCollapse }" />
    
    <!-- 主容器 -->
    <div class="main-container" :class="{ 'main-container-collapse': isCollapse }">
      <!-- 顶部导航 -->
      <Navbar class="navbar" />
      
      <!-- 主内容区 -->
      <main class="main-content">
        <!-- 标签页 -->
        <TagsView v-if="showTagsView" />
        
        <!-- 路由视图 -->
        <div class="app-main">
          <router-view v-slot="{ Component, route }">
            <transition name="fade-transform" mode="out-in">
              <keep-alive :include="cachedViews">
                <component :is="Component" :key="route.path" />
              </keep-alive>
            </transition>
          </router-view>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAppStore } from '@/stores/app'
import Sidebar from './components/Sidebar/index.vue'
import Navbar from './components/Navbar/index.vue'
import TagsView from './components/TagsView/index.vue'

const appStore = useAppStore()

const isCollapse = computed(() => appStore.sidebar.opened)
const showTagsView = computed(() => appStore.tagsView)
const cachedViews = computed(() => appStore.cachedViews)
</script>

<style lang="scss" scoped>
.layout-container {
  position: relative;
  width: 100%;
  height: 100%;
}

.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 1001;
  overflow: hidden;
  transition: width 0.28s;
  width: 210px;
  
  &.sidebar-collapse {
    width: 54px;
  }
}

.main-container {
  min-height: 100%;
  margin-left: 210px;
  transition: margin-left 0.28s;
  
  &.main-container-collapse {
    margin-left: 54px;
  }
}

.navbar {
  position: relative;
  height: 50px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.main-content {
  height: calc(100vh - 50px);
  overflow-y: auto;
  
  .app-main {
    min-height: calc(100vh - 84px);
    width: 100%;
    position: relative;
    overflow: hidden;
    padding: 20px;
  }
}

// 页面切换动画
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.5s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>