package com.videosurveillance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.videosurveillance.common.exception.ServiceException;
import com.videosurveillance.common.result.ResultCode;
import com.videosurveillance.entity.AiTask;
import com.videosurveillance.repository.AiTaskMapper;
import com.videosurveillance.service.AiTaskService;
import com.videosurveillance.service.AiEngineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * AI任务服务实现类
 * 实现AI任务相关的业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTaskServiceImpl extends ServiceImpl<AiTaskMapper, AiTask> implements AiTaskService {

    private final AiTaskMapper aiTaskMapper;
    private final AiEngineService aiEngineService;
    
    // 任务执行状态缓存
    private final Map<Long, TaskExecutionInfo> taskExecutionCache = new ConcurrentHashMap<>();

    /**
     * 任务执行信息内部类
     */
    private static class TaskExecutionInfo {
        private Integer status;
        private Double progress;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private List<String> logs;
        private Map<String, Object> result;

        public TaskExecutionInfo() {
            this.logs = new ArrayList<>();
            this.result = new HashMap<>();
            this.startTime = LocalDateTime.now();
        }
    }

    /**
     * 分页查询AI任务列表
     */
    @Override
    @Cacheable(value = "aiTask", key = "'page:' + #pageNum + ':' + #pageSize + ':' + #taskName + ':' + #taskType + ':' + #status")
    public IPage<AiTask> getTaskList(Integer pageNum, Integer pageSize, String taskName, Integer taskType, Integer status) {
        Page<AiTask> page = new Page<>(pageNum, pageSize);
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        
        // 按任务名称筛选
        if (taskName != null && !taskName.isEmpty()) {
            queryWrapper.like("task_name", taskName);
        }
        
        // 按任务类型筛选
        if (taskType != null) {
            queryWrapper.eq("task_type", taskType);
        }
        
        // 按状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        
        return aiTaskMapper.selectPage(page, queryWrapper);
    }

    /**
     * 创建AI分析任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean createTask(AiTask task) {
        // 参数验证
        if (task == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务信息不能为空");
        }
        
        if (task.getTaskCode() == null || task.getTaskCode().trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务编码不能为空");
        }
        
        if (task.getTaskName() == null || task.getTaskName().trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务名称不能为空");
        }
        
        if (task.getTaskType() == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务类型不能为空");
        }
        
        // 检查任务编码是否已存在
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_code", task.getTaskCode());
        if (aiTaskMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务编码已存在");
        }
        
        // 设置默认值
        if (task.getStatus() == null) {
            task.setStatus(0); // 默认待运行状态
        }
        
        if (task.getProgress() == null) {
            task.setProgress(0.0);
        }
        
        if (task.getPriority() == null) {
            task.setPriority(5); // 默认中等优先级
        }
        
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        
        // 保存任务信息
        int result = aiTaskMapper.insert(task);
        
        if (result > 0) {
            log.info("创建AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
        }
        
        return result > 0;
    }

    /**
     * 更新AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean updateTask(AiTask task) {
        if (task == null || task.getId() == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask existingTask = aiTaskMapper.selectById(task.getId());
        if (existingTask == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 检查任务编码是否与其他任务冲突
        if (task.getTaskCode() != null) {
            QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("task_code", task.getTaskCode())
                       .ne("id", task.getId());
            if (aiTaskMapper.selectCount(queryWrapper) > 0) {
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务编码已存在");
            }
        }
        
        task.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(task);
        
        if (result > 0) {
            log.info("更新AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
        }
        
        return result > 0;
    }

    /**
     * 删除AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean deleteTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 检查任务是否在运行中
        if (task.getStatus() == 1) { // 运行中
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务正在运行中，无法删除");
        }
        
        int result = aiTaskMapper.deleteById(taskId);
        
        if (result > 0) {
            log.info("删除AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
            // 清理执行缓存
            taskExecutionCache.remove(taskId);
        }
        
        return result > 0;
    }

    /**
     * 批量删除AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean batchDeleteTasks(List<Long> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID列表不能为空");
        }
        
        // 检查是否有运行中的任务
        List<AiTask> tasks = aiTaskMapper.selectBatchIds(taskIds);
        boolean hasRunningTask = tasks.stream()
                .anyMatch(task -> task.getStatus() == 1);
        
        if (hasRunningTask) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "包含正在运行的任务，无法批量删除");
        }
        
        int result = aiTaskMapper.deleteBatchIds(taskIds);
        
        if (result > 0) {
            log.info("批量删除AI任务成功，共删除{}个任务", result);
            // 清理执行缓存
            taskIds.forEach(taskExecutionCache::remove);
        }
        
        return result > 0;
    }

    /**
     * 根据ID获取任务详情
     */
    @Override
    @Cacheable(value = "aiTask", key = "'id:' + #taskId")
    public AiTask getTaskById(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        return aiTaskMapper.selectById(taskId);
    }

    /**
     * 根据任务编码获取任务详情
     */
    @Override
    @Cacheable(value = "aiTask", key = "'code:' + #taskCode")
    public AiTask getTaskByCode(String taskCode) {
        if (taskCode == null || taskCode.trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务编码不能为空");
        }
        
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("task_code", taskCode);
        
        return aiTaskMapper.selectOne(queryWrapper);
    }

    /**
     * 启动AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean startTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 检查任务是否已在运行
        if (task.getStatus() == 1) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务已在运行中");
        }
        
        // 更新任务状态为运行中
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setStatus(1); // 运行中
        updateTask.setStartTime(LocalDateTime.now());
        updateTask.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(updateTask);
        
        if (result > 0) {
            // 初始化执行信息缓存
            TaskExecutionInfo executionInfo = new TaskExecutionInfo();
            executionInfo.status = 1;
            executionInfo.progress = 0.0;
            taskExecutionCache.put(taskId, executionInfo);
            
            // 调用AI引擎开始执行任务
            try {
                aiEngineService.startTask(task);
                log.info("启动AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
            } catch (Exception e) {
                log.error("调用AI引擎启动任务失败：{}", e.getMessage());
                // 回滚状态
                updateTask.setStatus(3); // 失败
                aiTaskMapper.updateById(updateTask);
                taskExecutionCache.remove(taskId);
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "启动任务失败：" + e.getMessage());
            }
        }
        
        return result > 0;
    }

    /**
     * 停止AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean stopTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 更新任务状态为停止
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setStatus(4); // 已停止
        updateTask.setEndTime(LocalDateTime.now());
        updateTask.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(updateTask);
        
        if (result > 0) {
            // 调用AI引擎停止任务
            try {
                aiEngineService.stopTask(task);
                
                // 清理执行缓存
                TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
                if (executionInfo != null) {
                    executionInfo.status = 4;
                    executionInfo.endTime = LocalDateTime.now();
                }
                
                log.info("停止AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
            } catch (Exception e) {
                log.error("调用AI引擎停止任务失败：{}", e.getMessage());
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "停止任务失败：" + e.getMessage());
            }
        }
        
        return result > 0;
    }

    /**
     * 暂停AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean pauseTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 检查任务是否在运行
        if (task.getStatus() != 1) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "只有运行中的任务才能暂停");
        }
        
        // 更新任务状态为暂停
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setStatus(2); // 暂停
        updateTask.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(updateTask);
        
        if (result > 0) {
            // 调用AI引擎暂停任务
            try {
                aiEngineService.pauseTask(task);
                
                // 更新执行缓存
                TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
                if (executionInfo != null) {
                    executionInfo.status = 2;
                }
                
                log.info("暂停AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
            } catch (Exception e) {
                log.error("调用AI引擎暂停任务失败：{}", e.getMessage());
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "暂停任务失败：" + e.getMessage());
            }
        }
        
        return result > 0;
    }

    /**
     * 恢复AI任务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean resumeTask(Long taskId) {
        if (taskId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "任务ID不能为空");
        }
        
        AiTask task = aiTaskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "任务不存在");
        }
        
        // 检查任务是否在暂停状态
        if (task.getStatus() != 2) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "只有暂停的任务才能恢复");
        }
        
        // 更新任务状态为运行中
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setStatus(1); // 运行中
        updateTask.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(updateTask);
        
        if (result > 0) {
            // 调用AI引擎恢复任务
            try {
                aiEngineService.resumeTask(task);
                
                // 更新执行缓存
                TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
                if (executionInfo != null) {
                    executionInfo.status = 1;
                }
                
                log.info("恢复AI任务成功：{} - {}", task.getTaskCode(), task.getTaskName());
            } catch (Exception e) {
                log.error("调用AI引擎恢复任务失败：{}", e.getMessage());
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "恢复任务失败：" + e.getMessage());
            }
        }
        
        return result > 0;
    }

    /**
     * 获取任务状态
     */
    @Override
    public Integer getTaskStatus(Long taskId) {
        AiTask task = getTaskById(taskId);
        return task != null ? task.getStatus() : null;
    }

    /**
     * 获取任务进度
     */
    @Override
    public Double getTaskProgress(Long taskId) {
        // 先从缓存中获取
        TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
        if (executionInfo != null) {
            return executionInfo.progress;
        }
        
        // 缓存中没有则从数据库获取
        AiTask task = getTaskById(taskId);
        return task != null ? task.getProgress() : 0.0;
    }

    /**
     * 获取任务统计信息
     */
    @Override
    @Cacheable(value = "aiTask", key = "'stats'")
    public Map<String, Long> getTaskStatistics() {
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        
        // 总任务数
        long totalCount = aiTaskMapper.selectCount(null);
        
        // 运行中任务数
        queryWrapper.eq("status", 1);
        long runningCount = aiTaskMapper.selectCount(queryWrapper);
        
        // 待运行任务数
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0);
        long pendingCount = aiTaskMapper.selectCount(queryWrapper);
        
        // 已完成任务数
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 5);
        long completedCount = aiTaskMapper.selectCount(queryWrapper);
        
        // 失败任务数
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 3);
        long failedCount = aiTaskMapper.selectCount(queryWrapper);
        
        return Map.of(
            "total", totalCount,
            "running", runningCount,
            "pending", pendingCount,
            "completed", completedCount,
            "failed", failedCount
        );
    }

    /**
     * 获取任务类型统计
     */
    @Override
    @Cacheable(value = "aiTask", key = "'typeStats'")
    public Map<Integer, Long> getTaskTypeStatistics() {
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("task_type", "count(*) as count");
        queryWrapper.groupBy("task_type");
        
        List<Map<String, Object>> result = aiTaskMapper.selectMaps(queryWrapper);
        
        return result.stream()
                    .collect(Collectors.toMap(
                        map -> (Integer) map.get("task_type"),
                        map -> (Long) map.get("count")
                    ));
    }

    /**
     * 获取运行中的任务
     */
    @Override
    public List<AiTask> getRunningTasks() {
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 运行中
        return aiTaskMapper.selectList(queryWrapper);
    }

    /**
     * 获取任务执行结果
     */
    @Override
    public Map<String, Object> getTaskResult(Long taskId) {
        TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
        if (executionInfo != null && executionInfo.result != null) {
            return executionInfo.result;
        }
        
        // 如果缓存中没有，调用AI引擎获取结果
        AiTask task = getTaskById(taskId);
        if (task != null) {
            try {
                return aiEngineService.getTaskResult(task);
            } catch (Exception e) {
                log.error("获取任务结果失败：{}", e.getMessage());
            }
        }
        
        return new HashMap<>();
    }

    /**
     * 获取任务日志
     */
    @Override
    public List<String> getTaskLogs(Long taskId) {
        TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
        if (executionInfo != null && executionInfo.logs != null) {
            return new ArrayList<>(executionInfo.logs);
        }
        
        return new ArrayList<>();
    }

    /**
     * 搜索任务
     */
    @Override
    public List<AiTask> searchTasks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return aiTaskMapper.selectList(null);
        }
        
        QueryWrapper<AiTask> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("task_name", keyword)
                   .or()
                   .like("task_code", keyword)
                   .or()
                   .like("description", keyword);
        
        return aiTaskMapper.selectList(queryWrapper);
    }

    /**
     * 获取任务执行历史
     */
    @Override
    public List<Map<String, Object>> getTaskExecutionHistory(Long taskId) {
        // 这里应该从任务执行历史表中查询
        // 简化实现，返回模拟数据
        List<Map<String, Object>> history = new ArrayList<>();
        
        Map<String, Object> record = new HashMap<>();
        record.put("executionTime", LocalDateTime.now());
        record.put("status", "completed");
        record.put("duration", 1200); // 秒
        record.put("resultCount", 150);
        
        history.add(record);
        
        return history;
    }

    /**
     * 更新任务进度
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTaskProgress(Long taskId, Double progress) {
        if (taskId == null || progress == null) {
            return false;
        }
        
        // 更新数据库
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setProgress(progress);
        updateTask.setUpdateTime(LocalDateTime.now());
        
        int result = aiTaskMapper.updateById(updateTask);
        
        // 更新缓存
        TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
        if (executionInfo != null) {
            executionInfo.progress = progress;
        }
        
        return result > 0;
    }

    /**
     * 更新任务状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "aiTask", allEntries = true)
    public boolean updateTaskStatus(Long taskId, Integer status) {
        if (taskId == null || status == null) {
            return false;
        }
        
        AiTask updateTask = new AiTask();
        updateTask.setId(taskId);
        updateTask.setStatus(status);
        updateTask.setUpdateTime(LocalDateTime.now());
        
        // 如果是完成或失败状态，设置结束时间
        if (status == 5 || status == 3) {
            updateTask.setEndTime(LocalDateTime.now());
        }
        
        int result = aiTaskMapper.updateById(updateTask);
        
        // 更新缓存
        TaskExecutionInfo executionInfo = taskExecutionCache.get(taskId);
        if (executionInfo != null) {
            executionInfo.status = status;
            if (status == 5 || status == 3) {
                executionInfo.endTime = LocalDateTime.now();
            }
        }
        
        return result > 0;
    }

    /**
     * 获取任务概览信息
     */
    @Override
    public Map<String, Object> getTaskOverview() {
        Map<String, Long> statistics = getTaskStatistics();
        Map<Integer, Long> typeStatistics = getTaskTypeStatistics();
        List<AiTask> runningTasks = getRunningTasks();
        
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalCount", statistics.get("total"));
        overview.put("runningCount", statistics.get("running"));
        overview.put("pendingCount", statistics.get("pending"));
        overview.put("completedCount", statistics.get("completed"));
        overview.put("failedCount", statistics.get("failed"));
        overview.put("completionRate", calculateCompletionRate(statistics));
        overview.put("typeStatistics", typeStatistics);
        overview.put("runningTasks", runningTasks);
        
        return overview;
    }

    /**
     * 计算任务完成率
     */
    private String calculateCompletionRate(Map<String, Long> statistics) {
        long total = statistics.get("total");
        long completed = statistics.get("completed");
        
        if (total == 0) {
            return "0.00%";
        }
        
        double rate = (double) completed / total * 100;
        return String.format("%.2f%%", rate);
    }
}