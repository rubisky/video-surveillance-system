package com.videosurveillance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.videosurveillance.entity.AlertRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警记录数据访问层
 * 
 * @author Video Surveillance Team
 */
@Mapper
public interface AlertRecordMapper extends BaseMapper<AlertRecord> {

    /**
     * 根据预警编码查询预警
     * 
     * @param alertCode 预警编码
     * @return 预警信息
     */
    @Select("SELECT * FROM alert_record WHERE alert_code = #{alertCode} AND del_flag = 0")
    AlertRecord selectByAlertCode(@Param("alertCode") String alertCode);

    /**
     * 查询待处理的预警
     * 
     * @param limit 限制数量
     * @return 预警列表
     */
    @Select("SELECT * FROM alert_record WHERE status = 0 ORDER BY create_time DESC LIMIT #{limit}")
    List<AlertRecord> selectPendingAlerts(@Param("limit") Integer limit);

    /**
     * 查询处理中的预警
     * 
     * @return 预警列表
     */
    @Select("SELECT * FROM alert_record WHERE status = 1 ORDER BY create_time DESC")
    List<AlertRecord> selectProcessingAlerts();

    /**
     * 查询已处理的预警
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预警列表
     */
    @Select("SELECT * FROM alert_record WHERE status = 2 AND create_time BETWEEN #{startTime} AND #{endTime} ORDER BY create_time DESC")
    List<AlertRecord> selectProcessedAlerts(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询忽略的预警
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预警列表
     */
    @Select("SELECT * FROM alert_record WHERE status = 3 AND create_time BETWEEN #{startTime} AND #{endTime} ORDER BY create_time DESC")
    List<AlertRecord> selectIgnoredAlerts(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 更新预警状态
     * 
     * @param alertId 预警ID
     * @param status 状态
     * @return 更新结果
     */
    @Update("UPDATE alert_record SET status = #{status} WHERE alert_id = #{alertId}")
    int updateStatus(@Param("alertId") Long alertId, @Param("status") Integer status);

    /**
     * 更新预警处理信息
     * 
     * @param alertId 预警ID
     * @param handlerId 处理人ID
     * @param handleTime 处理时间
     * @param handleComment 处理意见
     * @return 更新结果
     */
    @Update("UPDATE alert_record SET handler_id = #{handlerId}, handle_time = #{handleTime}, handle_comment = #{handleComment} WHERE alert_id = #{alertId}")
    int updateHandleInfo(@Param("alertId") Long alertId, @Param("handlerId") Long handlerId,
                        @Param("handleTime") LocalDateTime handleTime, @Param("handleComment") String handleComment);

    /**
     * 处理预警
     * 
     * @param alertId 预警ID
     * @param handlerId 处理人ID
     * @param handleTime 处理时间
     * @param handleComment 处理意见
     * @return 更新结果
     */
    @Update("UPDATE alert_record SET status = 2, handler_id = #{handlerId}, handle_time = #{handleTime}, handle_comment = #{handleComment} WHERE alert_id = #{alertId}")
    int processAlert(@Param("alertId") Long alertId, @Param("handlerId") Long handlerId,
                    @Param("handleTime") LocalDateTime handleTime, @Param("handleComment") String handleComment);

    /**
     * 忽略预警
     * 
     * @param alertId 预警ID
     * @param handlerId 处理人ID
     * @param handleTime 处理时间
     * @param handleComment 处理意见
     * @return 更新结果
     */
    @Update("UPDATE alert_record SET status = 3, handler_id = #{handlerId}, handle_time = #{handleTime}, handle_comment = #{handleComment} WHERE alert_id = #{alertId}")
    int ignoreAlert(@Param("alertId") Long alertId, @Param("handlerId") Long handlerId,
                   @Param("handleTime") LocalDateTime handleTime, @Param("handleComment") String handleComment);

    /**
     * 分页查询预警列表
     * 
     * @param page 分页信息
     * @param title 预警标题
     * @param taskId 任务ID
     * @param deviceId 设备ID
     * @param alertType 预警类型
     * @param alertLevel 预警级别
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    IPage<AlertRecord> selectAlertList(Page<AlertRecord> page,
                                     @Param("title") String title,
                                     @Param("taskId") Long taskId,
                                     @Param("deviceId") Long deviceId,
                                     @Param("alertType") String alertType,
                                     @Param("alertLevel") Integer alertLevel,
                                     @Param("status") Integer status,
                                     @Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime);

    /**
     * 查询预警统计信息
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    @Select("SELECT 
            COUNT(*) as total_count,
            SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as pending_count,
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as processing_count,
            SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as processed_count,
            SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as ignored_count,
            alert_type,
            COUNT(*) as type_count,
            alert_level,
            COUNT(*) as level_count
            FROM alert_record 
            WHERE create_time BETWEEN #{startTime} AND #{endTime} AND del_flag = 0
            GROUP BY alert_type, alert_level")
    List<AlertStatistics> selectAlertStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询今日预警数
     * 
     * @return 今日预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE DATE(create_time) = CURDATE() AND del_flag = 0")
    int selectTodayAlertCount();

    /**
     * 查询本周预警数
     * 
     * @return 本周预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE YEARWEEK(create_time) = YEARWEEK(CURDATE()) AND del_flag = 0")
    int selectThisWeekAlertCount();

    /**
     * 查询本月预警数
     * 
     * @return 本月预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE MONTH(create_time) = MONTH(CURDATE()) AND YEAR(create_time) = YEAR(CURDATE()) AND del_flag = 0")
    int selectThisMonthAlertCount();

    /**
     * 查询预警总数
     * 
     * @return 预警总数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE del_flag = 0")
    int selectTotalCount();

    /**
     * 查询待处理预警数
     * 
     * @return 待处理预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE status = 0 AND del_flag = 0")
    int selectPendingCount();

    /**
     * 查询处理中预警数
     * 
     * @return 处理中预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE status = 1 AND del_flag = 0")
    int selectProcessingCount();

    /**
     * 查询已处理预警数
     * 
     * @return 已处理预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE status = 2 AND del_flag = 0")
    int selectProcessedCount();

    /**
     * 查询忽略预警数
     * 
     * @return 忽略预警数
     */
    @Select("SELECT COUNT(*) FROM alert_record WHERE status = 3 AND del_flag = 0")
    int selectIgnoredCount();

    /**
     * 查询处理率
     * 
     * @return 处理率
     */
    @Select("SELECT CASE WHEN COUNT(*) = 0 THEN 0 ELSE (SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) * 100.0 / COUNT(*)) END FROM alert_record WHERE del_flag = 0")
    Double selectProcessingRate();

    /**
     * 查询平均处理时间
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均处理时间
     */
    @Select("SELECT AVG(TIMESTAMPDIFF(SECOND, create_time, handle_time)) FROM alert_record WHERE status = 2 AND create_time BETWEEN #{startTime} AND #{endTime} AND del_flag = 0")
    Double selectAverageHandleTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询最近24小时的预警趋势
     * 
     * @return 预警趋势
     */
    @Select("SELECT 
            DATE_FORMAT(create_time, '%Y-%m-%d %H:00') as time_hour,
            COUNT(*) as count
            FROM alert_record 
            WHERE create_time > DATE_SUB(NOW(), INTERVAL 24 HOUR) AND del_flag = 0
            GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d %H:00')
            ORDER BY time_hour")
    List<AlertTrend> selectAlertTrend24h();

    /**
     * 清理过期预警
     * 
     * @param expireDays 过期天数
     * @return 清理结果
     */
    @Update("UPDATE alert_record SET del_flag = 1 WHERE create_time < DATE_SUB(NOW(), INTERVAL #{expireDays} DAY) AND status IN (2, 3)")
    int cleanExpiredAlerts(@Param("expireDays") Integer expireDays);

    /**
     * 预警统计信息内部类
     */
    class AlertStatistics {
        private Integer totalCount;
        private Integer pendingCount;
        private Integer processingCount;
        private Integer processedCount;
        private Integer ignoredCount;
        private String alertType;
        private Integer typeCount;
        private Integer alertLevel;
        private Integer levelCount;

        // Getters and Setters
        public Integer getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }

        public Integer getPendingCount() {
            return pendingCount;
        }

        public void setPendingCount(Integer pendingCount) {
            this.pendingCount = pendingCount;
        }

        public Integer getProcessingCount() {
            return processingCount;
        }

        public void setProcessingCount(Integer processingCount) {
            this.processingCount = processingCount;
        }

        public Integer getProcessedCount() {
            return processedCount;
        }

        public void setProcessedCount(Integer processedCount) {
            this.processedCount = processedCount;
        }

        public Integer getIgnoredCount() {
            return ignoredCount;
        }

        public void setIgnoredCount(Integer ignoredCount) {
            this.ignoredCount = ignoredCount;
        }

        public String getAlertType() {
            return alertType;
        }

        public void setAlertType(String alertType) {
            this.alertType = alertType;
        }

        public Integer getTypeCount() {
            return typeCount;
        }

        public void setTypeCount(Integer typeCount) {
            this.typeCount = typeCount;
        }

        public Integer getAlertLevel() {
            return alertLevel;
        }

        public void setAlertLevel(Integer alertLevel) {
            this.alertLevel = alertLevel;
        }

        public Integer getLevelCount() {
            return levelCount;
        }

        public void setLevelCount(Integer levelCount) {
            this.levelCount = levelCount;
        }
    }

    /**
     * 预警趋势内部类
     */
    class AlertTrend {
        private String timeHour;
        private Integer count;

        // Getters and Setters
        public String getTimeHour() {
            return timeHour;
        }

        public void setTimeHour(String timeHour) {
            this.timeHour = timeHour;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }
}