import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo } from '@/api/auth'
import { setToken, getToken, removeToken } from '@/utils/auth'
import type { UserInfo, LoginForm } from '@/types/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  // 计算属性
  const isLogin = computed(() => !!token.value)
  const hasRole = computed(() => (role: string) => roles.value.includes(role))
  const hasPermission = computed(() => (permission: string) => permissions.value.includes(permission))

  // 登录
  const loginAction = async (loginForm: LoginForm) => {
    try {
      const response = await login(loginForm)
      const { token: userToken } = response.data
      token.value = userToken
      setToken(userToken)
      return response
    } catch (error) {
      throw error
    }
  }

  // 获取用户信息
  const getUserInfoAction = async () => {
    try {
      const response = await getUserInfo()
      const { user, roles: userRoles, permissions: userPermissions } = response.data
      
      userInfo.value = user
      roles.value = userRoles
      permissions.value = userPermissions
      
      return response
    } catch (error) {
      throw error
    }
  }

  // 登出
  const logoutAction = async () => {
    try {
      await logout()
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      // 清理状态
      token.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = []
      removeToken()
    }
  }

  // 检查登录状态
  const checkLoginStatus = () => {
    const storedToken = getToken()
    if (storedToken) {
      token.value = storedToken
      // 可以尝试获取用户信息来验证token有效性
      getUserInfoAction().catch(() => {
        // 如果获取失败，清理token
        logoutAction()
      })
    }
  }

  return {
    // 状态
    token,
    userInfo,
    roles,
    permissions,
    // 计算属性
    isLogin,
    hasRole,
    hasPermission,
    // 方法
    loginAction,
    getUserInfoAction,
    logoutAction,
    checkLoginStatus
  }
})