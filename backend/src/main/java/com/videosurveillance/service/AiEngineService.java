package com.videosurveillance.service;

import com.videosurveillance.entity.AiTask;

import java.util.List;
import java.util.Map;

/**
 * AI引擎服务接口
 * 定义与AI大模型引擎交互的业务方法
 */
public interface AiEngineService {

    /**
     * 启动AI任务
     */
    boolean startTask(AiTask task);

    /**
     * 停止AI任务
     */
    boolean stopTask(AiTask task);

    /**
     * 暂停AI任务
     */
    boolean pauseTask(AiTask task);

    /**
     * 恢复AI任务
     */
    boolean resumeTask(AiTask task);

    /**
     * 获取任务状态
     */
    Integer getTaskStatus(AiTask task);

    /**
     * 获取任务进度
     */
    Double getTaskProgress(AiTask task);

    /**
     * 获取任务结果
     */
    Map<String, Object> getTaskResult(AiTask task);

    /**
     * 获取任务日志
     */
    List<String> getTaskLogs(AiTask task);

    /**
     * 人脸检测
     */
    Map<String, Object> detectFace(String imagePath);

    /**
     * 人体检测
     */
    Map<String, Object> detectPerson(String imagePath);

    /**
     * 步态识别
     */
    Map<String, Object> detectGait(String videoPath);

    /**
     * 车辆检测
     */
    Map<String, Object> detectVehicle(String imagePath);

    /**
     * 行为分析
     */
    Map<String, Object> analyzeBehavior(String videoPath);

    /**
     * 衣着特征分析
     */
    Map<String, Object> analyzeClothing(String imagePath);

    /**
     * 车辆特征分析
     */
    Map<String, Object> analyzeVehicleFeatures(String imagePath);

    /**
     * 实时视频分析
     */
    boolean analyzeRealtimeVideo(String rtspUrl, Integer analysisType);

    /**
     * 批量图像分析
     */
    Map<String, Object> batchAnalyzeImages(List<String> imagePaths, Integer analysisType);

    /**
     * 获取引擎状态
     */
    Map<String, Object> getEngineStatus();

    /**
     * 获取支持的模型列表
     */
    List<Map<String, Object>> getSupportedModels();

    /**
     * 重新加载模型
     */
    boolean reloadModel(String modelName);

    /**
     * 获取GPU使用情况
     */
    Map<String, Object> getGpuUsage();

    /**
     * 获取内存使用情况
     */
    Map<String, Object> getMemoryUsage();

    /**
     * 健康检查
     */
    boolean healthCheck();
}