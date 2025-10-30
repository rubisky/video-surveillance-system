package com.videosurveillance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.videosurveillance.entity.AiTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI任务数据访问层
 * 
 * @author Video Surveillance Team
 */
@Mapper
public interface AiTaskMapper extends BaseMapper<AiTask> {

    /**
     * 根据任务编码查询任务
     * 
     * @param taskCode 任务编码
     * @return 任务信息
     */
    @Select("SELECT * FROM ai_task WHERE task_code = #{taskCode} AND del_flag = 0")
    AiTask selectByTaskCode(@Param("taskCode") String taskCode);

    /**
     * 查询待处理的任务
     * 
     * @param limit 限制数量
     * @return 任务列表
     */
    @Select("SELECT * FROM ai_task WHERE status = 0 ORDER BY priority DESC, create_time ASC LIMIT #{limit}")
    List<AiTask> selectPendingTasks(@Param("limit") Integer limit);

    /**
     * 查询处理中的任务
     * 
     * @return 任务列表
     */
    @Select("SELECT * FROM ai_task WHERE status = 1")
    List<AiTask> selectProcessingTasks();

    /**
     * 查询已完成的任务
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务列表
     */
    @Select("SELECT * FROM ai_task WHERE status = 2 AND create_time BETWEEN #{startTime} AND #{endTime}")
    List<AiTask> selectCompletedTasks(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询失败的任务
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务列表
     */
    @Select("SELECT * FROM ai_task WHERE status = 3 AND create_time BETWEEN #{startTime} AND #{endTime}")
    List<AiTask> selectFailedTasks(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 更新任务状态
     * 
     * @param taskId 任务ID
     * @param status 状态
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET status = #{status} WHERE task_id = #{taskId}")
    int updateStatus(@Param("taskId") Long taskId, @Param("status") Integer status);

    /**
     * 更新任务进度
     * 
     * @param taskId 任务ID
     * @param progress 进度
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET progress = #{progress} WHERE task_id = #{taskId}")
    int updateProgress(@Param("taskId") Long taskId, @Param("progress") Integer progress);

    /**
     * 更新任务状态和进度
     * 
     * @param taskId 任务ID
     * @param status 状态
     * @param progress 进度
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET status = #{status}, progress = #{progress} WHERE task_id = #{taskId}")
    int updateStatusAndProgress(@Param("taskId") Long taskId, @Param("status") Integer status, @Param("progress") Integer progress);

    /**
     * 更新任务开始时间
     * 
     * @param taskId 任务ID
     * @param startTime 开始时间
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET start_time = #{startTime} WHERE task_id = #{taskId}")
    int updateStartTime(@Param("taskId") Long taskId, @Param("startTime") LocalDateTime startTime);

    /**
     * 更新任务结束时间
     * 
     * @param taskId 任务ID
     * @param endTime 结束时间
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET end_time = #{endTime} WHERE task_id = #{taskId}")
    int updateEndTime(@Param("taskId") Long taskId, @Param("endTime") LocalDateTime endTime);

    /**
     * 更新任务耗时
     * 
     * @param taskId 任务ID
     * @param costTime 耗时
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET cost_time = #{costTime} WHERE task_id = #{taskId}")
    int updateCostTime(@Param("taskId") Long taskId, @Param("costTime") Integer costTime);

    /**
     * 更新任务结果
     * 
     * @param taskId 任务ID
     * @param resultData 结果数据
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET result_data = #{resultData} WHERE task_id = #{taskId}")
    int updateResultData(@Param("taskId") Long taskId, @Param("resultData") String resultData);

    /**
     * 更新任务错误信息
     * 
     * @param taskId 任务ID
     * @param errorMessage 错误信息
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET error_message = #{errorMessage} WHERE task_id = #{taskId}")
    int updateErrorMessage(@Param("taskId") Long taskId, @Param("errorMessage") String errorMessage);

    /**
     * 完成任务
     * 
     * @param taskId 任务ID
     * @param endTime 结束时间
     * @param costTime 耗时
     * @param resultData 结果数据
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET status = 2, end_time = #{endTime}, cost_time = #{costTime}, result_data = #{resultData} WHERE task_id = #{taskId}")
    int completeTask(@Param("taskId") Long taskId, @Param("endTime") LocalDateTime endTime, 
                     @Param("costTime") Integer costTime, @Param("resultData") String resultData);

    /**
     * 失败任务
     * 
     * @param taskId 任务ID
     * @param endTime 结束时间
     * @param costTime 耗时
     * @param errorMessage 错误信息
     * @return 更新结果
     */
    @Update("UPDATE ai_task SET status = 3, end_time = #{endTime}, cost_time = #{costTime}, error_message = #{errorMessage} WHERE task_id = #{taskId}")
    int failTask(@Param("taskId") Long taskId, @Param("endTime") LocalDateTime endTime, 
                 @Param("costTime") Integer costTime, @Param("errorMessage") String errorMessage);

    /**
     * 分页查询任务列表
     * 
     * @param page 分页信息
     * @param taskName 任务名称
     * @param taskType 任务类型
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    IPage<AiTask> selectTaskList(Page<AiTask> page,
                                @Param("taskName") String taskName,
                                @Param("taskType") String taskType,
                                @Param("status") Integer status,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime);

    /**
     * 查询任务统计信息
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    @Select("SELECT 
            COUNT(*) as total_count,
            SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) as pending_count,
            SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as processing_count,
            SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as completed_count,
            SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as failed_count,
            task_type,
            COUNT(*) as type_count
            FROM ai_task 
            WHERE create_time BETWEEN #{startTime} AND #{endTime} AND del_flag = 0
            GROUP BY task_type")
    List<TaskStatistics> selectTaskStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询平均处理时间
     * 
     * @param taskType 任务类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均处理时间
     */
    @Select("SELECT AVG(cost_time) FROM ai_task WHERE task_type = #{taskType} AND status = 2 AND create_time BETWEEN #{startTime} AND #{endTime} AND del_flag = 0")
    Double selectAverageCostTime(@Param("taskType") String taskType, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 查询任务总数
     * 
     * @return 任务总数
     */
    @Select("SELECT COUNT(*) FROM ai_task WHERE del_flag = 0")
    int selectTotalCount();

    /**
     * 查询待处理任务数
     * 
     * @return 待处理任务数
     */
    @Select("SELECT COUNT(*) FROM ai_task WHERE status = 0 AND del_flag = 0")
    int selectPendingCount();

    /**
     * 查询处理中任务数
     * 
     * @return 处理中任务数
     */
    @Select("SELECT COUNT(*) FROM ai_task WHERE status = 1 AND del_flag = 0")
    int selectProcessingCount();

    /**
     * 查询已完成任务数
     * 
     * @return 已完成任务数
     */
    @Select("SELECT COUNT(*) FROM ai_task WHERE status = 2 AND del_flag = 0")
    int selectCompletedCount();

    /**
     * 查询失败任务数
     * 
     * @return 失败任务数
     */
    @Select("SELECT COUNT(*) FROM ai_task WHERE status = 3 AND del_flag = 0")
    int selectFailedCount();

    /**
     * 清理过期任务
     * 
     * @param expireDays 过期天数
     * @return 清理结果
     */
    @Update("UPDATE ai_task SET del_flag = 1 WHERE create_time < DATE_SUB(NOW(), INTERVAL #{expireDays} DAY) AND status IN (2, 3)")
    int cleanExpiredTasks(@Param("expireDays") Integer expireDays);

    /**
     * 任务统计信息内部类
     */
    class TaskStatistics {
        private Integer totalCount;
        private Integer pendingCount;
        private Integer processingCount;
        private Integer completedCount;
        private Integer failedCount;
        private String taskType;
        private Integer typeCount;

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

        public Integer getCompletedCount() {
            return completedCount;
        }

        public void setCompletedCount(Integer completedCount) {
            this.completedCount = completedCount;
        }

        public Integer getFailedCount() {
            return failedCount;
        }

        public void setFailedCount(Integer failedCount) {
            this.failedCount = failedCount;
        }

        public String getTaskType() {
            return taskType;
        }

        public void setTaskType(String taskType) {
            this.taskType = taskType;
        }

        public Integer getTypeCount() {
            return typeCount;
        }

        public void setTypeCount(Integer typeCount) {
            this.typeCount = typeCount;
        }
    }
}