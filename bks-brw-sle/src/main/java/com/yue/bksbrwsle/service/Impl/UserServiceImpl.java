package com.yue.bksbrwsle.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yue.bksbrwsle.common.PageUtils;
import com.yue.bksbrwsle.common.Result;
import com.yue.bksbrwsle.dto.*;
import com.yue.bksbrwsle.entity.User;
import com.yue.bksbrwsle.mapper.UserMapper;
import com.yue.bksbrwsle.service.UserService;
import com.yue.bksbrwsle.util.FileUploadUtils;
import com.yue.bksbrwsle.util.JwtUtils;
import com.yue.bksbrwsle.util.PasswordUtils;
import com.yue.bksbrwsle.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 */

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper; // 用于操作用户表

    @Autowired
    private PasswordUtils passwordUtils; // 密码加密工具类，用于加密密码

    @Autowired
    private JwtUtils jwtUtils; // JWT工具类，用于生成、校验Token

    @Autowired
    private RedisUtils redisUtils; // Redis工具类，用于黑名单管理

    @Autowired
    private FileUploadUtils fileUploadUtils; // 文件上传工具类，用于处理上传文件(头像)

    // 登录
    @Override
    public Result login(LoginRegisterDTO loginDTO){

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.效验用户名是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user1 = userMapper.selectOne(wrapper);
        if (user1 == null) {
            return Result.error("用户名或密码错误");
        }

        // 4.账号状态校验（禁用状态）
        if (user1.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系管理员");
        }

        // 5.密码校验（jBCrypt解密比对）
        if (!passwordUtils.verifyPassword(loginDTO.getPassword(), user1.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 6.生成JWT Token（含用户ID、用户名、角色、过期时间24小时）
        String token = jwtUtils.generateUserToken(user1.getUsername(), user1.getId(), user1.getRole());

        // 7.封装返回数据（Token+用户基础信息）
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user1.getId());
        data.put("username", user1.getUsername());
        data.put("realName", user1.getRealName());
        data.put("avatar", user1.getAvatar());
        data.put("role", user1.getRole());

        return Result.success("登录成功", data);


    }

    // 注册
    @Override
    public Result register(LoginRegisterDTO registerDTO){

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.用户名唯一性校验
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerDTO.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.paramError("用户名已存在，请更换");
        }

        // 3.手写DTO转换为User实体
        User user = new User();
        user.setUsername(registerDTO.getUsername());

        // 4.密码加密（jBCrypt）
        String encryptedPwd = passwordUtils.encryptPassword(registerDTO.getPassword());
        user.setPassword(encryptedPwd);

        // 5.头像、角色、状态在数据库中已有默认值，无需处理

        // 6.保存用户
        int rows = userMapper.insert(user);

        return rows > 0 ? Result.success("注册成功") : Result.error("注册失败");
    }

    // 新增用户(管理员专用)
    @Override
    public Result addUser(UserCreateDTO userCreateDTO){

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.用户名唯一性校验
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, userCreateDTO.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.paramError("用户名已存在，请更换");
        }

        // 3.构建用户对象
        User user = new User();
        user.setUsername(userCreateDTO.getUsername());
        user.setRole(userCreateDTO.getRole());

        // 4 密码加密（jBCrypt）
        String encryptedPwd = passwordUtils.encryptPassword(userCreateDTO.getPassword());
        user.setPassword(encryptedPwd);

        // 5.头像、角色、状态在数据库中已有默认值，无需处理

        // 6.保存用户
        int rows = userMapper.insert(user);

        return rows > 0 ? Result.success("新增成功") : Result.error("新增失败");
    }

    // 登出
    @Override
    public Result logout(String token){

        // 1.先验证Token有效性（无效Token无需处理）
        jwtUtils.validateToken(token);

        // 2.计算Token剩余有效期（秒）
        long remainingExpireTime = jwtUtils.getRemainingExpireTime(token);

        // 3.将Token加入黑名单（过期时间=剩余有效期）
        redisUtils.addBlacklist(token,remainingExpireTime);

        return Result.success("登出成功");

    }

    // 修改密码
    @Override
    public Result updatePassword(ChangePasswordDTO changePasswordDTO) {
        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.查询用户信息
        User user1 = userMapper.selectById(changePasswordDTO.getUserId());

        // 3.校验旧密码是否正确
        if (!passwordUtils.verifyPassword(changePasswordDTO.getOldPassword().trim(), user1.getPassword())) {
            return Result.error("旧密码输入错误");
        }

        // 5.加密新密码
        String encryptedNewPwd = passwordUtils.encryptPassword(changePasswordDTO.getNewPassword().trim());

        // 6.构建更新对象（只更新密码字段）
        User updateUser = new User();
        updateUser.setId(changePasswordDTO.getUserId());
        updateUser.setPassword(encryptedNewPwd);

        // 7.更新数据库密码
        int rows = userMapper.updateById(updateUser);

        return rows > 0 ? Result.success("密码修改成功") : Result.error("密码修改失败");
    }

    // 根据id获取用户详情
    @Override
    public Result getUser(Long id){

        // 1.参数校验
        if (id == null) {
            return Result.paramError("用户ID不能为空");
        }

        // 2.查询用户
        User user1 = userMapper.selectById(id);
        if (user1 == null) {
            return Result.notFound("用户不存在");
        }

        // 3.清空密码字段
        user1.setPassword(null);

        return Result.success("获取用户详情成功", user1);
    }

    // 获取当前登录用户信息
    @Override
    public Result getCurrentUser(Long currentUserId){

        // 调用getUser方法
        return getUser(currentUserId);
    }

    // 分页查询用户列表（管理员专用）
    @Override
    public Result getUserList(UserQueryReqDTO queryDTO){

        // 1.创建分页对象
        Page<User> page = PageUtils.createPage(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 2.构建查询条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 用户名模糊查询
        wrapper.like(StringUtils.hasText(queryDTO.getUsername()),User::getUsername, queryDTO.getUsername());

        // 真实姓名模糊查询
        wrapper.like(StringUtils.hasText(queryDTO.getRealName()),User::getRealName, queryDTO.getRealName());

        // 角色筛选
        wrapper.eq(queryDTO.getRole() != null,User::getRole, queryDTO.getRole());

        // 账号状态筛选
        wrapper.eq(queryDTO.getStatus() != null,User::getStatus, queryDTO.getStatus());

        // 按创建时间降序
        wrapper.orderByDesc(User::getCreateTime);

        // 3.执行分页查询
        IPage<User> userPage = userMapper.selectPage(page, wrapper);

        // 4.清空密码字段
        userPage.getRecords().forEach(au -> au.setPassword(null));

        // 5.封装分页结果（使用通用分页工具）
        return PageUtils.wrapPageResult(userPage);
    }

    // 修改个人信息
    @Override
    public Result updateUserInfo(UpdateProfileDTO updateProfileDTO, MultipartFile avatarFile, Long currentUserId) {

        // 1.参数校验（DTO注解已做基础校验，此处做业务校验）

        // 2.查询当前用户信息
        User user1 = userMapper.selectById(currentUserId);

        // 2.用户名唯一性校验，排除自己
        LambdaQueryWrapper<User> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(User::getUsername, updateProfileDTO.getUsername());
        wrapper1.ne(User::getId, currentUserId);
        if (userMapper.selectCount(wrapper1) > 0) {
            return Result.paramError("用户名已存在，请更换");
        }

        // 3.手机号唯一性校验，排除自己
        LambdaQueryWrapper<User> wrapper2 = new LambdaQueryWrapper<>();
        wrapper2.eq(User::getPhone, updateProfileDTO.getPhone());
        wrapper2.ne(User::getId, currentUserId);
        if (userMapper.selectCount(wrapper2) > 0) {
            return Result.paramError("手机号已存在，请更换");
        }

        // 4.邮箱唯一性校验，排除自己
        LambdaQueryWrapper<User> wrapper3 = new LambdaQueryWrapper<>();
        wrapper3.eq(User::getEmail, updateProfileDTO.getEmail());
        wrapper3.ne(User::getId, currentUserId);
        if (userMapper.selectCount(wrapper3) > 0) {
            return Result.paramError("邮箱已存在，请更换");
        }

        // 6.处理头像文件上传
        String avatarUrl = user1.getAvatar(); // 保持原头像
        if (avatarFile != null && !avatarFile.isEmpty()) {
            // 上传新头像
            avatarUrl = fileUploadUtils.uploadFile(avatarFile, "avatar");
            // 可以添加删除旧头像文件的逻辑，避免存储空间浪费
        }
        else if (StringUtils.hasText(updateProfileDTO.getAvatar())) {
            // 如果通过URL方式设置头像，使用URL
            avatarUrl = updateProfileDTO.getAvatar();
        }

        // 5.构建更新对象（只更新允许修改的字段）
        User user2 = new User();
        user2.setId(currentUserId); // 固定更新当前登录用户
        user2.setUsername(updateProfileDTO.getUsername());
        user2.setRealName(updateProfileDTO.getRealName());
        user2.setPhone(updateProfileDTO.getPhone());
        user2.setEmail(updateProfileDTO.getEmail());
        user2.setAvatar(avatarUrl);

        // 6.执行更新操作
        int rows = userMapper.updateById(user2);

        return rows > 0 ? Result.success("个人信息修改成功") : Result.error("个人信息修改失败");
    }

    // 启用/禁用用户账号（管理员专用）
    @Override
    public Result updateUserStatus(Integer status, Long id, Long currentUserId){

        // 1.校验是否尝试修改自己的状态
        if (id.equals(currentUserId)) {
            return Result.error("不能修改自己的账号状态");
        }

        // 2.查询目标用户信息
        User user1 = userMapper.selectById(id);

        // 3.校验目标用户是否为管理员
        if (user1.getRole() == 1) {
            return Result.error("只能修改普通账号状态");
        }

        // 4.创建用户对象
        User user = new User();
        user.setStatus(status);
        user.setId(id);

        // 5.更新数据库
        int rows = userMapper.updateById(user);

        return rows > 0 ? Result.success("账号状态修改成功") : Result.error("账号状态修改失败");
    }

}