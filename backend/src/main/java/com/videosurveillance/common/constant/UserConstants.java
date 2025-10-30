package com.videosurveillance.common.constant;

/**
 * 用户常量信息
 */
public class UserConstants {

    /**
     * 平台内系统用户的唯一标志
     */
    public static final String SYS_USER = "SYS_USER";

    /** 正常状态 */
    public static final String NORMAL = "0";

    /** 异常状态 */
    public static final String EXCEPTION = "1";

    /** 用户封禁状态 */
    public static final String USER_DISABLE = "1";

    /** 角色封禁状态 */
    public static final String ROLE_DISABLE = "1";

    /** 部门正常状态 */
    public static final String DEPT_NORMAL = "0";

    /** 部门停用状态 */
    public static final String DEPT_DISABLE = "1";

    /** 字典正常状态 */
    public static final String DICT_NORMAL = "0";

    /** 是否为系统默认（是） */
    public static final String YES = "Y";

    /** 是否菜单外链（是） */
    public static final String YES_FRAME = "0";

    /** 是否菜单外链（否） */
    public static final String NO_FRAME = "1";

    /** 菜单类型（目录） */
    public static final String TYPE_DIR = "M";

    /** 菜单类型（菜单） */
    public static final String TYPE_MENU = "C";

    /** 菜单类型（按钮） */
    public static final String TYPE_BUTTON = "F";

    /** Layout组件标识 */
    public final static String LAYOUT = "Layout";

    /** ParentView组件标识 */
    public final static String PARENT_VIEW = "ParentView";

    /** InnerLink组件标识 */
    public final static String INNER_LINK = "InnerLink";

    /** 校验返回结果码 */
    public final static String UNIQUE = "0";
    public final static String NOT_UNIQUE = "1";

    /**
     * 用户名长度限制
     */
    public static final int USERNAME_MIN_LENGTH = 2;
    public static final int USERNAME_MAX_LENGTH = 20;

    /**
     * 密码长度限制
     */
    public static final int PASSWORD_MIN_LENGTH = 5;
    public static final int PASSWORD_MAX_LENGTH = 20;

    /**
     * 业务类型
     */
    public static class BusinessType {
        /** 其它 */
        public static final String OTHER = "0";

        /** 新增 */
        public static final String INSERT = "1";

        /** 修改 */
        public static final String UPDATE = "2";

        /** 删除 */
        public static final String DELETE = "3";

        /** 授权 */
        public static final String GRANT = "4";

        /** 导出 */
        public static final String EXPORT = "5";

        /** 导入 */
        public static final String IMPORT = "6";

        /** 强退 */
        public static final String FORCE = "7";

        /** 生成代码 */
        public static final String GENCODE = "8";

        /** 清空数据 */
        public static final String CLEAN = "9";
    }

    /**
     * 任务执行状态
     */
    public static class TaskStatus {
        /** 待运行 */
        public static final int PENDING = 0;
        
        /** 运行中 */
        public static final int RUNNING = 1;
        
        /** 暂停 */
        public static final int PAUSED = 2;
        
        /** 失败 */
        public static final int FAILED = 3;
        
        /** 已停止 */
        public static final int STOPPED = 4;
        
        /** 已完成 */
        public static final int COMPLETED = 5;
    }

    /**
     * 设备状态
     */
    public static class DeviceStatus {
        /** 离线 */
        public static final int OFFLINE = 0;
        
        /** 在线 */
        public static final int ONLINE = 1;
        
        /** 异常 */
        public static final int ERROR = 2;
    }

    /**
     * 设备协议类型
     */
    public static class ProtocolType {
        /** RTSP */
        public static final int RTSP = 0;
        
        /** RTMP */
        public static final int RTMP = 1;
        
        /** GB28181 */
        public static final int GB28181 = 2;
        
        /** HTTP */
        public static final int HTTP = 3;
    }

    /**
     * AI任务类型
     */
    public static class AiTaskType {
        /** 人脸检测 */
        public static final int FACE_DETECTION = 0;
        
        /** 人体检测 */
        public static final int PERSON_DETECTION = 1;
        
        /** 步态识别 */
        public static final int GAIT_RECOGNITION = 2;
        
        /** 车辆检测 */
        public static final int VEHICLE_DETECTION = 3;
        
        /** 行为分析 */
        public static final int BEHAVIOR_ANALYSIS = 4;
        
        /** 衣着分析 */
        public static final int CLOTHING_ANALYSIS = 5;
        
        /** 车辆特征分析 */
        public static final int VEHICLE_FEATURE_ANALYSIS = 6;
        
        /** 实时视频分析 */
        public static final int REALTIME_ANALYSIS = 7;
    }
}