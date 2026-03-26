package com.bite.forum.service.impl;

import com.bite.forum.model.User;
import com.bite.forum.service.IUserService;
import com.bite.forum.utils.MD5Util;
import com.bite.forum.utils.UUIDUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@SpringBootTest
class UserServiceImplTest {
    @Resource
//    ApplicationContext context;
    private IUserService userService;

//    @Test
//    public void test(){
//        String[] beanNamesForType = context.getBeanNamesForType(IUserService.class);
//        for (String s : beanNamesForType) {
//            System.out.println(s);
//        }
//    }

    @Test
    @Transactional
    void createNormalUser() {
        //构造User对象
        User user = new User();
        user.setUsername("bite_boy2");
        user.setNickname("bit_boy");

        //定义一个原始密码
        String password = "123456";
        //生成盐
        String salt = UUIDUtil.UUID_32();
        //生成密码的密文
        String ciphertext = MD5Util.md5Salt(password, salt);
        //设置加密后的密码
        user.setPassword(ciphertext);
        //设置盐
        user.setSalt(salt);
        //调用Service层的方法
        userService.createNormalUser(user);
        System.out.println(user);
    }

    @Test
    void selectByUserName() {
        User user = userService.selectByUserName("李四");
        System.out.println(user);
    }

    @Test
    void login() {
        User user = userService.login("bite_boy", "123456");
        System.out.println(user);
    }

    @Test
    void selectById() {
        User user = userService.selectById(2L);
        System.out.println(user);
    }

    @Test
    @Transactional
    void addOneArticleCountById() {
        userService.addOneArticleCountById(2L);
        System.out.println("更新成功");
    }

    @Test
    @Transactional
    void subOneArticleCountById() {
        userService.subOneArticleCountById(2L);
        System.out.println("更新成功");
    }
}