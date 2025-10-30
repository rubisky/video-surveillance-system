package com.videosurveillance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 布控任务实体类
 * 
 * @author Video Surveillance Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("control_task")
public class ControlTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 任务编码
     */
    @NotBlank(message = "任务编码不能为空")
    @Size(max = 50, message = "任务编码长度不能超过50个字符")
    private String taskCode;

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 200, message = "任务名称长度不能超过200个字符")
    private String taskName;

    /**
     * 任务类型（blacklist黑名单 whitelist白名单 custom自定义）
     */
    @NotBlank(message = "任务类型不能为空")
    @Size(max = 20, message = "任务类型长度不能超过20个字符")
    private String taskType;

    /**
     * 状态（1启用 0禁用）
     */
    private Integer status;

    /**
     * 优先级（1-10，数字越大优先级越高）
     */
    private Integer priority;

    /**
     * 开始时间
     */
    private java.time.LocalDateTime startTime;

    /**
     * 结束时间
     */
    private java.time.LocalDateTime endTime;

    /**
     * 置信度阈值（0-1）
     */
    private java.math.BigDecimal confidenceThreshold;

    /**
     * 冷却时间（秒）
     */
    private Integer cooldownTime;

    /**
     * 通知配置（JSON格式）
     */
    private String notificationConfig;

    /**
     * 任务描述
     */
    private String description;
}