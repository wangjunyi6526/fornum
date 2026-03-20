package com.bite.forum.service;

import com.bite.forum.model.Article;
import org.springframework.transaction.annotation.Transactional;

public interface IArticleService {

    /**
     * 发布帖子
     * @param article
     */
    @Transactional //当前方法的执行过程会被事务管理起来
    void create(Article article);
}
