package com.bite.forum.service.impl;

import com.bite.forum.model.Message;
import com.bite.forum.service.IMessageService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
class MessageServiceImplTest {

    @Resource
    private IMessageService messageService;
    @Resource
    private ObjectMapper objectMapper;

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

    @Test
    void selectByReceiveUserId() throws JsonProcessingException {
        List<Message> messages = messageService.selectByReceiveUserId(3L);
        System.out.println(objectMapper.writeValueAsString(messages));
    }

    @Test
    @Transactional
    void updateStateById() {
        messageService.updateStateById(1L, (byte) 0);
        System.out.println("更新成功");
    }

    @Test
    void selectById() throws JsonProcessingException {
        Message message = messageService.selectById(1L);
        System.out.println(objectMapper.writeValueAsString(message));
    }

    @Test
    @Transactional
    void reply() {
        //构建对象
        Message message = new Message();
        message.setPostUserId(3L);
        message.setReceiveUserId(2L);
        message.setContent("测试回复");
        //调用service
        messageService.reply(2L, message);
    }
}