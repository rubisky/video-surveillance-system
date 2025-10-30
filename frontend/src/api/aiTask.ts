import request from '@/utils/request'
import type { AiTask } from '@/types/user'

// 获取AI任务列表
export const getAiTaskList = (params: {
  pageNum: number
  pageSize: number
  taskName?: string
  taskType?: number
  status?: number
}) => {
  return request({
    url: '/api/ai-task/list',
    method: 'get',
    params
  })
}

// 获取运行中的任务
export const getRunningTasks = () => {
  return request({
    url: '/api/ai-task/running',
    method: 'get'
  })
}

// 获取任务详情
export const getAiTaskById = (taskId: number) => {
  return request({
    url: `/api/ai-task/${taskId}`,
    method: 'get'
  })
}

// 创建任务
export const createAiTask = (data: Partial<AiTask>) => {
  return request({
    url: '/api/ai-task',
    method: 'post',
    data
  })
}

// 更新任务
export const updateAiTask = (data: Partial<AiTask>) => {
  return request({
    url: '/api/ai-task',
    method: 'put',
    data
  })
}

// 删除任务
export const deleteAiTask = (taskIds: number[]) => {
  return request({
    url: `/api/ai-task/${taskIds.join(',')}`,
    method: 'delete'
  })
}

// 启动任务
export const startAiTask = (taskId: number) => {
  return request({
    url: `/api/ai-task/start/${taskId}`,
    method: 'post'
  })
}

// 停止任务
export const stopAiTask = (taskId: number) => {
  return request({
    url: `/api/ai-task/stop/${taskId}`,
    method: 'post'
  })
}

// 暂停任务
export const pauseAiTask = (taskId: number) => {
  return request({
    url: `/api/ai-task/pause/${taskId}`,
    method: 'post'
  })
}

// 恢复任务
export const resumeAiTask = (taskId: number) => {
  return request({
    url: `/api/ai-task/resume/${taskId}`,
    method: 'post'
  })
}

// 获取任务状态
export const getAiTaskStatus = (taskId: number) => {
  return request({
    url: `/api/ai-task/status/${taskId}`,
    method: 'get'
  })
}

// 获取任务进度
export const getAiTaskProgress = (taskId: number) => {
  return request({
    url: `/api/ai-task/progress/${taskId}`,
    method: 'get'
  })
}

// 获取任务统计
export const getAiTaskStatistics = () => {
  return request({
    url: '/api/ai-task/statistics',
    method: 'get'
  })
}

// 获取任务类型统计
export const getAiTaskTypeStatistics = () => {
  return request({
    url: '/api/ai-task/type-statistics',
    method: 'get'
  })
}

// 获取任务结果
export const getAiTaskResult = (taskId: number) => {
  return request({
    url: `/api/ai-task/result/${taskId}`,
    method: 'get'
  })
}

// 获取任务日志
export const getAiTaskLogs = (taskId: number) => {
  return request({
    url: `/api/ai-task/logs/${taskId}`,
    method: 'get'
  })
}

// 搜索任务
export const searchAiTasks = (keyword: string) => {
  return request({
    url: '/api/ai-task/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取任务执行历史
export const getAiTaskExecutionHistory = (taskId: number) => {
  return request({
    url: `/api/ai-task/history/${taskId}`,
    method: 'get'
  })
}

// 更新任务进度
export const updateAiTaskProgress = (taskId: number, progress: number) => {
  return request({
    url: `/api/ai-task/progress/${taskId}`,
    method: 'put',
    params: { progress }
  })
}

// 更新任务状态
export const updateAiTaskStatus = (taskId: number, status: number) => {
  return request({
    url: `/api/ai-task/status/${taskId}`,
    method: 'put',
    params: { status }
  })
}

// 获取任务概览
export const getAiTaskOverview = () => {
  return request({
    url: '/api/ai-task/overview',
    method: 'get'
  })
}