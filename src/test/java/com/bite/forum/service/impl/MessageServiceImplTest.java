package com.bite.forum.service.impl;

import com.bite.forum.model.Message;
import com.bite.forum.service.IMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
@SpringBootTest
class MessageServiceImplTest {

    @Resource
    private IMessageService messageService;
    @Test
    void create() {
        Message message = new Message();
        message.setPostUserId(2L);
        message.setReceiveUserId(3L);
        message.setContent("你好");
        messageService.create(message);
        System.out.println("发送成功");
    }

    @Test
    void selectUnreadCount() {
        Integer count = messageService.selectUnreadCount(2L);
        System.out.println("未读数为：" + count);
        count = messageService.selectUnreadCount(3L);
        System.out.println("未读数为：" + count);
    }
}