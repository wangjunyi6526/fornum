package com.bite.forum.service.impl;

import com.bite.forum.model.ArticleReply;
import com.bite.forum.service.IArticleReplyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SpringBootTest
class ArticleReplyServiceImplTest {

    @Autowired
    private IArticleReplyService articleReplyService;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Transactional
    void create() {
        //构造一个回复对象
        ArticleReply articleReply = new ArticleReply();
        articleReply.setArticleId(4L);
        articleReply.setPostUserId(1L);
        articleReply.setContent("测试用例回复");
        //调用service
        articleReplyService.create(articleReply);
        System.out.println("回复帖子成功");
    }

    @Test
    void selectByArticleId() throws JsonProcessingException {
        List<ArticleReply> articleReplies = articleReplyService.selectByArticleId(4L);
        System.out.println(objectMapper.writeValueAsString(articleReplies));
    }
}