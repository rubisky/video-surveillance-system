package com.videosurveillance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.videosurveveillance.common.PageResult;
import com.videosurveillance.entity.SysUser;

import java.util.List;

/**
 * 用户服务接口
 * 
 * @author Video Surveillance Team
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    String login(String username, String password);

    /**
     * 用户登出
     * 
     * @param token 令牌
     */
    void logout(String token);

    /**
     * 刷新令牌
     * 
     * @param refreshToken 刷新令牌
     * @return 新令牌
     */
    String refreshToken(String refreshToken);

    /**
     * 获取用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    SysUser getUserInfo(Long userId);

    /**
     * 获取当前用户信息
     * 
     * @return 当前用户信息
     */
    SysUser getCurrentUser();

    /**
     * 分页查询用户列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param username 用户名
     * @param nickname 昵称
     * @param status 状态
     * @return 分页结果
     */
    PageResult<SysUser> getUserList(Integer pageNum, Integer pageSize, String username, String nickname, Integer status);

    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建结果
     */
    boolean createUser(SysUser user);

    /**
     * 更新用户
     * 
     * @param user 用户信息
     * @return 更新结果
     */
    boolean updateUser(SysUser user);

    /**
     * 删除用户
     * 
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    boolean deleteUsers(List<Long> userIds);

    /**
     * 重置密码
     * 
     * @param userIds 用户ID列表
     * @param password 新密码
     * @return 重置结果
     */
    boolean resetPassword(List<Long> userIds, String password);

    /**
     * 修改密码
     * 
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 更新用户状态
     * 
     * @param userIds 用户ID列表
     * @param status 状态
     * @return 更新结果
     */
    boolean updateUserStatus(List<Long> userIds, Integer status);

    /**
     * 分配角色
     * 
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 分配结果
     */
    boolean assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户角色列表
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    List<String> getUserRoles(Long userId);

    /**
     * 获取用户权限列表
     * 
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> getUserPermissions(Long userId);

    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    boolean checkUsernameExists(String username, Long userId);

    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    boolean checkEmailExists(String email, Long userId);

    /**
     * 检查手机号是否存在
     * 
     * @param phone 手机号
     * @param userId 用户ID（排除自身）
     * @return 是否存在
     */
    boolean checkPhoneExists(String phone, Long userId);

    /**
     * 获取在线用户列表
     * 
     * @return 在线用户列表
     */
    List<SysUser> getOnlineUsers();

    /**
     * 强制用户下线
     * 
     * @param userId 用户ID
     * @return 操作结果
     */
    boolean forceLogout(Long userId);

    /**
     * 更新用户登录信息
     * 
     * @param userId 用户ID
     * @param loginIp 登录IP
     */
    void updateLoginInfo(Long userId, String loginIp);
}