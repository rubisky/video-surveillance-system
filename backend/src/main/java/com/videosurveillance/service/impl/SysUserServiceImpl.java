package com.videosurveillance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.videosurveillance.common.PageResult;
import com.videosurveillance.common.constant.Constants;
import com.videosurveillance.common.exception.ServiceException;
import com.videosurveillance.common.utils.JwtUtils;
import com.videosurveillance.common.utils.SecurityUtils;
import com.videosurveillance.entity.SysUser;
import com.videosurveillance.entity.SysUserRole;
import com.videosurveillance.mapper.SysUserMapper;
import com.videosurveillance.mapper.SysUserRoleMapper;
import com.videosurveillance.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 * 
 * @author Video Surveillance Team
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public String login(String username, String password) {
        // 参数校验
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new ServiceException("用户名或密码不能为空");
        }

        // 用户验证
        Authentication authentication = null;
        try {
            UsernamePasswordAuthenticationToken authenticationToken = 
                new UsernamePasswordAuthenticationToken(username, password);
            authentication = authenticationManager.authenticate(authenticationToken);
        } catch (Exception e) {
            throw new ServiceException("用户名或密码错误");
        }

        // 获取用户信息
        SysUser user = (SysUser) authentication.getPrincipal();
        if (user.getStatus() == 1) {
            throw new ServiceException("账号已被禁用");
        }

        // 生成JWT令牌
        String token = jwtUtils.generateToken(user.getUserId().toString());
        String refreshToken = jwtUtils.generateRefreshToken(user.getUserId().toString());

        // 保存用户信息到Redis
        String userKey = Constants.LOGIN_USER_KEY + token;
        redisTemplate.opsForValue().set(userKey, user, jwtUtils.getExpiration(), TimeUnit.SECONDS);

        // 更新登录信息
        updateLoginInfo(user.getUserId(), SecurityUtils.getIpAddress());

        return token;
    }

    @Override
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            String userKey = Constants.LOGIN_USER_KEY + token;
            redisTemplate.delete(userKey);
        }
        SecurityContextHolder.clearContext();
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new ServiceException("刷新令牌无效");
        }

        String userId = jwtUtils.getUserIdFromToken(refreshToken);
        SysUser user = getById(Long.valueOf(userId));
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 生成新的访问令牌
        String newToken = jwtUtils.generateToken(userId);
        
        // 更新Redis中的用户信息
        String userKey = Constants.LOGIN_USER_KEY + newToken;
        redisTemplate.opsForValue().set(userKey, user, jwtUtils.getExpiration(), TimeUnit.SECONDS);

        return newToken;
    }

    @Override
    public SysUser getUserInfo(Long userId) {
        SysUser user = getById(userId);
        if (user != null) {
            user.setRoles(userMapper.selectUserRoles(userId));
            user.setPermissions(userMapper.selectUserPermissions(userId));
        }
        return user;
    }

    @Override
    public SysUser getCurrentUser() {
        Long userId = SecurityUtils.getUserId();
        return getUserInfo(userId);
    }

    @Override
    public PageResult<SysUser> getUserList(Integer pageNum, Integer pageSize, String username, String nickname, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(SysUser::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.eq(SysUser::getDelFlag, 0);
        wrapper.orderByDesc(SysUser::getCreateTime);

        IPage<SysUser> userPage = page(page, wrapper);
        
        // 查询用户角色信息
        userPage.getRecords().forEach(user -> {
            user.setRoles(userMapper.selectUserRoles(user.getUserId()));
        });

        return new PageResult<>(userPage);
    }

    @Override
    @Transactional
    public boolean createUser(SysUser user) {
        // 参数校验
        if (user == null) {
            throw new ServiceException("用户信息不能为空");
        }
        if (!StringUtils.hasText(user.getUsername())) {
            throw new ServiceException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new ServiceException("密码不能为空");
        }

        // 检查用户名是否已存在
        if (checkUsernameExists(user.getUsername(), null)) {
            throw new ServiceException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && checkEmailExists(user.getEmail(), null)) {
            throw new ServiceException("邮箱已存在");
        }

        // 检查手机号是否已存在
        if (StringUtils.hasText(user.getPhone()) && checkPhoneExists(user.getPhone(), null)) {
            throw new ServiceException("手机号已存在");
        }

        // 设置默认昵称
        if (!StringUtils.hasText(user.getNickname())) {
            user.setNickname(user.getUsername());
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(0);
        }

        // 保存用户
        boolean result = save(user);
        if (result && !CollectionUtils.isEmpty(user.getRoles())) {
            // 分配角色
            assignRoles(user.getUserId(), user.getRoles().stream().map(role -> role.getRoleId()).collect(java.util.stream.Collectors.toList()));
        }

        return result;
    }

    @Override
    @Transactional
    public boolean updateUser(SysUser user) {
        // 参数校验
        if (user == null || user.getUserId() == null) {
            throw new ServiceException("用户信息不能为空");
        }

        // 检查用户是否存在
        SysUser existingUser = getById(user.getUserId());
        if (existingUser == null) {
            throw new ServiceException("用户不存在");
        }

        // 检查用户名是否已存在
        if (StringUtils.hasText(user.getUsername()) && checkUsernameExists(user.getUsername(), user.getUserId())) {
            throw new ServiceException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getEmail()) && checkEmailExists(user.getEmail(), user.getUserId())) {
            throw new ServiceException("邮箱已存在");
        }

        // 检查手机号是否已存在
        if (StringUtils.hasText(user.getPhone()) && checkPhoneExists(user.getPhone(), user.getUserId())) {
            throw new ServiceException("手机号已存在");
        }

        // 更新用户
        boolean result = updateById(user);
        if (result && !CollectionUtils.isEmpty(user.getRoles())) {
            // 更新角色
            assignRoles(user.getUserId(), user.getRoles().stream().map(role -> role.getRoleId()).collect(java.util.stream.Collectors.toList()));
        }

        return result;
    }

    @Override
    @Transactional
    public boolean deleteUsers(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return false;
        }

        // 检查是否包含超级管理员
        for (Long userId : userIds) {
            if (userId == 1L) {
                throw new ServiceException("不能删除超级管理员");
            }
        }

        // 删除用户角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysUserRole::getUserId, userIds);
        userRoleMapper.delete(wrapper);

        // 删除用户
        return removeByIds(userIds);
    }

    @Override
    @Transactional
    public boolean resetPassword(List<Long> userIds, String password) {
        if (CollectionUtils.isEmpty(userIds) || !StringUtils.hasText(password)) {
            return false;
        }

        String encodedPassword = passwordEncoder.encode(password);
        return userMapper.resetPasswordBatch(userIds, encodedPassword) > 0;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        // 参数校验
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new ServiceException("密码不能为空");
        }

        // 获取用户信息
        SysUser user = getById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ServiceException("旧密码错误");
        }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        return userMapper.updatePassword(userId, encodedPassword) > 0;
    }

    @Override
    @Transactional
    public boolean updateUserStatus(List<Long> userIds, Integer status) {
        if (CollectionUtils.isEmpty(userIds) || status == null) {
            return false;
        }

        // 检查是否包含超级管理员
        for (Long userId : userIds) {
            if (userId == 1L) {
                throw new ServiceException("不能修改超级管理员状态");
            }
        }

        return userMapper.updateStatusBatch(userIds, status) > 0;
    }

    @Override
    @Transactional
    public boolean assignRoles(Long userId, List<Long> roleIds) {
        if (userId == null) {
            return false;
        }

        // 删除原有角色
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        userRoleMapper.delete(wrapper);

        // 分配新角色
        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }

        return true;
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        return userMapper.selectUserRoles(userId).stream()
                .map(role -> role.getRoleKey())
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        return userMapper.selectUserPermissions(userId);
    }

    @Override
    public boolean checkUsernameExists(String username, Long userId) {
        return userMapper.checkUsernameExists(username, userId != null ? userId : 0L) > 0;
    }

    @Override
    public boolean checkEmailExists(String email, Long userId) {
        return userMapper.checkEmailExists(email, userId != null ? userId : 0L) > 0;
    }

    @Override
    public boolean checkPhoneExists(String phone, Long userId) {
        return userMapper.checkPhoneExists(phone, userId != null ? userId : 0L) > 0;
    }

    @Override
    public List<SysUser> getOnlineUsers() {
        return userMapper.selectOnlineUsers();
    }

    @Override
    public boolean forceLogout(Long userId) {
        // 这里可以实现强制用户下线的逻辑
        // 例如：清除Redis中的用户会话信息
        return true;
    }

    @Override
    public void updateLoginInfo(Long userId, String loginIp) {
        userMapper.updateLoginInfo(userId, loginIp, LocalDateTime.now());
    }
}