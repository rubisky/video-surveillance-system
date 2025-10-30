package com.videosurveillance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.videosurveillance.common.exception.ServiceException;
import com.videosurveillance.common.result.ResultCode;
import com.videosurveillance.entity.DeviceCamera;
import com.videosurveillance.repository.DeviceCameraMapper;
import com.videosurveillance.service.DeviceCameraService;
import com.videosurveillance.common.utils.DeviceStatusChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 监控设备服务实现类
 * 实现设备管理、状态监控、统计分析等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceCameraServiceImpl extends ServiceImpl<DeviceCameraMapper, DeviceCamera> implements DeviceCameraService {

    private final DeviceCameraMapper deviceCameraMapper;
    private final DeviceStatusChecker deviceStatusChecker;

    /**
     * 分页查询监控设备列表
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'page:' + #pageNum + ':' + #pageSize + ':' + #status + ':' + #deviceName")
    public IPage<DeviceCamera> getDeviceList(Integer pageNum, Integer pageSize, Integer status, String deviceName) {
        Page<DeviceCamera> page = new Page<>(pageNum, pageSize);
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        
        // 按状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按设备名称模糊查询
        if (deviceName != null && !deviceName.isEmpty()) {
            queryWrapper.like("device_name", deviceName);
        }
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc("create_time");
        
        return deviceCameraMapper.selectPage(page, queryWrapper);
    }

    /**
     * 添加监控设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public boolean addDevice(DeviceCamera device) {
        // 参数验证
        if (device == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备信息不能为空");
        }
        
        if (device.getDeviceCode() == null || device.getDeviceCode().trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备编码不能为空");
        }
        
        if (device.getDeviceName() == null || device.getDeviceName().trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备名称不能为空");
        }
        
        if (device.getRtspUrl() == null || device.getRtspUrl().trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "RTSP地址不能为空");
        }
        
        // 检查设备编码是否已存在
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_code", device.getDeviceCode());
        if (deviceCameraMapper.selectCount(queryWrapper) > 0) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备编码已存在");
        }
        
        // 设置默认值
        if (device.getStatus() == null) {
            device.setStatus(0); // 默认离线状态
        }
        
        if (device.getStreamType() == null) {
            device.setStreamType(0); // 默认主码流
        }
        
        device.setCreateTime(LocalDateTime.now());
        device.setUpdateTime(LocalDateTime.now());
        
        // 保存设备信息
        int result = deviceCameraMapper.insert(device);
        
        if (result > 0) {
            log.info("添加监控设备成功：{} - {}", device.getDeviceCode(), device.getDeviceName());
            
            // 异步检测设备状态
            checkDeviceStatusAsync(device.getId());
        }
        
        return result > 0;
    }

    /**
     * 更新监控设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public boolean updateDevice(DeviceCamera device) {
        if (device == null || device.getId() == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        }
        
        DeviceCamera existingDevice = deviceCameraMapper.selectById(device.getId());
        if (existingDevice == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备不存在");
        }
        
        // 检查设备编码是否与其他设备冲突
        if (device.getDeviceCode() != null) {
            QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("device_code", device.getDeviceCode())
                       .ne("id", device.getId());
            if (deviceCameraMapper.selectCount(queryWrapper) > 0) {
                throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备编码已存在");
            }
        }
        
        device.setUpdateTime(LocalDateTime.now());
        
        int result = deviceCameraMapper.updateById(device);
        
        if (result > 0) {
            log.info("更新监控设备成功：{} - {}", device.getDeviceCode(), device.getDeviceName());
            
            // 异步检测设备状态
            checkDeviceStatusAsync(device.getId());
        }
        
        return result > 0;
    }

    /**
     * 删除监控设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public boolean deleteDevice(Long deviceId) {
        if (deviceId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        }
        
        DeviceCamera device = deviceCameraMapper.selectById(deviceId);
        if (device == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备不存在");
        }
        
        int result = deviceCameraMapper.deleteById(deviceId);
        
        if (result > 0) {
            log.info("删除监控设备成功：{} - {}", device.getDeviceCode(), device.getDeviceName());
        }
        
        return result > 0;
    }

    /**
     * 批量删除监控设备
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public boolean batchDeleteDevices(List<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID列表不能为空");
        }
        
        int result = deviceCameraMapper.deleteBatchIds(deviceIds);
        
        if (result > 0) {
            log.info("批量删除监控设备成功，共删除{}个设备", result);
        }
        
        return result > 0;
    }

    /**
     * 根据ID获取设备详情
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'id:' + #deviceId")
    public DeviceCamera getDeviceById(Long deviceId) {
        if (deviceId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        }
        
        return deviceCameraMapper.selectById(deviceId);
    }

    /**
     * 根据设备编码获取设备详情
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'code:' + #deviceCode")
    public DeviceCamera getDeviceByCode(String deviceCode) {
        if (deviceCode == null || deviceCode.trim().isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备编码不能为空");
        }
        
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_code", deviceCode);
        
        return deviceCameraMapper.selectOne(queryWrapper);
    }

    /**
     * 获取设备状态统计
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'stats'")
    public Map<String, Long> getDeviceStatistics() {
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        
        // 总设备数
        long totalCount = deviceCameraMapper.selectCount(null);
        
        // 在线设备数
        queryWrapper.eq("status", 1);
        long onlineCount = deviceCameraMapper.selectCount(queryWrapper);
        
        // 离线设备数
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 0);
        long offlineCount = deviceCameraMapper.selectCount(queryWrapper);
        
        // 异常设备数
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 2);
        long errorCount = deviceCameraMapper.selectCount(queryWrapper);
        
        return Map.of(
            "total", totalCount,
            "online", onlineCount,
            "offline", offlineCount,
            "error", errorCount
        );
    }

    /**
     * 检测设备连接状态
     */
    @Override
    public boolean checkDeviceStatus(Long deviceId) {
        if (deviceId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        }
        
        DeviceCamera device = deviceCameraMapper.selectById(deviceId);
        if (device == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备不存在");
        }
        
        boolean isOnline = deviceStatusChecker.checkDeviceConnectivity(device);
        
        // 更新设备状态
        DeviceCamera updateDevice = new DeviceCamera();
        updateDevice.setId(deviceId);
        updateDevice.setStatus(isOnline ? 1 : 0);
        updateDevice.setLastCheckTime(LocalDateTime.now());
        updateDevice.setUpdateTime(LocalDateTime.now());
        
        deviceCameraMapper.updateById(updateDevice);
        
        log.info("设备状态检测完成：{} - 状态：{}", device.getDeviceName(), 
                isOnline ? "在线" : "离线");
        
        return isOnline;
    }

    /**
     * 批量检测设备连接状态
     */
    @Override
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public Map<Long, Boolean> batchCheckDeviceStatus(List<Long> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID列表不能为空");
        }
        
        List<DeviceCamera> devices = deviceCameraMapper.selectBatchIds(deviceIds);
        
        return devices.parallelStream()
                     .collect(Collectors.toMap(
                         DeviceCamera::getId,
                         device -> {
                             boolean isOnline = deviceStatusChecker.checkDeviceConnectivity(device);
                             
                             // 更新设备状态
                             DeviceCamera updateDevice = new DeviceCamera();
                             updateDevice.setId(device.getId());
                             updateDevice.setStatus(isOnline ? 1 : 0);
                             updateDevice.setLastCheckTime(LocalDateTime.now());
                             updateDevice.setUpdateTime(LocalDateTime.now());
                             
                             deviceCameraMapper.updateById(updateDevice);
                             
                             return isOnline;
                         }
                     ));
    }

    /**
     * 获取所有在线设备
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'onlineDevices'")
    public List<DeviceCamera> getOnlineDevices() {
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        return deviceCameraMapper.selectList(queryWrapper);
    }

    /**
     * 获取设备类型统计
     */
    @Override
    @Cacheable(value = "deviceCamera", key = "'typeStats'")
    public Map<Integer, Long> getDeviceTypeStatistics() {
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("device_type", "count(*) as count");
        queryWrapper.groupBy("device_type");
        
        List<Map<String, Object>> result = deviceCameraMapper.selectMaps(queryWrapper);
        
        return result.stream()
                    .collect(Collectors.toMap(
                        map -> (Integer) map.get("device_type"),
                        map -> (Long) map.get("count")
                    ));
    }

    /**
     * 异步检测设备状态
     */
    private void checkDeviceStatusAsync(Long deviceId) {
        // 使用线程池异步执行状态检测，避免阻塞主线程
        new Thread(() -> {
            try {
                Thread.sleep(1000); // 延迟1秒执行，确保事务提交
                checkDeviceStatus(deviceId);
            } catch (Exception e) {
                log.error("异步检测设备状态失败：deviceId={}", deviceId, e);
            }
        }).start();
    }

    /**
     * 搜索设备
     */
    @Override
    public List<DeviceCamera> searchDevices(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return deviceCameraMapper.selectList(null);
        }
        
        QueryWrapper<DeviceCamera> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("device_name", keyword)
                   .or()
                   .like("device_code", keyword)
                   .or()
                   .like("ip_address", keyword)
                   .or()
                   .like("location", keyword);
        
        return deviceCameraMapper.selectList(queryWrapper);
    }

    /**
     * 获取设备连接信息
     */
    @Override
    public Map<String, Object> getDeviceConnectionInfo(Long deviceId) {
        if (deviceId == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID不能为空");
        }
        
        DeviceCamera device = deviceCameraMapper.selectById(deviceId);
        if (device == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备不存在");
        }
        
        Map<String, Object> connectionInfo = Map.of(
            "deviceCode", device.getDeviceCode(),
            "deviceName", device.getDeviceName(),
            "rtspUrl", device.getRtspUrl(),
            "rtmpUrl", device.getRtmpUrl(),
            "gb28181Code", device.getGb28181Code(),
            "ipAddress", device.getIpAddress(),
            "port", device.getPort(),
            "username", device.getUsername(),
            "password", device.getPassword(),
            "streamType", device.getStreamType(),
            "protocolType", device.getProtocolType()
        );
        
        return connectionInfo;
    }

    /**
     * 更新设备状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "deviceCamera", allEntries = true)
    public boolean updateDeviceStatus(Long deviceId, Integer status) {
        if (deviceId == null || status == null) {
            throw new ServiceException(ResultCode.PARAM_ERROR, "设备ID和状态不能为空");
        }
        
        DeviceCamera device = deviceCameraMapper.selectById(deviceId);
        if (device == null) {
            throw new ServiceException(ResultCode.BUSINESS_ERROR, "设备不存在");
        }
        
        DeviceCamera updateDevice = new DeviceCamera();
        updateDevice.setId(deviceId);
        updateDevice.setStatus(status);
        updateDevice.setUpdateTime(LocalDateTime.now());
        
        if (status == 1) {
            updateDevice.setLastOnlineTime(LocalDateTime.now());
        }
        
        int result = deviceCameraMapper.updateById(updateDevice);
        
        if (result > 0) {
            log.info("更新设备状态成功：{} - 新状态：{}", device.getDeviceName(), 
                    status == 0 ? "离线" : status == 1 ? "在线" : "异常");
        }
        
        return result > 0;
    }
}