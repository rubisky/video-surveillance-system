package com.videosurveillance.common.utils;

import com.videosurveillance.entity.DeviceCamera;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 设备状态检测工具类
 * 用于检测监控设备的连接状态
 */
@Slf4j
@Component
public class DeviceStatusChecker {

    private static final int CONNECTION_TIMEOUT = 3000; // 连接超时时间（毫秒）
    private static final int READ_TIMEOUT = 5000; // 读取超时时间（毫秒）
    
    // RTSP URL正则表达式
    private static final Pattern RTSP_PATTERN = Pattern.compile(
        "^rtsp://([^:/]+)(?::(\d+))?(/.*)?$", 
        Pattern.CASE_INSENSITIVE
    );

    /**
     * 检测设备连接状态
     */
    public boolean checkDeviceConnectivity(DeviceCamera device) {
        if (device == null) {
            log.warn("设备信息为空，无法检测状态");
            return false;
        }

        try {
            // 根据协议类型选择合适的检测方法
            switch (device.getProtocolType()) {
                case 0: // RTSP协议
                    return checkRtspConnection(device);
                case 1: // RTMP协议  
                    return checkRtmpConnection(device);
                case 2: // GB28181协议
                    return checkGb28181Connection(device);
                case 3: // HTTP协议
                    return checkHttpConnection(device);
                default:
                    // 默认使用IP端口检测
                    return checkIpConnection(device.getIpAddress(), device.getPort());
            }
        } catch (Exception e) {
            log.error("检测设备连接状态失败：{} - {}", device.getDeviceCode(), e.getMessage());
            return false;
        }
    }

    /**
     * 检测RTSP连接
     */
    private boolean checkRtspConnection(DeviceCamera device) {
        String rtspUrl = device.getRtspUrl();
        if (rtspUrl == null || rtspUrl.isEmpty()) {
            log.warn("设备{}的RTSP地址为空", device.getDeviceCode());
            return false;
        }

        try {
            // 解析RTSP URL
            Matcher matcher = RTSP_PATTERN.matcher(rtspUrl);
            if (!matcher.matches()) {
                log.warn("设备{}的RTSP地址格式不正确：{}", device.getDeviceCode(), rtspUrl);
                return false;
            }

            String host = matcher.group(1);
            String portStr = matcher.group(2);
            int port = portStr != null ? Integer.parseInt(portStr) : 554; // 默认RTSP端口

            // 检测端口连通性
            return checkIpConnection(host, port);

        } catch (Exception e) {
            log.error("检测RTSP连接失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 检测RTMP连接
     */
    private boolean checkRtmpConnection(DeviceCamera device) {
        String rtmpUrl = device.getRtmpUrl();
        if (rtmpUrl == null || rtmpUrl.isEmpty()) {
            log.warn("设备{}的RTMP地址为空", device.getDeviceCode());
            return false;
        }

        try {
            // 解析RTMP URL (rtmp://host:port/app/stream)
            String host = extractHostFromUrl(rtmpUrl);
            int port = extractPortFromUrl(rtmpUrl, 1935); // 默认RTMP端口

            return checkIpConnection(host, port);

        } catch (Exception e) {
            log.error("检测RTMP连接失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 检测GB28181连接
     */
    private boolean checkGb28181Connection(DeviceCamera device) {
        String gb28181Code = device.getGb28181Code();
        if (gb28181Code == null || gb28181Code.isEmpty()) {
            log.warn("设备{}的GB28181编码为空", device.getDeviceCode());
            return false;
        }

        // GB28181通常使用SIP协议，端口为5060
        return checkIpConnection(device.getIpAddress(), 5060);
    }

    /**
     * 检测HTTP连接
     */
    private boolean checkHttpConnection(DeviceCamera device) {
        String ipAddress = device.getIpAddress();
        Integer port = device.getPort();
        
        if (port == null) {
            port = 80; // 默认HTTP端口
        }

        return checkIpConnection(ipAddress, port);
    }

    /**
     * 检测IP端口连接
     */
    private boolean checkIpConnection(String host, int port) {
        if (host == null || host.isEmpty()) {
            return false;
        }

        try (Socket socket = new Socket()) {
            SocketAddress socketAddress = new InetSocketAddress(host, port);
            socket.connect(socketAddress, CONNECTION_TIMEOUT);
            socket.setSoTimeout(READ_TIMEOUT);
            
            log.debug("设备连接成功：{}:{}", host, port);
            return true;
            
        } catch (IOException e) {
            log.debug("设备连接失败：{}:{} - {}", host, port, e.getMessage());
            return false;
        }
    }

    /**
     * 从URL中提取主机地址
     */
    private String extractHostFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }

        // 移除协议前缀
        String hostPort = url.replaceAll("^[a-zA-Z]+://", "");
        
        // 提取主机地址
        int slashIndex = hostPort.indexOf('/');
        if (slashIndex > 0) {
            hostPort = hostPort.substring(0, slashIndex);
        }
        
        // 提取主机部分（移除端口）
        int colonIndex = hostPort.indexOf(':');
        if (colonIndex > 0) {
            return hostPort.substring(0, colonIndex);
        }
        
        return hostPort;
    }

    /**
     * 从URL中提取端口号
     */
    private int extractPortFromUrl(String url, int defaultPort) {
        if (url == null || url.isEmpty()) {
            return defaultPort;
        }

        // 移除协议前缀
        String hostPort = url.replaceAll("^[a-zA-Z]+://", "");
        
        // 提取主机地址
        int slashIndex = hostPort.indexOf('/');
        if (slashIndex > 0) {
            hostPort = hostPort.substring(0, slashIndex);
        }
        
        // 提取端口部分
        int colonIndex = hostPort.indexOf(':');
        if (colonIndex > 0) {
            try {
                return Integer.parseInt(hostPort.substring(colonIndex + 1));
            } catch (NumberFormatException e) {
                log.warn("端口号格式错误：{}", hostPort.substring(colonIndex + 1));
            }
        }
        
        return defaultPort;
    }

    /**
     * 检测设备响应时间
     */
    public long getDeviceResponseTime(DeviceCamera device) {
        if (device == null) {
            return -1;
        }

        long startTime = System.currentTimeMillis();
        
        try {
            boolean isConnected = checkDeviceConnectivity(device);
            long endTime = System.currentTimeMillis();
            
            return isConnected ? (endTime - startTime) : -1;
        } catch (Exception e) {
            log.error("检测设备响应时间失败：{}", e.getMessage());
            return -1;
        }
    }

    /**
     * 检测设备详细信息
     */
    public Map<String, Object> getDeviceDetailedInfo(DeviceCamera device) {
        Map<String, Object> deviceInfo = new java.util.HashMap<>();
        
        deviceInfo.put("deviceCode", device.getDeviceCode());
        deviceInfo.put("deviceName", device.getDeviceName());
        deviceInfo.put("ipAddress", device.getIpAddress());
        deviceInfo.put("port", device.getPort());
        deviceInfo.put("protocolType", device.getProtocolType());
        
        // 检测连接状态
        boolean isOnline = checkDeviceConnectivity(device);
        deviceInfo.put("online", isOnline);
        
        // 检测响应时间
        if (isOnline) {
            long responseTime = getDeviceResponseTime(device);
            deviceInfo.put("responseTime", responseTime);
        }
        
        // 添加协议特定信息
        switch (device.getProtocolType()) {
            case 0: // RTSP
                deviceInfo.put("rtspUrl", device.getRtspUrl());
                break;
            case 1: // RTMP
                deviceInfo.put("rtmpUrl", device.getRtmpUrl());
                break;
            case 2: // GB28181
                deviceInfo.put("gb28181Code", device.getGb28181Code());
                break;
        }
        
        return deviceInfo;
    }

    /**
     * 批量检测多个设备状态
     */
    public Map<Long, Boolean> batchCheckDevices(List<DeviceCamera> devices) {
        if (devices == null || devices.isEmpty()) {
            return java.util.Collections.emptyMap();
        }

        return devices.parallelStream()
                     .collect(java.util.stream.Collectors.toMap(
                         DeviceCamera::getId,
                         this::checkDeviceConnectivity
                     ));
    }
}