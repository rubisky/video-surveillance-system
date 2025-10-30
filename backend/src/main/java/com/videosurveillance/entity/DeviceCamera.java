package com.videosurveillance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 监控设备实体类
 * 
 * @author Video Surveillance Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device_camera")
public class DeviceCamera extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备编码
     */
    @NotBlank(message = "设备编码不能为空")
    @Size(max = 50, message = "设备编码长度不能超过50个字符")
    private String deviceCode;

    /**
     * 设备名称
     */
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称长度不能超过100个字符")
    private String deviceName;

    /**
     * 设备类型（camera摄像头 nvr录像机）
     */
    private String deviceType;

    /**
     * IP地址
     */
    @Size(max = 50, message = "IP地址长度不能超过50个字符")
    private String ipAddress;

    /**
     * MAC地址
     */
    @Size(max = 50, message = "MAC地址长度不能超过50个字符")
    private String macAddress;

    /**
     * RTSP地址
     */
    @Size(max = 500, message = "RTSP地址长度不能超过500个字符")
    private String rtspUrl;

    /**
     * HTTP地址
     */
    @Size(max = 500, message = "HTTP地址长度不能超过500个字符")
    private String httpUrl;

    /**
     * 通道号
     */
    private Integer channelNo;

    /**
     * 品牌
     */
    @Size(max = 50, message = "品牌长度不能超过50个字符")
    private String brand;

    /**
     * 型号
     */
    @Size(max = 50, message = "型号长度不能超过50个字符")
    private String model;

    /**
     * 安装位置
     */
    @Size(max = 200, message = "安装位置长度不能超过200个字符")
    private String location;

    /**
     * 地理坐标（经度,纬度）
     */
    @Size(max = 50, message = "地理坐标长度不能超过50个字符")
    private String coordinates;

    /**
     * 分辨率
     */
    @Size(max = 20, message = "分辨率长度不能超过20个字符")
    private String resolution;

    /**
     * 帧率
     */
    private Integer fps;

    /**
     * 比特率
     */
    private Integer bitrate;

    /**
     * 状态（0离线 1在线）
     */
    private Integer status;

    /**
     * 最后心跳时间
     */
    private java.time.LocalDateTime lastHeartbeat;
}