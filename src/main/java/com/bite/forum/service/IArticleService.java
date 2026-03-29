package com.bite.forum.service;

import com.bite.forum.model.Article;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IArticleService {

    /**
     * 发布帖子
     * @param article
     */
    @Transactional //当前方法的执行过程会被事务管理起来
    void create(Article article);

    /**
     * 查询所有的帖子
     * @return
     */
    List<Article> selectAll();

    List<Article> selectAllByBoardId(Long boardId);

    Article selectDetailById(Long id);

    Article selectById(Long id);

    void modify(Long id, String title, String content);

    void thumbsUpById(Long id);

    @Transactional
    void deleteById(Long id);

    void addOneReplyCountById(Long id);

    List<Article> selectByUserId(@Param("userId") Long userId);
}
