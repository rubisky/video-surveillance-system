package com.videosurveillance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.videosurveillance.entity.AiTask;

import java.util.List;
import java.util.Map;

/**
 * AI任务服务接口
 * 定义AI任务相关的业务方法
 */
public interface AiTaskService extends IService<AiTask> {

    /**
     * 分页查询AI任务列表
     */
    IPage<AiTask> getTaskList(Integer pageNum, Integer pageSize, String taskName, Integer taskType, Integer status);

    /**
     * 创建AI分析任务
     */
    boolean createTask(AiTask task);

    /**
     * 更新AI任务
     */
    boolean updateTask(AiTask task);

    /**
     * 删除AI任务
     */
    boolean deleteTask(Long taskId);

    /**
     * 批量删除AI任务
     */
    boolean batchDeleteTasks(List<Long> taskIds);

    /**
     * 根据ID获取任务详情
     */
    AiTask getTaskById(Long taskId);

    /**
     * 根据任务编码获取任务详情
     */
    AiTask getTaskByCode(String taskCode);

    /**
     * 启动AI任务
     */
    boolean startTask(Long taskId);

    /**
     * 停止AI任务
     */
    boolean stopTask(Long taskId);

    /**
     * 暂停AI任务
     */
    boolean pauseTask(Long taskId);

    /**
     * 恢复AI任务
     */
    boolean resumeTask(Long taskId);

    /**
     * 获取任务状态
     */
    Integer getTaskStatus(Long taskId);

    /**
     * 获取任务进度
     */
    Double getTaskProgress(Long taskId);

    /**
     * 获取任务统计信息
     */
    Map<String, Long> getTaskStatistics();

    /**
     * 获取任务类型统计
     */
    Map<Integer, Long> getTaskTypeStatistics();

    /**
     * 获取运行中的任务
     */
    List<AiTask> getRunningTasks();

    /**
     * 获取任务执行结果
     */
    Map<String, Object> getTaskResult(Long taskId);

    /**
     * 获取任务日志
     */
    List<String> getTaskLogs(Long taskId);

    /**
     * 搜索任务
     */
    List<AiTask> searchTasks(String keyword);

    /**
     * 获取任务执行历史
     */
    List<Map<String, Object>> getTaskExecutionHistory(Long taskId);

    /**
     * 更新任务进度
     */
    boolean updateTaskProgress(Long taskId, Double progress);

    /**
     * 更新任务状态
     */
    boolean updateTaskStatus(Long taskId, Integer status);

    /**
     * 获取任务概览信息
     */
    Map<String, Object> getTaskOverview();
}