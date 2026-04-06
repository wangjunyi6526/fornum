package com.bite.forum.service;

import com.bite.forum.model.Message;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IMessageService {
    void create (Message message);

    Integer selectUnreadCount(Long receiveUserId);

    List<Message> selectByReceiveUserId(Long receiveUserId);

    void updateStateById(Long id, byte state);

    Message selectById(Long id);

    @Transactional
    void reply(Long reliedId, Message message);
}
