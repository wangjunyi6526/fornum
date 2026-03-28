package com.bite.forum.service;

import com.bite.forum.model.ArticleReply;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IArticleReplyService {
    /**
     * 新增帖子回复
     */
    @Transactional
    void create(ArticleReply articleReply);

    /**
     * 根据帖子id查询所有的回复
     * @param articleId
     * @return
     */
    List<ArticleReply> selectByArticleId(@Param("articleId") Long articleId);
}
