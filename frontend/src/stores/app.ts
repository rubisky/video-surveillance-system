import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏状态
  const sidebar = ref({
    opened: true,
    withoutAnimation: false
  })

  // 设备类型
  const device = ref<'desktop' | 'mobile'>('desktop')

  // 是否显示标签页
  const tagsView = ref(true)

  // 固定头部
  const fixedHeader = ref(true)

  // 缓存的视图
  const cachedViews = ref<string[]>([])

  // 切换侧边栏
  const toggleSidebar = (withoutAnimation = false) => {
    sidebar.value.opened = !sidebar.value.opened
    sidebar.value.withoutAnimation = withoutAnimation
  }

  // 关闭侧边栏
  const closeSidebar = (withoutAnimation = false) => {
    sidebar.value.opened = false
    sidebar.value.withoutAnimation = withoutAnimation
  }

  // 打开侧边栏
  const openSidebar = (withoutAnimation = false) => {
    sidebar.value.opened = true
    sidebar.value.withoutAnimation = withoutAnimation
  }

  // 切换设备类型
  const toggleDevice = (deviceType: 'desktop' | 'mobile') => {
    device.value = deviceType
  }

  // 添加缓存视图
  const addCachedView = (view: string) => {
    if (!cachedViews.value.includes(view)) {
      cachedViews.value.push(view)
    }
  }

  // 删除缓存视图
  const delCachedView = (view: string) => {
    const index = cachedViews.value.indexOf(view)
    if (index > -1) {
      cachedViews.value.splice(index, 1)
    }
  }

  // 删除所有缓存视图
  const delAllCachedViews = () => {
    cachedViews.value = []
  }

  return {
    sidebar,
    device,
    tagsView,
    fixedHeader,
    cachedViews,
    toggleSidebar,
    closeSidebar,
    openSidebar,
    toggleDevice,
    addCachedView,
    delCachedView,
    delAllCachedViews
  }
})