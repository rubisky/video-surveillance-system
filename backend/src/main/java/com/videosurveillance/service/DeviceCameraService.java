package com.videosurveillance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.videosurveillance.common.PageResult;
import com.videosurveillance.entity.DeviceCamera;

import java.util.List;

/**
 * 监控设备服务接口
 * 
 * @author Video Surveillance Team
 */
public interface DeviceCameraService extends IService<DeviceCamera> {

    /**
     * 创建设备
     * 
     * @param device 设备信息
     * @return 创建结果
     */
    boolean createDevice(DeviceCamera device);

    /**
     * 更新设备
     * 
     * @param device 设备信息
     * @return 更新结果
     */
    boolean updateDevice(DeviceCamera device);

    /**
     * 删除设备
     * 
     * @param deviceIds 设备ID列表
     * @return 删除结果
     */
    boolean deleteDevices(List<Long> deviceIds);

    /**
     * 分页查询设备列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param deviceName 设备名称
     * @param deviceCode 设备编码
     * @param status 状态
     * @param location 位置
     * @return 分页结果
     */
    PageResult<DeviceCamera> getDeviceList(Integer pageNum, Integer pageSize, String deviceName, String deviceCode, Integer status, String location);

    /**
     * 根据ID获取设备信息
     * 
     * @param deviceId 设备ID
     * @return 设备信息
     */
    DeviceCamera getDeviceById(Long deviceId);

    /**
     * 根据设备编码获取设备信息
     * 
     * @param deviceCode 设备编码
     * @return 设备信息
     */
    DeviceCamera getDeviceByCode(String deviceCode);

    /**
     * 根据IP地址获取设备信息
     * 
     * @param ipAddress IP地址
     * @return 设备信息
     */
    DeviceCamera getDeviceByIpAddress(String ipAddress);

    /**
     * 获取在线设备列表
     * 
     * @return 在线设备列表
     */
    List<DeviceCamera> getOnlineDevices();

    /**
     * 获取离线设备列表
     * 
     * @return 离线设备列表
     */
    List<DeviceCamera> getOfflineDevices();

    /**
     * 更新设备状态
     * 
     * @param deviceId 设备ID
     * @param status 状态
     * @return 更新结果
     */
    boolean updateDeviceStatus(Long deviceId, Integer status);

    /**
     * 更新设备心跳时间
     * 
     * @param deviceId 设备ID
     * @return 更新结果
     */
    boolean updateHeartbeat(Long deviceId);

    /**
     * 批量更新设备状态
     * 
     * @param deviceIds 设备ID列表
     * @param status 状态
     * @return 更新结果
     */
    boolean batchUpdateDeviceStatus(List<Long> deviceIds, Integer status);

    /**
     * 检查超时设备
     * 
     * @param timeoutMinutes 超时时间（分钟）
     * @return 超时设备列表
     */
    List<DeviceCamera> checkTimeoutDevices(Integer timeoutMinutes);

    /**
     * 获取设备统计信息
     * 
     * @return 统计信息
     */
    DeviceStatistics getDeviceStatistics();

    /**
     * 根据位置查询设备
     * 
     * @param location 位置
     * @return 设备列表
     */
    List<DeviceCamera> getDevicesByLocation(String location);

    /**
     * 根据品牌查询设备
     * 
     * @param brand 品牌
     * @return 设备列表
     */
    List<DeviceCamera> getDevicesByBrand(String brand);

    /**
     * 检查设备编码是否存在
     * 
     * @param deviceCode 设备编码
     * @param deviceId 设备ID（排除自身）
     * @return 是否存在
     */
    boolean checkDeviceCodeExists(String deviceCode, Long deviceId);

    /**
     * 检查IP地址是否存在
     * 
     * @param ipAddress IP地址
     * @param deviceId 设备ID（排除自身）
     * @return 是否存在
     */
    boolean checkIpAddressExists(String ipAddress, Long deviceId);

    /**
     * 获取设备总数
     * 
     * @return 设备总数
     */
    int getTotalDeviceCount();

    /**
     * 获取在线设备数
     * 
     * @return 在线设备数
     */
    int getOnlineDeviceCount();

    /**
     * 获取离线设备数
     * 
     * @return 离线设备数
     */
    int getOfflineDeviceCount();

    /**
     * 设备统计信息内部类
     */
    class DeviceStatistics {
        private Integer totalCount;
        private Integer onlineCount;
        private Integer offlineCount;
        private List<BrandCount> brandCounts;

        // Getters and Setters
        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getOnlineCount() {
            return onlineCount;
        }

        public void setOnlineCount(Integer onlineCount) {
            this.onlineCount = onlineCount;
        }

        public Integer getOfflineCount() {
            return offlineCount;
        }

        public void setOfflineCount(Integer offlineCount) {
            this.offlineCount = offlineCount;
        }

        public List<BrandCount> getBrandCounts() {
            return brandCounts;
        }

        public void setBrandCounts(List<BrandCount> brandCounts) {
            this.brandCounts = brandCounts;
        }
    }

    /**
     * 品牌统计内部类
     */
    class BrandCount {
        private String brand;
        private Integer count;

        // Getters and Setters
        public String getBrand() {
            return brand;
        }

        public void setBrand(String brand) {
            this.brand = brand;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}