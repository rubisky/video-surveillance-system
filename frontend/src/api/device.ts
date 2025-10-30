import request from '@/utils/request'
import type { Device } from '@/types/user'

// 获取设备列表
export const getDeviceList = (params: {
  pageNum: number
  pageSize: number
  status?: number
  deviceName?: string
}) => {
  return request({
    url: '/api/device/list',
    method: 'get',
    params
  })
}

// 获取在线设备列表
export const getOnlineDevices = () => {
  return request({
    url: '/api/device/online',
    method: 'get'
  })
}

// 获取设备详情
export const getDeviceById = (deviceId: number) => {
  return request({
    url: `/api/device/${deviceId}`,
    method: 'get'
  })
}

// 添加设备
export const addDevice = (data: Partial<Device>) => {
  return request({
    url: '/api/device',
    method: 'post',
    data
  })
}

// 更新设备
export const updateDevice = (data: Partial<Device>) => {
  return request({
    url: '/api/device',
    method: 'put',
    data
  })
}

// 删除设备
export const deleteDevice = (deviceIds: number[]) => {
  return request({
    url: `/api/device/${deviceIds.join(',')}`,
    method: 'delete'
  })
}

// 获取设备统计
export const getDeviceStatistics = () => {
  return request({
    url: '/api/device/statistics',
    method: 'get'
  })
}

// 检测设备状态
export const checkDeviceStatus = (deviceId: number) => {
  return request({
    url: `/api/device/check-status/${deviceId}`,
    method: 'post'
  })
}

// 批量检测设备状态
export const batchCheckDeviceStatus = (deviceIds: number[]) => {
  return request({
    url: '/api/device/batch-check-status',
    method: 'post',
    data: deviceIds
  })
}

// 搜索设备
export const searchDevices = (keyword: string) => {
  return request({
    url: '/api/device/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取设备连接信息
export const getDeviceConnectionInfo = (deviceId: number) => {
  return request({
    url: `/api/device/connection-info/${deviceId}`,
    method: 'get'
  })
}

// 更新设备状态
export const updateDeviceStatus = (deviceId: number, status: number) => {
  return request({
    url: '/api/device/status',
    method: 'put',
    params: { deviceId, status }
  })
}

// 获取设备概览
export const getDeviceOverview = () => {
  return request({
    url: '/api/device/overview',
    method: 'get'
  })
}