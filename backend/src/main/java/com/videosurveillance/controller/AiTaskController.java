package com.videosurveillance.controller;

import com.videosurveillance.common.annotation.Log;
import com.videosurveillance.common.constant.UserConstants;
import com.videosurveillance.common.result.Result;
import com.videosurveillance.entity.AiTask;
import com.videosurveillance.service.AiTaskService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI任务管理控制器
 * 处理AI任务相关的HTTP请求
 */
@RestController
@RequestMapping("/api/ai-task")
@RequiredArgsConstructor
@Tag(name = "AI任务管理", description = "AI任务管理相关接口")
public class AiTaskController extends BaseController {

    private final AiTaskService aiTaskService;

    /**
     * 获取AI任务列表（分页）
     */
    @GetMapping("/list")
    @Operation(summary = "获取任务列表", description = "分页获取AI任务列表")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<IPage<AiTask>> list(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "任务名称") @RequestParam(required = false) String taskName,
            @Parameter(description = "任务类型") @RequestParam(required = false) Integer taskType,
            @Parameter(description = "任务状态") @RequestParam(required = false) Integer status) {
        
        IPage<AiTask> page = aiTaskService.getTaskList(pageNum, pageSize, taskName, taskType, status);
        return success(page);
    }

    /**
     * 获取运行中的任务
     */
    @GetMapping("/running")
    @Operation(summary = "获取运行中任务", description = "获取所有正在运行的AI任务")
    public Result<List<AiTask>> getRunningTasks() {
        List<AiTask> tasks = aiTaskService.getRunningTasks();
        return success(tasks);
    }

    /**
     * 根据ID获取任务详情
     */
    @GetMapping(value = "/{taskId}")
    @Operation(summary = "获取任务详情", description = "根据任务ID获取任务详细信息")
    public Result<AiTask> getInfo(@PathVariable Long taskId) {
        AiTask task = aiTaskService.getTaskById(taskId);
        if (task == null) {
            return error("任务不存在");
        }
        return success(task);
    }

    /**
     * 根据任务编码获取任务详情
     */
    @GetMapping("/code/{taskCode}")
    @Operation(summary = "根据编码获取任务", description = "根据任务编码获取任务信息")
    public Result<AiTask> getByCode(@PathVariable String taskCode) {
        AiTask task = aiTaskService.getTaskByCode(taskCode);
        if (task == null) {
            return error("任务不存在");
        }
        return success(task);
    }

    /**
     * 创建AI任务
     */
    @PostMapping
    @Operation(summary = "创建任务", description = "创建新的AI分析任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.INSERT)
    public Result<Void> add(@Validated @RequestBody AiTask task) {
        boolean result = aiTaskService.createTask(task);
        return result ? success() : error("创建任务失败");
    }

    /**
     * 更新AI任务
     */
    @PutMapping
    @Operation(summary = "更新任务", description = "更新AI任务信息")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> edit(@Validated @RequestBody AiTask task) {
        boolean result = aiTaskService.updateTask(task);
        return result ? success() : error("更新任务失败");
    }

    /**
     * 删除AI任务
     */
    @DeleteMapping("/{taskIds}")
    @Operation(summary = "删除任务", description = "批量删除AI任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.DELETE)
    public Result<Void> remove(@PathVariable Long[] taskIds) {
        if (taskIds == null || taskIds.length == 0) {
            return error("请选择要删除的任务");
        }
        
        boolean result = aiTaskService.batchDeleteTasks(java.util.Arrays.asList(taskIds));
        return result ? success() : error("删除任务失败");
    }

    /**
     * 启动AI任务
     */
    @PostMapping("/start/{taskId}")
    @Operation(summary = "启动任务", description = "启动指定的AI任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Void> startTask(@PathVariable Long taskId) {
        boolean result = aiTaskService.startTask(taskId);
        return result ? success("任务启动成功") : error("启动任务失败");
    }

    /**
     * 停止AI任务
     */
    @PostMapping("/stop/{taskId}")
    @Operation(summary = "停止任务", description = "停止指定的AI任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Void> stopTask(@PathVariable Long taskId) {
        boolean result = aiTaskService.stopTask(taskId);
        return result ? success("任务停止成功") : error("停止任务失败");
    }

    /**
     * 暂停AI任务
     */
    @PostMapping("/pause/{taskId}")
    @Operation(summary = "暂停任务", description = "暂停指定的AI任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Void> pauseTask(@PathVariable Long taskId) {
        boolean result = aiTaskService.pauseTask(taskId);
        return result ? success("任务暂停成功") : error("暂停任务失败");
    }

    /**
     * 恢复AI任务
     */
    @PostMapping("/resume/{taskId}")
    @Operation(summary = "恢复任务", description = "恢复指定的AI任务")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Void> resumeTask(@PathVariable Long taskId) {
        boolean result = aiTaskService.resumeTask(taskId);
        return result ? success("任务恢复成功") : error("恢复任务失败");
    }

    /**
     * 获取任务状态
     */
    @GetMapping("/status/{taskId}")
    @Operation(summary = "获取任务状态", description = "获取指定任务的状态")
    public Result<Integer> getTaskStatus(@PathVariable Long taskId) {
        Integer status = aiTaskService.getTaskStatus(taskId);
        if (status == null) {
            return error("任务不存在");
        }
        return success(status);
    }

    /**
     * 获取任务进度
     */
    @GetMapping("/progress/{taskId}")
    @Operation(summary = "获取任务进度", description = "获取指定任务的执行进度")
    public Result<Double> getTaskProgress(@PathVariable Long taskId) {
        Double progress = aiTaskService.getTaskProgress(taskId);
        return success(progress);
    }

    /**
     * 获取任务统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取任务统计", description = "获取任务状态统计信息")
    public Result<Map<String, Long>> getStatistics() {
        Map<String, Long> statistics = aiTaskService.getTaskStatistics();
        return success(statistics);
    }

    /**
     * 获取任务类型统计
     */
    @GetMapping("/type-statistics")
    @Operation(summary = "获取任务类型统计", description = "获取各类型任务的数量统计")
    public Result<Map<Integer, Long>> getTypeStatistics() {
        Map<Integer, Long> statistics = aiTaskService.getTaskTypeStatistics();
        return success(statistics);
    }

    /**
     * 获取任务执行结果
     */
    @GetMapping("/result/{taskId}")
    @Operation(summary = "获取任务结果", description = "获取任务的执行结果")
    public Result<Map<String, Object>> getTaskResult(@PathVariable Long taskId) {
        Map<String, Object> result = aiTaskService.getTaskResult(taskId);
        return success(result);
    }

    /**
     * 获取任务日志
     */
    @GetMapping("/logs/{taskId}")
    @Operation(summary = "获取任务日志", description = "获取任务的执行日志")
    public Result<List<String>> getTaskLogs(@PathVariable Long taskId) {
        List<String> logs = aiTaskService.getTaskLogs(taskId);
        return success(logs);
    }

    /**
     * 搜索任务
     */
    @GetMapping("/search")
    @Operation(summary = "搜索任务", description = "根据关键词搜索任务")
    public Result<List<AiTask>> search(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<AiTask> tasks = aiTaskService.searchTasks(keyword);
        return success(tasks);
    }

    /**
     * 获取任务执行历史
     */
    @GetMapping("/history/{taskId}")
    @Operation(summary = "获取执行历史", description = "获取任务的执行历史记录")
    public Result<List<Map<String, Object>>> getTaskExecutionHistory(@PathVariable Long taskId) {
        List<Map<String, Object>> history = aiTaskService.getTaskExecutionHistory(taskId);
        return success(history);
    }

    /**
     * 更新任务进度
     */
    @PutMapping("/progress/{taskId}")
    @Operation(summary = "更新任务进度", description = "更新任务的执行进度")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> updateProgress(
            @PathVariable Long taskId,
            @Parameter(description = "进度值") @RequestParam Double progress) {
        boolean result = aiTaskService.updateTaskProgress(taskId, progress);
        return result ? success() : error("更新任务进度失败");
    }

    /**
     * 更新任务状态
     */
    @PutMapping("/status/{taskId}")
    @Operation(summary = "更新任务状态", description = "更新任务的执行状态")
    @Log(title = "AI任务管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> updateStatus(
            @PathVariable Long taskId,
            @Parameter(description = "状态值") @RequestParam Integer status) {
        boolean result = aiTaskService.updateTaskStatus(taskId, status);
        return result ? success() : error("更新任务状态失败");
    }

    /**
     * 获取任务概览信息
     */
    @GetMapping("/overview")
    @Operation(summary = "获取任务概览", description = "获取任务状态的总体概览信息")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> overview = aiTaskService.getTaskOverview();
        return success(overview);
    }
}