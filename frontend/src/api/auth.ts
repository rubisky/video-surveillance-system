import request from '@/utils/request'
import type { LoginForm, UserInfo } from '@/types/user'

// 登录
export const login = (data: LoginForm) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 获取用户信息
export const getUserInfo = () => {
  return request({
    url: '/auth/getInfo',
    method: 'get'
  })
}

// 登出
export const logout = () => {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取验证码
export const getCaptcha = () => {
  return request({
    url: '/captcha/get',
    method: 'get'
  })
}

// 刷新token
export const refreshToken = () => {
  return request({
    url: '/auth/refresh',
    method: 'post'
  })
}