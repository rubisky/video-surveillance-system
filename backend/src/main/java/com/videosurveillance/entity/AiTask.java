package com.videosurveillance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * AI识别任务实体类
 * 
 * @author Video Surveillance Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_task")
public class AiTask extends BaseEntity {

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
     * 任务类型（face人脸识别 body人体识别 gait步态识别 vehicle车辆识别 behavior行为分析）
     */
    @NotBlank(message = "任务类型不能为空")
    @Size(max = 20, message = "任务类型长度不能超过20个字符")
    private String taskType;

    /**
     * 来源类型（1图片 2视频 3实时流）
     */
    @NotNull(message = "来源类型不能为空")
    private Integer sourceType;

    /**
     * 来源ID
     */
    @NotBlank(message = "来源ID不能为空")
    @Size(max = 100, message = "来源ID长度不能超过100个字符")
    private String sourceId;

    /**
     * 源文件路径
     */
    @Size(max = 500, message = "源文件路径长度不能超过500个字符")
    private String sourcePath;

    /**
     * 优先级（1-10，数字越大优先级越高）
     */
    private Integer priority;

    /**
     * 状态（0待处理 1处理中 2已完成 3失败）
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 进度（0-100）
     */
    private Integer progress;

    /**
     * 开始时间
     */
    private java.time.LocalDateTime startTime;

    /**
     * 结束时间
     */
    private java.time.LocalDateTime endTime;

    /**
     * 耗时（秒）
     */
    private Integer costTime;

    /**
     * 识别结果数据（JSON格式）
     */
    private String resultData;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 回调地址
     */
    @Size(max = 500, message = "回调地址长度不能超过500个字符")
    private String callbackUrl;
}