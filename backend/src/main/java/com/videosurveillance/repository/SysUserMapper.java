package com.videosurveillance.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.videosurveillance.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户数据访问层
 * 
 * @author Video Surveillance Team
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND del_flag = 0")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     * 
     * @param email 邮箱
     * @return 用户信息
     */
    @Select("SELECT * FROM sys_user WHERE email = #{email} AND del_flag = 0")
    SysUser selectByEmail(@Param("email") String email);

    /**
     * 根据手机号查询用户
     * 
     * @param phone 手机号
     * @return 用户信息
     */
    @Select("SELECT * FROM sys_user WHERE phone = #{phone} AND del_flag = 0")
    SysUser selectByPhone(@Param("phone") String phone);

    /**
     * 查询用户角色列表
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    @Select("SELECT r.* FROM sys_role r " +
            "JOIN sys_user_role ur ON r.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = '0' AND r.del_flag = '0'")
    List<com.videosurveillance.entity.SysRole> selectUserRoles(@Param("userId") Long userId);

    /**
     * 查询用户权限列表
     * 
     * @param userId 用户ID
     * @return 权限列表
     */
    @Select("SELECT DISTINCT p.permission_code FROM sys_permission p " +
            "JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "JOIN sys_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND p.status = '0' AND p.del_flag = '0'")
    List<String> selectUserPermissions(@Param("userId") Long userId);

    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username} AND user_id != #{userId} AND del_flag = 0")
    int checkUsernameExists(@Param("username") String username, @Param("userId") Long userId);

    /**
     * 检查邮箱是否已存在
     * 
     * @param email 邮箱
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE email = #{email} AND user_id != #{userId} AND del_flag = 0")
    int checkEmailExists(@Param("email") String email, @Param("userId") Long userId);

    /**
     * 检查手机号是否已存在
     * 
     * @param phone 手机号
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE phone = #{phone} AND user_id != #{userId} AND del_flag = 0")
    int checkPhoneExists(@Param("phone") String phone, @Param("userId") Long userId);

    /**
     * 更新用户登录信息
     * 
     * @param userId 用户ID
     * @param loginIp 登录IP
     * @param loginDate 登录时间
     * @return 更新结果
     */
    @Update("UPDATE sys_user SET login_ip = #{loginIp}, login_date = #{loginDate} WHERE user_id = #{userId}")
    int updateLoginInfo(@Param("userId") Long userId, @Param("loginIp") String loginIp, @Param("loginDate") java.time.LocalDateTime loginDate);

    /**
     * 更新用户密码
     * 
     * @param userId 用户ID
     * @param password 新密码
     * @return 更新结果
     */
    @Update("UPDATE sys_user SET password = #{password} WHERE user_id = #{userId}")
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);

    /**
     * 重置用户密码
     * 
     * @param userIds 用户ID列表
     * @param password 新密码
     * @return 更新结果
     */
    int resetPasswordBatch(@Param("userIds") List<Long> userIds, @Param("password") String password);

    /**
     * 更新用户状态
     * 
     * @param userIds 用户ID列表
     * @param status 状态
     * @return 更新结果
     */
    int updateStatusBatch(@Param("userIds") List<Long> userIds, @Param("status") Integer status);

    /**
     * 查询在线用户列表
     * 
     * @return 在线用户列表
     */
    @Select("SELECT * FROM sys_user WHERE login_date > DATE_SUB(NOW(), INTERVAL 30 MINUTE) AND status = 0 AND del_flag = 0")
    List<SysUser> selectOnlineUsers();

    /**
     * 根据角色ID查询用户列表
     * 
     * @param roleId 角色ID
     * @return 用户列表
     */
    @Select("SELECT u.* FROM sys_user u " +
            "JOIN sys_user_role ur ON u.user_id = ur.user_id " +
            "WHERE ur.role_id = #{roleId} AND u.status = 0 AND u.del_flag = 0")
    List<SysUser> selectUsersByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据部门ID查询用户列表
     * 
     * @param deptId 部门ID
     * @return 用户列表
     */
    @Select("SELECT * FROM sys_user WHERE dept_id = #{deptId} AND status = 0 AND del_flag = 0")
    List<SysUser> selectUsersByDeptId(@Param("deptId") Long deptId);
}