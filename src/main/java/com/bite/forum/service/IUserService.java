package com.bite.forum.service;

import com.bite.forum.model.User;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户接口
 */
public interface IUserService {
    /**
     * 创建一个普通用户
     * @param user
     */
    void createNormalUser(User user);

    /**
     * 根据用户名查询用户信息
     * @param username
     * @return
     */
    User selectByUserName(String username);

    /**
     * 实现用户登录
     * @param username
     * @param password
     * @return
     */
    User login(String username, String password);

    /**
     * 根据用户名查询用户信息
     * @param id
     * @return
     */
    User selectById(Long id);

    /**
     * 更新当前用户的发帖数
     * @param id
     */
    void addOneArticleCountById(Long id);

    /**
     * 帖子数 -1
     * @param id
     */
    void subOneArticleCountById(Long id);

    /**
     * 修改用户信息
     * @param user
     */
    void modifyInfo(User user);

    /**
     * 修改密码
     * @param id
     * @param newPassword
     * @param oldPassword
     */
    void modifyPassword(Long id, String newPassword, String oldPassword);

    /**
     * 上传头像
     * @param userId 用户ID
     * @param file 头像文件
     * @return 新头像URL
     */
    String uploadAvatar(Long userId, MultipartFile file);
}
