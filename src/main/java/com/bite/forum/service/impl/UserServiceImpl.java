package com.bite.forum.service.impl;

import com.bite.forum.common.AppResult;
import com.bite.forum.common.ResultCode;
import com.bite.forum.dao.UserMapper;
import com.bite.forum.exception.ApplicationException;
import com.bite.forum.model.User;
import com.bite.forum.service.IUserService;
import com.bite.forum.utils.MD5Util;
import com.bite.forum.utils.StringUtil;
import com.bite.forum.utils.UUIDUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Date;

@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    @Resource
    private UserMapper userMapper;

    @Value("${pic.local-path}")
    private String localPath;

    @Override
    public void createNormalUser(User user) {
        //1.非空校验
        if(user == null || StringUtil.isEmpty(user.getUsername())
        || StringUtil.isEmpty(user.getNickname()) ||StringUtil.isEmpty(user.getPassword())) {
            //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常，统一抛出ApplicationException
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE.toString()));

        }
        //2.按用户名查询用户信息
        User existUser = userMapper.selectByUserName(user.getUsername());
        //2.1判断用户是否存在
        if(existUser != null) {
            //打印日志
            log.info(ResultCode.FAILED_USER_EXISTS.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_USER_EXISTS.toString()));

        }
        //3.新增用户流程，设置默认值
        user.setGender((byte) 2);
        user.setArticleCount(0);
        user.setIsAdmin((byte) 0);
        user.setState((byte) 0);
        user.setDeleteState((byte) 0);
        //当前日期
        Date date = new Date();
        user.setCreateTime(date);
        user.setUpdateTime(date);
        //写入数据库
        int row = userMapper.insertSelective(user);
        if(row != 1) {
            //打印日志
            log.info(ResultCode.FAILED_CREATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_CREATE.toString()));

        }
        //打印日志
        log.info("新增用户成功，username = " + user.getUsername());
    }

    @Override
    public User selectByUserName(String username) {
        //非空校验
        if(StringUtil.isEmpty(username)) {
           //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));

        }
        //返回查询的结果
        return userMapper.selectByUserName(username);
    }

    @Override
    public User login(String username, String password) {
        //1.非空校验
        if(StringUtil.isEmpty(username) || StringUtil.isEmpty(password)) {
            //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }
        //2.按用户名查询用户信息
        User user = selectByUserName(username);
        //3.对查询结果做非空校验
        if(user == null) {
            //打印日志
            log.warn(ResultCode.FAILED_LOGIN.toString() + ", username = " + username);
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_LOGIN));
        }
        //4。对密码做校验
        String encryptPassword = MD5Util.md5Salt(password, user.getSalt());
        if(!encryptPassword.equalsIgnoreCase(user.getPassword())) {
            //打印日志
            log.warn(ResultCode.FAILED_LOGIN.toString() + ", 密码错误, password = " + password);
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_LOGIN));
        }
        //5.登录成功，返回用户信息
        return user;
    }

    @Override
    public User selectById(Long id) {
        //非空校验
        if(id == null) {
            //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }
        //调用DAO查询数据库并获取对象
        User user = userMapper.selectByPrimaryKey(id);
        return user;
    }

    @Override
    public void addOneArticleCountById(Long id) {
        if(id == null || id <= 0) {
            //打印日志
            log.warn(ResultCode.FAILED_BOARD_ARTICLE_COUNT.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_BOARD_ARTICLE_COUNT));
        }
        //查询用户信息
        User user = userMapper.selectByPrimaryKey(id);
        if(user == null) {
            //打印日志
            log.warn(ResultCode.ERROR_IS_NULL.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.ERROR_IS_NULL));
        }
        //更新用户的发帖数量
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setArticleCount(user.getArticleCount() + 1);

        //写入数据库
        int row = userMapper.updateByPrimaryKeySelective(updateUser);
        if(row != 1) {
            log.warn(ResultCode.FAILED.toString() + "，受影响的行数不等于1");
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED));
        }
    }

    @Override
    public void subOneArticleCountById(Long id) {
        if(id == null || id <= 0) {
            //打印日志
            log.warn(ResultCode.FAILED_BOARD_ARTICLE_COUNT.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_BOARD_ARTICLE_COUNT));
        }
        //查询用户信息
        User user = userMapper.selectByPrimaryKey(id);
        if(user == null) {
            //打印日志
            log.warn(ResultCode.ERROR_IS_NULL.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.ERROR_IS_NULL));
        }
        //更新用户的发帖数量
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setArticleCount(user.getArticleCount() - 1);

        //判断是否小于0
        if(updateUser.getArticleCount() < 0) {
            updateUser.setArticleCount(0);
        }

        //写入数据库
        int row = userMapper.updateByPrimaryKeySelective(updateUser);
        if(row != 1) {
            log.warn(ResultCode.FAILED + "，受影响的行数不等于1");
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED));
        }
    }

    @Override
    public void modifyInfo(User user) {
        if(user == null || user.getId() <= 0 || user.getId() == null) {
            //打印日志
            log.info(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }
        //检验用户信息是否存在
        User existUser = userMapper.selectByPrimaryKey(user.getId());
        if(existUser == null) {
            //打印日志
            log.warn(ResultCode.FAILED_USER_NOT_EXISTS.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_USER_NOT_EXISTS));
        }
        //定义一个标志位
        boolean checkAttr = false;
        //定义一个专门用来更新的对象，防止用户传入的对象设置了其他的属性
        User updateUser = new User();
        //设置用户Id
        updateUser.setId(user.getId());
        //对每一个参数校验并赋值
        if(!StringUtil.isEmpty(user.getUsername()) && !existUser.getUsername().equals(user.getUsername())) {
            //需要更新用户名时，进行唯一性校验
            User checkUser = userMapper.selectByUserName(user.getUsername());
            if(checkUser != null) {
                //用户已存在
                log.warn(ResultCode.FAILED_USER_EXISTS.toString());
                //抛出异常
                throw new ApplicationException(AppResult.failed(ResultCode.FAILED_USER_EXISTS));
            }
            //没有找到相应的用户，可以修改用户名
            updateUser.setUsername(user.getUsername());
            //更新表示位
            checkAttr = true;
        }

        if(!StringUtil.isEmpty(user.getNickname()) && !user.getNickname().equals(existUser.getNickname())) {
            //设置昵称
            updateUser.setNickname(user.getNickname());
            //设置标志位
            checkAttr = true;
        }

        if(user.getGender() != null && user.getGender() != existUser.getGender()) {
            //设置性别
            updateUser.setGender(user.getGender());
            //合法性校验
            if(updateUser.getGender() < 0 || updateUser.getGender() > 2) {
                updateUser.setGender((byte)2);
            }
            //设置标志位
            checkAttr = true;
        }

        if(user.getEmail() != null) {
            //设置邮箱
            updateUser.setEmail(user.getEmail());
            //设置标志位
            checkAttr = true;
        }

        if(user.getPhoneNum() != null) {
            //设置手机号
            updateUser.setPhoneNum(user.getPhoneNum());
            //设置标志位
            checkAttr = true;
        }

        if(user.getRemark() != null) {
            //设置个人简介
            updateUser.setRemark(user.getRemark());
            //设置标志位
            checkAttr = true;
        }
        //根据标志位来决定是否可以更新
        if(checkAttr == false) {
            //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }
        //调用DAO
        int row = userMapper.updateByPrimaryKeySelective(updateUser);
        if(row != 1) {
            log.warn(ResultCode.FAILED + "，受影响的行数不等于1");
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED));
        }
    }

    @Override
    public void modifyPassword(Long id, String newPassword, String oldPassword) {
        //非空校验
        if(id == null || id <= 0 || StringUtil.isEmpty(newPassword) ||
        StringUtil.isEmpty(oldPassword)) {
            //打印日志
            log.info(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }
        //查询用户信息
        User user = userMapper.selectByPrimaryKey(id);
        if(user == null || user.getDeleteState() == 1) {
            //打印日志
            log.warn(ResultCode.FAILED_USER_NOT_EXISTS.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_USER_NOT_EXISTS));
        }
        //校验老密码是否正确
        //对老密码进行加密，获取密文
        String oldEncryptPassword = MD5Util.md5Salt(oldPassword, user.getSalt());
        //与用户当前密码进行比较
        if(!oldEncryptPassword.equalsIgnoreCase(user.getPassword())) {
            //打印日志
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            //抛出异常
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }

        //生成一个新的盐值
        String salt = UUIDUtil.UUID_32();
        //生成新密码的密文
        String encryptPassword = MD5Util.md5Salt(newPassword,salt);

        //构造要更新的对象
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setPassword(encryptPassword);
        updateUser.setSalt(salt);
        Date date = new Date();
        updateUser.setUpdateTime(date);

        //调用DAO
        int row = userMapper.updateByPrimaryKeySelective(updateUser);
        if(row != 1) {
            log.warn(ResultCode.FAILED + "，受影响的行数不等于1");
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED));
        }
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        // 非空校验
        if (userId == null || userId <= 0 || file == null) {
            log.warn(ResultCode.FAILED_PARAMS_VALIDATE.toString());
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_PARAMS_VALIDATE));
        }

        // 校验用户是否存在
        User user = userMapper.selectByPrimaryKey(userId);
        if (user == null) {
            log.warn(ResultCode.FAILED_USER_NOT_EXISTS.toString());
            throw new ApplicationException(AppResult.failed(ResultCode.FAILED_USER_NOT_EXISTS));
        }

        //创建目录
        File dir = new File(localPath);
        if(!dir.exists()) {
            dir.mkdirs();
        }

        //创建索引
        String filename = file.getOriginalFilename();
        assert filename != null;
        String suffix = filename.substring(filename.lastIndexOf("."));
        filename = UUIDUtil.UUID_32() + suffix;

        //图片保存
        try {
            file.transferTo(new File(localPath + "/" + filename));
        } catch (IOException e) {
            throw new ApplicationException(ResultCode.FAILED_UPLOAD_AVATAR.toString());
        }

        //封装对象
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setAvatarUrl(filename);
        updateUser.setUpdateTime(new Date());

        //调用DAO
        userMapper.updateByPrimaryKeySelective(updateUser);

        return filename;
    }
}
