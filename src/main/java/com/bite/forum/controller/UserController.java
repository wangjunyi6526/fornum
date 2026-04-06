package com.bite.forum.controller;

import com.bite.forum.common.AppResult;
import com.bite.forum.common.ResultCode;
import com.bite.forum.config.AppConfig;
import com.bite.forum.exception.ApplicationException;
import com.bite.forum.model.User;
import com.bite.forum.service.IUserService;
import com.bite.forum.utils.MD5Util;
import com.bite.forum.utils.StringUtil;
import com.bite.forum.utils.UUIDUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

//对Controller进行接口的描述
@Api(tags = "用户接口")
//日志注解
@Slf4j
//这是一个返回数据的Controller
@RestController
//一级路由映射
@RequestMapping("user")
public class UserController {
    @Resource
    private IUserService userService;

    /**
     *
     * @param username 用户名
     * @param password 密码
     * @param nickname 昵称
     * @param passwordRepeat 确认密码
     * @return
     */
    @ApiOperation("用户注册")
    @PostMapping("/register")
    public AppResult register(@ApiParam("用户名") @RequestParam("username") @NonNull String username,
                              @ApiParam("密码") @RequestParam("password") @NonNull String password,
                              @ApiParam("昵称") @RequestParam("nickname") @NonNull String nickname,
                              @ApiParam("确认密码") @RequestParam("passwordRepeat") @NonNull String passwordRepeat) {
        //校验密码与重复密码是否相同
        if(!password.equals(passwordRepeat)) {
            //打印日志
            log.warn(ResultCode.FAILED_TWO_PWD_NOT_SAME.toString());
            return AppResult.failed(ResultCode.FAILED_TWO_PWD_NOT_SAME);
        }
        //准备数据
        User user = new User();
        user.setUsername(username);
        user.setNickname(nickname);
        //处理密码
        //1.生成盐
        String salt = UUIDUtil.UUID_32();
        user.setSalt(salt);
        //2.生成密码的密文
        String encryptPassword = MD5Util.md5Salt(password, salt);
        user.setPassword(encryptPassword);
        //调用Service层
        userService.createNormalUser(user);
        //返回结果
        return AppResult.success();
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public AppResult login(HttpServletRequest request,
                           @ApiParam("用户名") @RequestParam("username") @NonNull String username,
                           @ApiParam("密码") @RequestParam("password") @NonNull String password) {
        //1.调用service中的登录方法，返回User对象
        User user = userService.login(username, password);
        if(user == null) {
            //打印日志
            log.warn(ResultCode.FAILED_LOGIN.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_LOGIN));

        }
        //2.如果登录成功，把用户对象设置到session的作用域中
        HttpSession session = request.getSession(true);
        session.setAttribute(AppConfig.USER_SESSION_KEY, user);
        //3.返回结果
        return AppResult.success();
    }

    @ApiOperation("用户信息")
    @GetMapping("/info")
    public AppResult<User> getUserInfo(HttpServletRequest request, @ApiParam("用户id") @RequestParam(value = "id", required = false) Long id) {
        User user = null;
        if(id == null) {
            //1. 如果id为空，从session中获取当前用户的信息
            HttpSession session = request.getSession(false);
            //从session中获取当前用户的信息
            user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        } else {
            //2. 如果id不为空，从数据库中按id查询用户信息
            user = userService.selectById(id);
        }
        //判断用户对象是否为空
        if(user == null) {
            return AppResult.failed(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        //返回正常的结果
        return AppResult.success(user);
    }

    /**
     * 退出登录
     * @return
     */
    @ApiOperation("退出登录")
    @GetMapping("logout")
    public AppResult logout(HttpServletRequest request) {
        //获取session对象
        HttpSession session = request.getSession(false);
        //判断session是否有效
        if(session != null) {
            //打印日志
            log.info("退出成功");
            //表示用户在登录状态，直接销毁session
            session.invalidate();
        }

        return AppResult.success("退出登录成功");
    }

    @PostMapping("/modifyInfo")
    @ApiOperation("修改个人信息")
    public AppResult modifyInfo(HttpServletRequest request, @ApiParam("用户名") @RequestParam(value = "username",required = false) String username,
                                @ApiParam("昵称") @RequestParam(value = "nickname",required = false) String nickname,
                                @ApiParam("性别") @RequestParam(value = "gender",required = false) Byte gender,
                                @ApiParam("手机号") @RequestParam(value = "phoneNum",required = false) String phoneNum,
                                @ApiParam("邮箱") @RequestParam(value = "email",required = false) String email,
                                @ApiParam("个人简介") @RequestParam(value = "remark",required = false) String remark) {
        if(StringUtil.isEmpty(username) && StringUtil.isEmpty(nickname)
        && gender == null && StringUtil.isEmpty(phoneNum)
        && StringUtil.isEmpty(email) && StringUtil.isEmpty(remark)) {
            return AppResult.failed("请输入要修改的信息");
        }
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //校验用户状态
        if (user.getState() == 1) {
            //返回错误信息
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }
        //封装对象
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setUsername(username);
        updateUser.setNickname(nickname);
        updateUser.setPhoneNum(phoneNum);
        updateUser.setGender(gender);
        updateUser.setEmail(email);
        updateUser.setRemark(remark);

        //调用service
        userService.modifyInfo(updateUser);
        //查询最新的用户信息
        User user1 = userService.selectById(user.getId());
        //把最新的用户信息设置到session中
        session.setAttribute(AppConfig.USER_SESSION_KEY, user1);
        //返回结果
        return AppResult.success(user1);
    }

    @PostMapping("/modifyPwd")
    @ApiOperation("修改密码")
    public AppResult modifyPassword(HttpServletRequest request,
                                    @ApiParam("原密码") @RequestParam("oldPassword") @NonNull String oldPassword,
                                    @ApiParam("新密码") @RequestParam("newPassword") @NonNull String newPassword,
                                    @ApiParam("确认新密码") @RequestParam("passwordRepeat") @NonNull String passwordRepeat) {
        //检验新密码与确认密码是否相同
        if(!newPassword.equals(passwordRepeat)) {
            //返回错误描述
            return AppResult.failed(ResultCode.FAILED_TWO_PWD_NOT_SAME);
        }
        //从session获取当前登陆用户的信息
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        //调用service
        userService.modifyPassword(user.getId(), newPassword, oldPassword);
        //销毁session
        if(session != null) {
            session.invalidate();
        }
        return AppResult.success();
    }

    @PostMapping("/uploadAvatar")
    @ApiOperation("上传头像")
    public AppResult uploadAvatar(HttpServletRequest request,
                                  @ApiParam("头像文件") @RequestParam("avatar") MultipartFile file) {
        // 从session获取当前登录用户
        HttpSession session = request.getSession(false);
        if (session == null) {
            return AppResult.failed("用户未登录");
        }
        User user = (User) session.getAttribute(AppConfig.USER_SESSION_KEY);
        if (user == null) {
            return AppResult.failed("用户未登录");
        }

        // 校验用户状态
        if (user.getState() == 1) {
            return AppResult.failed(ResultCode.FAILED_USER_BANNED);
        }

        // 调用service上传头像
        String avatarUrl = userService.uploadAvatar(user.getId(), file);

        // 查询最新的用户信息并更新session
        User updatedUser = userService.selectById(user.getId());
        session.setAttribute(AppConfig.USER_SESSION_KEY, updatedUser);

        // 返回结果
        return AppResult.success("avatarUrl", avatarUrl);
    }
}
