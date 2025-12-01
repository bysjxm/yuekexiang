package com.yue.bksbrwsle.service;

import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户服务接口
 */

public interface UserService {

    // 登录
    Result login(LoginRegisterDTO loginDTO);

    // 注册
    Result register(LoginRegisterDTO registerDTO);

    // 新增用户(管理员专用)
    Result addUser(UserCreateDTO userCreateDTO);

    // 登出
    Result logout(String token);

    // 修改密码
    Result updatePassword(ChangePasswordDTO changePasswordDTO);

    // 根据id获取用户详情
    Result getUser(Long id);

    // 获取当前登录用户信息(个人信息)
    Result getCurrentUser(Long currentUserId);

    // 分页查询用户列表（管理员专用）
    Result getUserList(UserQueryReqDTO queryDTO);

    // 修改个人信息
    Result updateUserInfo(UpdateProfileDTO updateProfileDTO, MultipartFile avatarFile, Long currentUserId);

    // 启用/禁用用户账号（管理员专用）
    Result updateUserStatus(Integer status, Long id, Long currentUserId);

}