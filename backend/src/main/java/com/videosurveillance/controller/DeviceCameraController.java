package com.videosurveillance.controller;

import com.videosurveillance.common.annotation.Log;
import com.videosurveillance.common.constant.UserConstants;
import com.videosurveillance.common.result.Result;
import com.videosurveillance.common.result.ResultCode;
import com.videosurveillance.entity.DeviceCamera;
import com.videosurveillance.service.DeviceCameraService;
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
 * 监控设备管理控制器
 * 处理监控设备相关的HTTP请求
 */
@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
@Tag(name = "监控设备管理", description = "监控设备管理相关接口")
public class DeviceCameraController extends BaseController {

    private final DeviceCameraService deviceCameraService;

    /**
     * 获取监控设备列表（分页）
     */
    @GetMapping("/list")
    @Operation(summary = "获取设备列表", description = "分页获取监控设备列表")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<IPage<DeviceCamera>> list(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "设备状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "设备名称") @RequestParam(required = false) String deviceName) {
        
        IPage<DeviceCamera> page = deviceCameraService.getDeviceList(pageNum, pageSize, status, deviceName);
        return success(page);
    }

    /**
     * 获取所有在线设备
     */
    @GetMapping("/online")
    @Operation(summary = "获取在线设备", description = "获取所有在线的监控设备")
    public Result<List<DeviceCamera>> getOnlineDevices() {
        List<DeviceCamera> devices = deviceCameraService.getOnlineDevices();
        return success(devices);
    }

    /**
     * 根据ID获取设备详情
     */
    @GetMapping(value = "/{deviceId}")
    @Operation(summary = "获取设备详情", description = "根据设备ID获取设备详细信息")
    public Result<DeviceCamera> getInfo(@PathVariable Long deviceId) {
        DeviceCamera device = deviceCameraService.getDeviceById(deviceId);
        if (device == null) {
            return error("设备不存在");
        }
        return success(device);
    }

    /**
     * 根据设备编码获取设备详情
     */
    @GetMapping("/code/{deviceCode}")
    @Operation(summary = "根据编码获取设备", description = "根据设备编码获取设备信息")
    public Result<DeviceCamera> getByCode(@PathVariable String deviceCode) {
        DeviceCamera device = deviceCameraService.getDeviceByCode(deviceCode);
        if (device == null) {
            return error("设备不存在");
        }
        return success(device);
    }

    /**
     * 新增监控设备
     */
    @PostMapping
    @Operation(summary = "新增设备", description = "添加新的监控设备")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.INSERT)
    public Result<Void> add(@Validated @RequestBody DeviceCamera device) {
        boolean result = deviceCameraService.addDevice(device);
        return result ? success() : error("添加设备失败");
    }

    /**
     * 修改监控设备
     */
    @PutMapping
    @Operation(summary = "修改设备", description = "更新监控设备信息")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> edit(@Validated @RequestBody DeviceCamera device) {
        boolean result = deviceCameraService.updateDevice(device);
        return result ? success() : error("更新设备失败");
    }

    /**
     * 删除监控设备
     */
    @DeleteMapping("/{deviceIds}")
    @Operation(summary = "删除设备", description = "批量删除监控设备")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.DELETE)
    public Result<Void> remove(@PathVariable Long[] deviceIds) {
        if (deviceIds == null || deviceIds.length == 0) {
            return error("请选择要删除的设备");
        }
        
        boolean result = deviceCameraService.batchDeleteDevices(java.util.Arrays.asList(deviceIds));
        return result ? success() : error("删除设备失败");
    }

    /**
     * 获取设备统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取设备统计", description = "获取设备状态统计信息")
    public Result<Map<String, Long>> getStatistics() {
        Map<String, Long> statistics = deviceCameraService.getDeviceStatistics();
        return success(statistics);
    }

    /**
     * 获取设备类型统计
     */
    @GetMapping("/type-statistics")
    @Operation(summary = "获取设备类型统计", description = "获取各类型设备的数量统计")
    public Result<Map<Integer, Long>> getTypeStatistics() {
        Map<Integer, Long> statistics = deviceCameraService.getDeviceTypeStatistics();
        return success(statistics);
    }

    /**
     * 检测设备连接状态
     */
    @PostMapping("/check-status/{deviceId}")
    @Operation(summary = "检测设备状态", description = "检测单个设备的连接状态")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Boolean> checkStatus(@PathVariable Long deviceId) {
        boolean isOnline = deviceCameraService.checkDeviceStatus(deviceId);
        return success(isOnline);
    }

    /**
     * 批量检测设备连接状态
     */
    @PostMapping("/batch-check-status")
    @Operation(summary = "批量检测设备状态", description = "批量检测多个设备的连接状态")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.OTHER)
    public Result<Map<Long, Boolean>> batchCheckStatus(@RequestBody List<Long> deviceIds) {
        Map<Long, Boolean> results = deviceCameraService.batchCheckDeviceStatus(deviceIds);
        return success(results);
    }

    /**
     * 搜索设备
     */
    @GetMapping("/search")
    @Operation(summary = "搜索设备", description = "根据关键词搜索设备")
    public Result<List<DeviceCamera>> search(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<DeviceCamera> devices = deviceCameraService.searchDevices(keyword);
        return success(devices);
    }

    /**
     * 获取设备连接信息
     */
    @GetMapping("/connection-info/{deviceId}")
    @Operation(summary = "获取设备连接信息", description = "获取设备的连接配置信息")
    public Result<Map<String, Object>> getConnectionInfo(@PathVariable Long deviceId) {
        Map<String, Object> connectionInfo = deviceCameraService.getDeviceConnectionInfo(deviceId);
        return success(connectionInfo);
    }

    /**
     * 更新设备状态
     */
    @PutMapping("/status")
    @Operation(summary = "更新设备状态", description = "手动更新设备状态")
    @Log(title = "监控设备管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> updateStatus(
            @Parameter(description = "设备ID") @RequestParam Long deviceId,
            @Parameter(description = "状态值") @RequestParam Integer status) {
        boolean result = deviceCameraService.updateDeviceStatus(deviceId, status);
        return result ? success() : error("更新设备状态失败");
    }

    /**
     * 获取设备状态概览
     */
    @GetMapping("/overview")
    @Operation(summary = "获取设备概览", description = "获取设备状态的总体概览信息")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Long> statistics = deviceCameraService.getDeviceStatistics();
        Map<Integer, Long> typeStatistics = deviceCameraService.getDeviceTypeStatistics();
        List<DeviceCamera> onlineDevices = deviceCameraService.getOnlineDevices();
        
        Map<String, Object> overview = new java.util.HashMap<>();
        overview.put("totalCount", statistics.get("total"));
        overview.put("onlineCount", statistics.get("online"));
        overview.put("offlineCount", statistics.get("offline"));
        overview.put("errorCount", statistics.get("error"));
        overview.put("onlineRate", calculateOnlineRate(statistics));
        overview.put("typeStatistics", typeStatistics);
        overview.put("onlineDevices", onlineDevices);
        
        return success(overview);
    }

    /**
     * 计算在线率
     */
    private String calculateOnlineRate(Map<String, Long> statistics) {
        long total = statistics.get("total");
        long online = statistics.get("online");
        
        if (total == 0) {
            return "0.00%";
        }
        
        double rate = (double) online / total * 100;
        return String.format("%.2f%%", rate);
    }
}