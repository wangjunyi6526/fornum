package com.bite.forum.service;

import com.bite.forum.model.Message;

public interface IMessageService {
    void create (Message message);

    Integer selectUnreadCount(Long receiveUserId);
}
