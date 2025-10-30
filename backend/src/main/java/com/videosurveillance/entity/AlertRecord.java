package com.videosurveillance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 预警记录实体类
 * 
 * @author Video Surveillance Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alert_record")
public class AlertRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 预警ID
     */
    private Long alertId;

    /**
     * 预警编码
     */
    @NotBlank(message = "预警编码不能为空")
    @Size(max = 50, message = "预警编码长度不能超过50个字符")
    private String alertCode;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 预警类型（face人脸 vehicle车辆 body人体 behavior行为）
     */
    @NotBlank(message = "预警类型不能为空")
    @Size(max = 20, message = "预警类型长度不能超过20个字符")
    private String alertType;

    /**
     * 预警级别（1低 2中 3高）
     */
    private Integer alertLevel;

    /**
     * 预警标题
     */
    @NotBlank(message = "预警标题不能为空")
    @Size(max = 200, message = "预警标题长度不能超过200个字符")
    private String title;

    /**
     * 预警描述
     */
    private String description;

    /**
     * 预警图片ID
     */
    private Long imageId;

    /**
     * 预警视频ID
     */
    private Long videoId;

    /**
     * 相似度（0-1）
     */
    private java.math.BigDecimal similarity;

    /**
     * 状态（0待处理 1处理中 2已处理 3忽略）
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理时间
     */
    private java.time.LocalDateTime handleTime;

    /**
     * 处理意见
     */
    private String handleComment;
}