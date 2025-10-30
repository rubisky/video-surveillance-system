package com.videosurveillance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.videosurveillance.entity.DeviceCamera;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监控设备数据访问层
 * 
 * @author Video Surveillance Team
 */
@Mapper
public interface DeviceCameraMapper extends BaseMapper<DeviceCamera> {

    /**
     * 根据设备编码查询设备
     * 
     * @param deviceCode 设备编码
     * @return 设备信息
     */
    @Select("SELECT * FROM device_camera WHERE device_code = #{deviceCode} AND del_flag = 0")
    DeviceCamera selectByDeviceCode(@Param("deviceCode") String deviceCode);

    /**
     * 根据IP地址查询设备
     * 
     * @param ipAddress IP地址
     * @return 设备信息
     */
    @Select("SELECT * FROM device_camera WHERE ip_address = #{ipAddress} AND del_flag = 0")
    DeviceCamera selectByIpAddress(@Param("ipAddress") String ipAddress);

    /**
     * 查询在线设备列表
     * 
     * @return 在线设备列表
     */
    @Select("SELECT * FROM device_camera WHERE status = 1 AND del_flag = 0")
    List<DeviceCamera> selectOnlineDevices();

    /**
     * 查询离线设备列表
     * 
     * @return 离线设备列表
     */
    @Select("SELECT * FROM device_camera WHERE status = 0 AND del_flag = 0")
    List<DeviceCamera> selectOfflineDevices();

    /**
     * 更新设备状态
     * 
     * @param deviceId 设备ID
     * @param status 状态
     * @return 更新结果
     */
    @Update("UPDATE device_camera SET status = #{status} WHERE device_id = #{deviceId}")
    int updateStatus(@Param("deviceId") Long deviceId, @Param("status") Integer status);

    /**
     * 更新设备心跳时间
     * 
     * @param deviceId 设备ID
     * @param heartbeatTime 心跳时间
     * @return 更新结果
     */
    @Update("UPDATE device_camera SET last_heartbeat = #{heartbeatTime} WHERE device_id = #{deviceId}")
    int updateHeartbeat(@Param("deviceId") Long deviceId, @Param("heartbeatTime") LocalDateTime heartbeatTime);

    /**
     * 批量更新设备状态
     * 
     * @param deviceIds 设备ID列表
     * @param status 状态
     * @return 更新结果
     */
    int updateStatusBatch(@Param("deviceIds") List<Long> deviceIds, @Param("status") Integer status);

    /**
     * 查询超时未心跳的设备
     * 
     * @param timeoutMinutes 超时时间（分钟）
     * @return 超时设备列表
     */
    @Select("SELECT * FROM device_camera WHERE status = 1 AND (last_heartbeat IS NULL OR last_heartbeat < DATE_SUB(NOW(), INTERVAL #{timeoutMinutes} MINUTE)) AND del_flag = 0")
    List<DeviceCamera> selectTimeoutDevices(@Param("timeoutMinutes") Integer timeoutMinutes);

    /**
     * 根据位置查询设备
     * 
     * @param location 位置
     * @return 设备列表
     */
    @Select("SELECT * FROM device_camera WHERE location LIKE CONCAT('%', #{location}, '%') AND del_flag = 0")
    List<DeviceCamera> selectByLocation(@Param("location") String location);

    /**
     * 根据品牌查询设备
     * 
     * @param brand 品牌
     * @return 设备列表
     */
    @Select("SELECT * FROM device_camera WHERE brand = #{brand} AND del_flag = 0")
    List<DeviceCamera> selectByBrand(@Param("brand") String brand);

    /**
     * 查询设备统计信息
     * 
     * @return 统计信息
     */
    @Select("SELECT 
            COUNT(*) as total_count,
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as online_count,
            SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as offline_count,
            brand,
            COUNT(*) as brand_count
            FROM device_camera 
            WHERE del_flag = 0 
            GROUP BY brand")
    List<DeviceStatistics> selectDeviceStatistics();

    /**
     * 分页查询设备列表
     * 
     * @param page 分页信息
     * @param deviceName 设备名称
     * @param deviceCode 设备编码
     * @param status 状态
     * @param location 位置
     * @return 分页结果
     */
    IPage<DeviceCamera> selectDeviceList(Page<DeviceCamera> page, 
                                        @Param("deviceName") String deviceName,
                                        @Param("deviceCode") String deviceCode,
                                        @Param("status") Integer status,
                                        @Param("location") String location);

    /**
     * 检查设备编码是否已存在
     * 
     * @param deviceCode 设备编码
     * @param deviceId 设备ID（排除自身）
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM device_camera WHERE device_code = #{deviceCode} AND device_id != #{deviceId} AND del_flag = 0")
    int checkDeviceCodeExists(@Param("deviceCode") String deviceCode, @Param("deviceId") Long deviceId);

    /**
     * 检查IP地址是否已存在
     * 
     * @param ipAddress IP地址
     * @param deviceId 设备ID（排除自身）
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM device_camera WHERE ip_address = #{ipAddress} AND device_id != #{deviceId} AND del_flag = 0")
    int checkIpAddressExists(@Param("ipAddress") String ipAddress, @Param("deviceId") Long deviceId);

    /**
     * 查询设备总数
     * 
     * @return 设备总数
     */
    @Select("SELECT COUNT(*) FROM device_camera WHERE del_flag = 0")
    int selectTotalCount();

    /**
     * 查询在线设备数
     * 
     * @return 在线设备数
     */
    @Select("SELECT COUNT(*) FROM device_camera WHERE status = 1 AND del_flag = 0")
    int selectOnlineCount();

    /**
     * 查询离线设备数
     * 
     * @return 离线设备数
     */
    @Select("SELECT COUNT(*) FROM device_camera WHERE status = 0 AND del_flag = 0")
    int selectOfflineCount();

    /**
     * 设备统计信息内部类
     */
    class DeviceStatistics {
        private Integer totalCount;
        private Integer onlineCount;
        private Integer offlineCount;
        private String brand;
        private Integer brandCount;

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

        public String getBrand() {
            return brand;
        }

        public void setBrand(String brand) {
            this.brand = brand;
        }

        public Integer getBrandCount() {
            return brandCount;
        }

        public void setBrandCount(Integer brandCount) {
            this.brandCount = brandCount;
        }
    }
}