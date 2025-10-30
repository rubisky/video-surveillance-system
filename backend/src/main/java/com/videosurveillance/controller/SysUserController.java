package com.videosurveillance.controller;

import com.videosurveillance.common.annotation.Log;
import com.videosurveillance.common.constant.UserConstants;
import com.videosurveillance.common.result.Result;
import com.videosurveillance.common.result.ResultCode;
import com.videosurveillance.common.utils.SecurityUtils;
import com.videosurveillance.common.utils.StringUtils;
import com.videosurveillance.common.utils.poi.ExcelUtil;
import com.videosurveillance.entity.SysUser;
import com.videosurveillance.entity.SysRole;
import com.videosurveillance.service.SysUserService;
import com.videosurveillance.service.SysRoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.apache.commons.lang3.ArrayUtils;

/**
 * 用户管理控制器
 * 处理用户相关的HTTP请求
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户管理相关接口")
public class SysUserController extends BaseController {

    private final SysUserService userService;

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/list")
    @Operation(summary = "获取用户列表", description = "分页获取用户列表")
    public Result<IPage<SysUser>> list(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "用户名称") @RequestParam(required = false) String userName,
            @Parameter(description = "用户状态") @RequestParam(required = false) String status,
            @Parameter(description = "部门ID") @RequestParam(required = false) Long deptId) {
        
        IPage<SysUser> page = userService.selectUserList(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize), userName, status, deptId);
        return success(page);
    }

    /**
     * 根据用户编号获取详细信息
     */
    @GetMapping(value = "/{userId}")
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    public Result<SysUser> getInfo(@PathVariable Long userId) {
        userService.checkUserDataScope(userId);
        return success(userService.selectUserById(userId));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @Operation(summary = "新增用户", description = "添加新用户")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.INSERT)
    public Result<Void> add(@Validated @RequestBody SysUser user) {
        if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user))) {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            return error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setCreateBy(SecurityUtils.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        return toResult(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @PutMapping
    @Operation(summary = "修改用户", description = "更新用户信息")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> edit(@Validated @RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user))) {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(SecurityUtils.getUsername());
        return toResult(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userIds}")
    @Operation(summary = "删除用户", description = "批量删除用户")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.DELETE)
    public Result<Void> remove(@PathVariable Long[] userIds) {
        if (ArrayUtils.contains(userIds, SecurityUtils.getUserId())) {
            return error("当前用户不能删除");
        }
        return toResult(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @PutMapping("/resetPwd")
    @Operation(summary = "重置密码", description = "重置用户密码")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> resetPwd(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(SecurityUtils.getUsername());
        return toResult(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @PutMapping("/changeStatus")
    @Operation(summary = "修改用户状态", description = "启用/禁用用户")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> changeStatus(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setUpdateBy(SecurityUtils.getUsername());
        return toResult(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @GetMapping("/authRole/{userId}")
    @Operation(summary = "获取用户角色", description = "获取用户的授权角色")
    public Result<SysUser> authRole(@PathVariable Long userId) {
        SysUser user = userService.selectUserById(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        user.setRoles(roles);
        return success(user);
    }

    /**
     * 用户授权角色
     */
    @PutMapping("/authRole")
    @Operation(summary = "用户授权角色", description = "为用户分配角色")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.GRANT)
    public Result<Void> insertAuthRole(Long userId, Long[] roleIds) {
        userService.checkUserDataScope(userId);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    public Result<SysUser> profile() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = userService.selectUserById(userId);
        return success(user);
    }

    /**
     * 修改用户个人信息
     */
    @PutMapping("/profile")
    @Operation(summary = "修改个人信息", description = "修改当前用户的个人信息")
    @Log(title = "个人信息", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> updateProfile(@RequestBody SysUser user) {
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (StringUtils.isNotEmpty(user.getEmail()) && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUserName(SecurityUtils.getUsername());
        user.setPassword(null);
        user.setAvatar(null);
        if (userService.updateUserProfile(user) > 0) {
            return success();
        }
        return error("个人资料修改失败");
    }

    /**
     * 重置密码
     */
    @PutMapping("/profile/updatePwd")
    @Operation(summary = "修改密码", description = "修改当前用户的登录密码")
    @Log(title = "个人信息", businessType = UserConstants.BusinessType.UPDATE)
    public Result<Void> updatePwd(String oldPassword, String newPassword) {
        Long userId = SecurityUtils.getUserId();
        String userName = SecurityUtils.getUsername();
        SysUser user = userService.selectUserById(userId);
        if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            return error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, user.getPassword())) {
            return error("新密码不能与旧密码相同");
        }
        user.setPassword(SecurityUtils.encryptPassword(newPassword));
        user.setUpdateBy(userName);
        if (userService.resetPwd(user) > 0) {
            return success();
        }
        return error("密码修改异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @PostMapping("/profile/avatar")
    @Operation(summary = "上传头像", description = "上传用户头像")
    @Log(title = "用户头像", businessType = UserConstants.BusinessType.UPDATE)
    public Result<String> avatar(@RequestParam("avatarfile") MultipartFile file) throws IOException {
        if (!file.isEmpty()) {
            Long userId = SecurityUtils.getUserId();
            String avatar = FileUploadUtils.upload(RuoYiConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION);
            if (userService.updateUserAvatar(userId, avatar)) {
                AjaxResult ajax = AjaxResult.success();
                ajax.put("imgUrl", avatar);
                return ajax;
            }
        }
        return error("上传图片异常，请联系管理员");
    }

    /**
     * 导入用户数据
     */
    @PostMapping("/importData")
    @Operation(summary = "导入用户", description = "批量导入用户数据")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.IMPORT)
    public Result<String> importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        String operName = SecurityUtils.getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    /**
     * 导出用户数据
     */
    @PostMapping("/export")
    @Operation(summary = "导出用户", description = "导出用户数据到Excel")
    @Log(title = "用户管理", businessType = UserConstants.BusinessType.EXPORT)
    public void export(HttpServletResponse response, SysUser user) {
        List<SysUser> list = userService.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    /**
     * 响应返回结果
     */
    protected Result<Void> toResult(int rows) {
        return rows > 0 ? success() : error();
    }
}