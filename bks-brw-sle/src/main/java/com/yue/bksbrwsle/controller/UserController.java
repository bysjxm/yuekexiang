package com.yue.bksbrwsle.controller;

import com.yue.bksbrwsle.annotation.YueKeXiangRequirePermission;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.*;
import com.yue.bksbrwsle.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户控制器
 * 控制器：控制器是用来处理HTTP请求的，它负责接收请求，处理请求，返回响应(接受参数，调用业务方法，返回结果)。
 */

@RestController // 这是一个控制器类，所有方法都是以HTTP请求的方式暴露给外部调用。
@RequestMapping("/api/user") // 所有请求的前缀为/api/user，如/api/user/login。
public class UserController {

    @Autowired
    private UserService userService; // 用于调用用户的业务方法

    // 用户登录 - 公开接口
    @PostMapping("/login")
    public Result login(@Validated @RequestBody LoginRegisterDTO loginDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.login(loginDTO);
        // 3.返回结果
        return result;
    }

    // 用户注册 - 公开接口
    @PostMapping("/register")
    public Result register(@Validated @RequestBody LoginRegisterDTO registerDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.register(registerDTO);
        // 3.返回结果
        return result;
    }

    // 新增用户 - 仅管理员
    @PostMapping("/addUser")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result addUser(@Validated @RequestBody UserCreateDTO userCreateDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.addUser(userCreateDTO);
        // 3.返回结果
        return result;
    }

    // 登出 - 所有登录用户
    @PostMapping("/logout")
    @YueKeXiangRequirePermission
    public Result logout(HttpServletRequest request){
        // 1.接收参数，从请求头中提取Token（格式：Bearer {token}）
        String token = request.getHeader("Authorization").substring(7);
        // 2.调用业务
        Result result = userService.logout(token);
        // 3.返回结果
        return result;
    }

    // 修改密码 - 所有登录用户
    @PutMapping("/updatePassword")
    @YueKeXiangRequirePermission
    public Result updatePassword(@RequestBody ChangePasswordDTO changePasswordDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.updatePassword(changePasswordDTO);
        // 3.返回结果
        return result;
    }

    // 根据ID获取用户详情 - 所有登录用户
    @GetMapping("/getUser/{id}")
    @YueKeXiangRequirePermission
    public Result getUser(@PathVariable Long id) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.getUser(id);
        // 3.返回结果
        return result;
    }

    // 获取当前登录用户信息 - 所有登录用户
    @GetMapping("/getCurrentUser")
    @YueKeXiangRequirePermission
    public Result getCurrentUser(HttpServletRequest request) {
        // 1.接收参数，从请求Attribute中获取当前用户ID（由AuthInterceptor拦截器设置）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2. 调用业务
        Result result = userService.getCurrentUser(currentUserId);
        // 3. 返回结果
        return result;
    }

    // 分页查询用户列表 - 仅管理员
    @GetMapping("/list")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result getUserList(UserQueryReqDTO queryDTO) {
        // 1.接收参数
        // 2.调用业务
        Result result = userService.getUserList(queryDTO);
        // 3.返回结果
        return result;
    }

    // 修改个人信息 - 所有登录用户
    @PutMapping("/updateProfile")
    @YueKeXiangRequirePermission
    public Result updateUserInfo(@Validated @ModelAttribute UpdateProfileDTO updateProfileDTO, @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile, HttpServletRequest request) {
        // 1.从请求Attribute中获取当前登录用户ID（拦截器已设置）
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务层方法
        Result result = userService.updateUserInfo(updateProfileDTO,avatarFile, currentUserId);
        // 3.返回结果
        return result;
    }

    // 启用/禁用用户账号 - 仅管理员
    @PutMapping("/status/{status}")
    @YueKeXiangRequirePermission(adminOnly = true)
    public Result updateUserStatus(@PathVariable Integer status,Long id, HttpServletRequest request) {
        // 1.接收参数，从请求Attribute中获取当前用户ID
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        // 2.调用业务
        Result result = userService.updateUserStatus(status, id, currentUserId);
        // 3.返回结果
        return result;
    }

}